package chylex.hee.render;

import java.util.function.ToIntFunction;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.resources.I18n;

import org.lwjgl.opengl.GL11;

import com.gtnewhorizons.dashboard.api.HudBounds;
import com.gtnewhorizons.dashboard.api.HudElement;
import com.gtnewhorizons.dashboard.api.HudRegistry;

import chylex.hee.mechanics.energy.EnergyClusterHealth;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Lets players move, resize and hide the notes and the energy cluster info in Dashboard's editor. The only class using
 * Dashboard, so only call it while Dashboard is loaded.
 */
@SideOnly(Side.CLIENT)
final class DashboardHud {

    private static final int TEXT_HEIGHT = 8;
    private static final int NOTE_START = 10;
    private static final int NOTE_FLOAT = 13;
    private static final int NOTE_MARGIN = 3;
    private static final int SAMPLE_NOTE_FLOAT = 6;

    private static final int CLUSTER_FIRST_LINE = 40;
    private static final int CLUSTER_LAST_LINE = 10;
    private static final float SAMPLE_ENERGY = 12.5F;
    private static final float SAMPLE_MAX_ENERGY = 25F;

    private static final HudElement NOTIFICATIONS = new HudElement(
            "hardcoreenderexpansion:notifications",
            DashboardHud::getNotificationBounds);
    private static final HudElement ENERGY_CLUSTER = new HudElement(
            "hardcoreenderexpansion:energy_cluster",
            DashboardHud::getClusterBounds);

    private static int shownNoteWidth;
    private static String[] shownClusterLines;

    private DashboardHud() {}

    static void register() {
        NOTIFICATIONS.setPreview(
                (screenWidth, screenHeight) -> HudRegistry
                        .render(NOTIFICATIONS, () -> drawNoteSample(screenWidth, screenHeight)));
        ENERGY_CLUSTER.setPreview(
                (screenWidth, screenHeight) -> HudRegistry.render(
                        ENERGY_CLUSTER,
                        () -> OverlayManager.drawClusterInfo(
                                screenWidth >> 1,
                                screenHeight >> 1,
                                SAMPLE_ENERGY,
                                SAMPLE_MAX_ENERGY,
                                EnergyClusterHealth.HEALTHY)));
        HudRegistry.register(NOTIFICATIONS);
        HudRegistry.register(ENERGY_CLUSTER);
    }

    /** False means the player hid the notes, so skip drawing them and do not call {@link #end()}. */
    static boolean beginNotifications() {
        shownNoteWidth = measureInNoteFont(OverlayManager::getWidestNote);
        return HudRegistry.beginRender(NOTIFICATIONS);
    }

    /** False means the player hid the cluster info, so skip drawing it and do not call {@link #end()}. */
    static boolean beginEnergyCluster() {
        shownClusterLines = OverlayManager.getLookedAtClusterLines();
        return HudRegistry.beginRender(ENERGY_CLUSTER);
    }

    static void end() {
        HudRegistry.endRender();
    }

    private static double getNoteScale() {
        return OverlayManager.getNoteScale(HudRegistry.getResolution().getScaleFactor());
    }

    /** Right aligned in the bottom right, as wide as the widest note and as high as a note floats. */
    private static HudBounds getNotificationBounds(int screenWidth, int screenHeight) {
        double scale = getNoteScale();
        int textRight = OverlayManager.toNoteSpace(screenWidth, scale) - NOTE_MARGIN;
        int textTop = OverlayManager.toNoteSpace(screenHeight, scale) - NOTE_START;
        int left = (int) Math.floor((textRight - getNoteWidth()) * scale);
        int right = (int) Math.ceil((textRight + 1) * scale);
        int top = (int) Math.floor((textTop - NOTE_FLOAT) * scale);
        int bottom = (int) Math.ceil((textTop + TEXT_HEIGHT + 1) * scale);
        return new HudBounds(left, top, right - left, bottom - top);
    }

    /** The widest note drawn while they show, otherwise the sample, in the small font before the note scale. */
    private static int getNoteWidth() {
        return NOTIFICATIONS.isCurrentlyShowing() && shownNoteWidth > 0 ? shownNoteWidth
                : measureInNoteFont(font -> font.getStringWidth(getSampleNote()));
    }

    /** Measured in the small font the notes are drawn in. */
    private static int measureInNoteFont(ToIntFunction<FontRenderer> measure) {
        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        boolean prevUnicode = font.getUnicodeFlag();
        font.setUnicodeFlag(true);
        try {
            return measure.applyAsInt(font);
        } finally {
            font.setUnicodeFlag(prevUnicode);
        }
    }

    /** Centered like the lines, as wide as the widest one: the real cluster while it shows, otherwise the sample. */
    private static HudBounds getClusterBounds(int screenWidth, int screenHeight) {
        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        String[] lines = ENERGY_CLUSTER.isCurrentlyShowing() && shownClusterLines != null ? shownClusterLines
                : OverlayManager.getClusterLines(SAMPLE_ENERGY, SAMPLE_MAX_ENERGY, EnergyClusterHealth.HEALTHY);
        int width = 0;
        for (String line : lines) {
            width = Math.max(width, font.getStringWidth(line));
        }
        int centerX = screenWidth >> 1;
        int top = (screenHeight >> 1) - CLUSTER_FIRST_LINE - (font.FONT_HEIGHT >> 1);
        return new HudBounds(
                centerX - (width >> 1),
                top,
                width + 1,
                CLUSTER_FIRST_LINE - CLUSTER_LAST_LINE + font.FONT_HEIGHT);
    }

    private static String getSampleNote() {
        return I18n.format("compendium.discoveredObject") + ": " + I18n.format("item.endPowder.name");
    }

    /** A note halfway up, placed like the real ones. */
    private static void drawNoteSample(int screenWidth, int screenHeight) {
        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        boolean prevUnicode = font.getUnicodeFlag();
        font.setUnicodeFlag(true);
        double scale = getNoteScale();
        GL11.glPushMatrix();
        try {
            GL11.glScaled(scale, scale, scale);
            String note = getSampleNote();
            font.drawStringWithShadow(
                    note,
                    OverlayManager.toNoteSpace(screenWidth, scale) - font.getStringWidth(note) - NOTE_MARGIN,
                    OverlayManager.toNoteSpace(screenHeight, scale) - NOTE_START - SAMPLE_NOTE_FLOAT,
                    0xFFFFFFFF);
        } finally {
            GL11.glPopMatrix();
            font.setUnicodeFlag(prevUnicode);
        }
    }
}
