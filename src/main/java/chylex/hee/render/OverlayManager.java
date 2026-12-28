package chylex.hee.render;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.DrawBlockHighlightEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.common.MinecraftForge;

import org.lwjgl.opengl.GL11;

import chylex.hee.block.BlockEnderGoo;
import chylex.hee.init.BlockList;
import chylex.hee.init.ItemList;
import chylex.hee.item.ItemBiomeCompass;
import chylex.hee.item.ItemSpecialEffects;
import chylex.hee.mechanics.energy.EnergyClusterHealth;
import chylex.hee.system.util.BlockPosM;
import chylex.hee.system.util.DragonUtil;
import chylex.hee.system.util.MathUtil;
import chylex.hee.tileentity.TileEntityEnergyCluster;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class OverlayManager {

    private static final float FADE_START_DISTANCE = 40F;
    private static final float FADE_END_DISTANCE = 140F;
    private static final float FADE_DISTANCE_RANGE = FADE_END_DISTANCE - FADE_START_DISTANCE;

    private static final boolean DASHBOARD = Loader.isModLoaded("dashboard");
    private static OverlayManager instance;
    private static final ResourceLocation texGoo = new ResourceLocation(
            "hardcoreenderexpansion:textures/overlay/endergoo.png");

    private TileEntityEnergyCluster clusterLookedAt;
    private final List<Notification> notifications = new ArrayList<>();

    public static BlockPosM tmpPos = new BlockPosM();

    public static void addNotification(String notification) {
        if (instance == null) register();
        instance.notifications.add(new Notification(notification));
    }

    public static void register() {
        if (instance == null) {
            MinecraftForge.EVENT_BUS.register(instance = new OverlayManager());
            if (DASHBOARD) DashboardHud.register();
        }
    }

    private OverlayManager() {}

    @SubscribeEvent
    public void onRenderTick(RenderWorldLastEvent e) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null) return;

        if (mc.thePlayer.dimension == 1) {
            ItemStack is = mc.thePlayer.inventory.getCurrentItem();

            if (is != null && is.getItem() == ItemList.biome_compass && ItemBiomeCompass.currentBiome != -1) {
                Set<ChunkCoordinates> coords = ItemBiomeCompass.locations.get(ItemBiomeCompass.currentBiome);

                if (!coords.isEmpty()) {
                    GL11.glDisable(GL11.GL_DEPTH_TEST);
                    GL11.glDepthMask(false);
                    GL11.glEnable(GL11.GL_BLEND);
                    GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);

                    GL11.glPushMatrix();
                    mc.renderEngine.bindTexture(TextureMap.locationItemsTexture);

                    for (ChunkCoordinates coord : coords) {
                        double viewRot = 90F + Math
                                .toDegrees(Math.atan2(mc.thePlayer.posX - coord.posX, mc.thePlayer.posZ - coord.posZ));
                        float dist = (float) MathUtil
                                .distance(mc.thePlayer.posX - coord.posX, mc.thePlayer.posZ - coord.posZ);

                        if (dist <= FADE_START_DISTANCE) continue;
                        else if (dist < FADE_END_DISTANCE)
                            GL11.glColor4f(1F, 1F, 1F, 0.5F * ((dist - FADE_START_DISTANCE) / FADE_DISTANCE_RANGE));
                        else GL11.glColor4f(1F, 1F, 1F, 0.5F);

                        GL11.glPushMatrix();
                        GL11.glRotated(viewRot, 0F, 1F, 0F);
                        GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
                        GL11.glTranslated(5F + dist * 0.05F, 0F, 0F);
                        GL11.glPushMatrix();

                        GL11.glTranslatef(0.5F, 0.5F, 0.5F);
                        GL11.glRotated(270F, 0F, 1F, 0F);
                        GL11.glScalef(6F, 6F, 6F);
                        GL11.glTranslatef(-0.5F, -0.5F, -0.5F);

                        IIcon icon = ItemList.special_effects
                                .getIconFromDamage(ItemSpecialEffects.biomePointStart + ItemBiomeCompass.currentBiome);
                        ItemRenderer.renderItemIn2D(
                                Tessellator.instance,
                                icon.getMaxU(),
                                icon.getMinV(),
                                icon.getMinU(),
                                icon.getMaxV(),
                                icon.getIconWidth(),
                                icon.getIconHeight(),
                                0.0625F);

                        GL11.glPopMatrix();
                        GL11.glPopMatrix();
                    }

                    GL11.glPopMatrix();

                    GL11.glDisable(GL11.GL_BLEND);
                    GL11.glDepthMask(true);
                    GL11.glEnable(GL11.GL_DEPTH_TEST);
                    GL11.glColor4f(1F, 1F, 1F, 1F);
                }
            }
        }
    }

    @SubscribeEvent
    public void onPreRenderGameOverlay(RenderGameOverlayEvent.Pre e) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null) return;

        if (e.type == ElementType.HELMET && mc.thePlayer.isInsideOfMaterial(BlockEnderGoo.enderGoo)) {
            int w = e.resolution.getScaledWidth(), h = e.resolution.getScaledHeight();

            GL11.glDisable(GL11.GL_ALPHA_TEST);
            GL11.glDisable(GL11.GL_DEPTH_TEST);
            GL11.glDepthMask(false);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            GL11.glColor4f(1F, 1F, 1F, 1F);

            mc.getTextureManager().bindTexture(texGoo);
            Tessellator tessellator = Tessellator.instance;
            tessellator.startDrawingQuads();
            tessellator.addVertexWithUV(0D, h, -90D, 0D, 1D);
            tessellator.addVertexWithUV(w, h, -90D, 1D, 1D);
            tessellator.addVertexWithUV(w, 0D, -90D, 1D, 0D);
            tessellator.addVertexWithUV(0D, 0D, -90D, 0D, 0D);
            tessellator.draw();

            GL11.glDepthMask(true);
            GL11.glEnable(GL11.GL_DEPTH_TEST);
            GL11.glEnable(GL11.GL_ALPHA_TEST);
            GL11.glColor4f(1F, 1F, 1F, 1F);
        }
    }

    @SubscribeEvent
    public void onPostRenderGameOverlay(RenderGameOverlayEvent.Post e) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null) return;

        if (e.type == ElementType.HOTBAR) {
            if (!notifications.isEmpty()) {
                if (DASHBOARD && !DashboardHud.beginNotifications()) {
                    // Hidden, so only keep the notes floating up and fading
                    notifications.removeIf(Notification::update);
                } else {
                    FontRenderer font = mc.fontRenderer;

                    boolean prevUnicode = font.getUnicodeFlag();
                    font.setUnicodeFlag(true);

                    double fontScale = getNoteScale(e.resolution.getScaleFactor());

                    GL11.glPushMatrix();
                    try {
                        GL11.glScaled(fontScale, fontScale, fontScale);
                        GL11.glEnable(GL11.GL_BLEND);
                        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
                        GL11.glColor4f(1F, 1F, 1F, 1F);
                        GL11.glDisable(GL11.GL_DEPTH_TEST);

                        int scaledW = toNoteSpace(e.resolution.getScaledWidth(), fontScale),
                                scaledH = toNoteSpace(e.resolution.getScaledHeight(), fontScale);

                        for (Iterator<Notification> iter = notifications.iterator(); iter.hasNext();) {
                            Notification n = iter.next();

                            int w = font.getStringWidth(n.text);
                            font.drawStringWithShadow(
                                    n.text,
                                    scaledW - w - 3,
                                    scaledH - 10 - n.yy,
                                    ((int) Math.max(4, Math.floor(255F * n.alpha))) << 24 | 255 << 16 | 255 << 8 | 255);
                            if (n.update()) iter.remove();
                        }
                    } finally {
                        font.setUnicodeFlag(prevUnicode);
                        GL11.glEnable(GL11.GL_DEPTH_TEST);
                        GL11.glDisable(GL11.GL_BLEND);
                        GL11.glPopMatrix();
                        if (DASHBOARD) DashboardHud.end();
                    }
                }
            }

            if (clusterLookedAt != null) {
                if (!DASHBOARD || DashboardHud.beginEnergyCluster()) {
                    try {
                        drawClusterInfo(
                                e.resolution.getScaledWidth() >> 1,
                                e.resolution.getScaledHeight() >> 1,
                                clusterLookedAt.data.getEnergyLevel(),
                                clusterLookedAt.data.getMaxEnergyLevel(),
                                clusterLookedAt.data.getHealthStatus());
                    } finally {
                        if (DASHBOARD) DashboardHud.end();
                    }
                }
                clusterLookedAt = null;
            }
        }
    }

    /** The widest note on screen, measured in the font as it is set now. 0 while there are none. */
    static int getWidestNote(FontRenderer font) {
        int widest = 0;
        for (Notification n : instance.notifications) {
            widest = Math.max(widest, font.getStringWidth(n.text));
        }
        return widest;
    }

    /** A screen size in the space the notes are drawn in, cut down to whole pixels like the notes use it. */
    static int toNoteSpace(int screenSize, double noteScale) {
        return (int) (screenSize * (1D / noteScale));
    }

    /** The font scale of the notes for a GUI scale, so the small font stays sharp. */
    static double getNoteScale(int guiScale) {
        return guiScale == 1 ? 2D : guiScale == 2 ? 1D : guiScale == 3 ? 0.677D : 0.5D;
    }

    /** The cluster info's lines, top to bottom. */
    static String[] getClusterLines(float energy, float maxEnergy, EnergyClusterHealth health) {
        return new String[] { I18n.format("energy.overlay.title"),
                I18n.format("energy.overlay.holding").replace("$", DragonUtil.formatTwoPlaces.format(energy)),
                I18n.format("energy.overlay.regen").replace("$", DragonUtil.formatTwoPlaces.format(maxEnergy)),
                I18n.format(health.translationText) };
    }

    /** The lines of the cluster being looked at, or null while none is. */
    static String[] getLookedAtClusterLines() {
        TileEntityEnergyCluster cluster = instance.clusterLookedAt;
        return cluster == null ? null
                : getClusterLines(
                        cluster.data.getEnergyLevel(),
                        cluster.data.getMaxEnergyLevel(),
                        cluster.data.getHealthStatus());
    }

    /** Centered around {@code x}, {@code y}, the screen middle. */
    static void drawClusterInfo(int x, int y, float energy, float maxEnergy, EnergyClusterHealth health) {
        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        String[] lines = getClusterLines(energy, maxEnergy, health);

        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glColor4f(1F, 1F, 1F, 1F);

        drawStringCentered(font, lines[0], x, y - 40, 255, 255, 255);
        drawStringCentered(font, lines[1], x, y - 30, 220, 220, 220);
        drawStringCentered(font, lines[2], x, y - 20, 220, 220, 220);
        drawStringCentered(font, lines[3], x, y - 10, health.color);

        GL11.glDisable(GL11.GL_BLEND);
    }

    private static void drawStringCentered(FontRenderer font, String text, int x, int y, int red, int green, int blue) {
        font.drawStringWithShadow(
                text,
                x - (font.getStringWidth(text) >> 1),
                y - (font.FONT_HEIGHT >> 1),
                220 << 24 | red << 16 | green << 8 | blue);
    }

    private static void drawStringCentered(FontRenderer font, String text, int x, int y, int color) {
        font.drawStringWithShadow(text, x - (font.getStringWidth(text) >> 1), y - (font.FONT_HEIGHT >> 1), color);
    }

    @SubscribeEvent
    public void onRenderBlockOutline(DrawBlockHighlightEvent e) {
        BlockPosM targetPos = tmpPos.set(e.target.blockX, e.target.blockY, e.target.blockZ);

        if (targetPos.getBlock(e.player.worldObj) == BlockList.energy_cluster) {
            clusterLookedAt = (TileEntityEnergyCluster) targetPos.getTileEntity(e.player.worldObj);
            e.setCanceled(true);
        }
    }

    private static class Notification {

        final String text;
        byte yy;
        float alpha;
        long lastTime;

        Notification(String text) {
            this.text = text;
        }

        boolean update() {
            if (lastTime == Minecraft.getMinecraft().theWorld.getTotalWorldTime()) return false;

            if (((lastTime = Minecraft.getMinecraft().theWorld.getTotalWorldTime()) & 3) == 0) ++yy;

            if (yy < 6) alpha = Math.min(1F, alpha + 0.1F);
            else if (yy > 10 && (alpha -= 0.1F) <= 0F) return true;

            return false;
        }
    }
}
