package chylex.hee.render.block;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

import chylex.hee.proxy.ModCommonProxy;
import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class RenderBlockSpookyLeaves implements ISimpleBlockRenderingHandler {

    @Override
    public void renderInventoryBlock(Block block, int metadata, int modelID, RenderBlocks renderer) {}

    @Override
    public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId,
            RenderBlocks renderer) {
        CrossedSquareRenderUtil.applyBlockColor(world, x, y, z, block);
        double posX = x, posY = y, posZ = z;

        long offsetSeed = (x * 3129871) ^ z * 116129781L ^ y;
        offsetSeed = offsetSeed * offsetSeed * 42317861L + offsetSeed * 11L;
        float scale = (float) (1.05D + (((offsetSeed >> 16 & 15L) / 15F) - 0.5D) * 0.08D);
        posX += (((offsetSeed >> 16 & 15L) / 15F) - 0.5D) * 0.2D;
        posY += (((offsetSeed >> 20 & 15L) / 15F) - 1D) * 0.15D;
        posZ += (((offsetSeed >> 24 & 15L) / 15F) - 0.5D) * 0.2D;

        drawCrossedSquares(block, world.getBlockMetadata(x, y, z), posX, posY, posZ, scale, renderer);

        return true;
    }

    private static void drawCrossedSquares(Block block, int meta, double x, double y, double z, float scale,
            RenderBlocks renderer) {
        Tessellator tessellator = Tessellator.instance;
        IIcon icon = renderer.getBlockIconFromSideAndMetadata(block, 0, meta);

        long offsetSeed = (long) (x * 3129871) ^ (long) z * 116129781L ^ (long) y;
        offsetSeed = offsetSeed * offsetSeed * 42317861L + offsetSeed * 11L;
        double xOffset = (((offsetSeed >> 16 & 15L) / 15F) - 0.5D) * 0.1D;
        double zOffset = (((offsetSeed >> 20 & 15L) / 15F) - 0.5D) * 0.1D;

        double iconU1 = icon.getMinU();
        double iconV1 = icon.getMinV();
        double iconU2 = icon.getMaxU();
        double iconV2 = icon.getMaxV();
        double finalScale = 0.45D * scale;
        double minX = x + 0.5D - finalScale;
        double maxX = x + 0.5D + finalScale;
        double minZ = z + 0.5D - finalScale;
        double maxZ = z + 0.5D + finalScale;

        minX -= xOffset;
        maxX += xOffset;
        minZ -= zOffset;
        maxZ += zOffset;

        CrossedSquareRenderUtil
                .drawVertices(tessellator, minX, maxX, minZ, maxZ, y, scale, iconU1, iconV1, iconU2, iconV2);
    }

    @Override
    public boolean shouldRender3DInInventory(int renderType) {
        return false;
    }

    @Override
    public int getRenderId() {
        return ModCommonProxy.renderIdSpookyLeaves;
    }
}
