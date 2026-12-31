package chylex.hee.render.block;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.world.IBlockAccess;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
final class CrossedSquareRenderUtil {

    private CrossedSquareRenderUtil() {}

    static void applyBlockColor(IBlockAccess world, int x, int y, int z, Block block) {
        Tessellator tessellator = Tessellator.instance;
        tessellator.setBrightness(block.getMixedBrightnessForBlock(world, x, y, z));
        int colorMultiplier = block.colorMultiplier(world, x, y, z);
        float r = (colorMultiplier >> 16 & 255) / 255F, g = (colorMultiplier >> 8 & 255) / 255F,
                b = (colorMultiplier & 255) / 255F;

        if (EntityRenderer.anaglyphEnable) {
            r = (r * 30F + g * 59F + b * 11F) / 100F;
            g = (r * 30F + g * 70F) / 100F;
            b = (r * 30F + b * 70F) / 100F;
        }

        tessellator.setColorOpaque_F(r, g, b);
    }

    static void drawVertices(Tessellator tessellator, double minX, double maxX, double minZ, double maxZ, double y,
            float scale, double iconU1, double iconV1, double iconU2, double iconV2) {
        tessellator.addVertexWithUV(minX, y + scale, minZ, iconU1, iconV1);
        tessellator.addVertexWithUV(minX, y, minZ, iconU1, iconV2);
        tessellator.addVertexWithUV(maxX, y, maxZ, iconU2, iconV2);
        tessellator.addVertexWithUV(maxX, y + scale, maxZ, iconU2, iconV1);
        tessellator.addVertexWithUV(maxX, y + scale, maxZ, iconU1, iconV1);
        tessellator.addVertexWithUV(maxX, y, maxZ, iconU1, iconV2);
        tessellator.addVertexWithUV(minX, y, minZ, iconU2, iconV2);
        tessellator.addVertexWithUV(minX, y + scale, minZ, iconU2, iconV1);
        tessellator.addVertexWithUV(minX, y + scale, maxZ, iconU1, iconV1);
        tessellator.addVertexWithUV(minX, y, maxZ, iconU1, iconV2);
        tessellator.addVertexWithUV(maxX, y, minZ, iconU2, iconV2);
        tessellator.addVertexWithUV(maxX, y + scale, minZ, iconU2, iconV1);
        tessellator.addVertexWithUV(maxX, y + scale, minZ, iconU1, iconV1);
        tessellator.addVertexWithUV(maxX, y, minZ, iconU1, iconV2);
        tessellator.addVertexWithUV(minX, y, maxZ, iconU2, iconV2);
        tessellator.addVertexWithUV(minX, y + scale, maxZ, iconU2, iconV1);
    }
}
