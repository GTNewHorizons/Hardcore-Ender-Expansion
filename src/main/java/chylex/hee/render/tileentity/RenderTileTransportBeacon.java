package chylex.hee.render.tileentity;

import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import chylex.hee.tileentity.TileEntityTransportBeacon;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class RenderTileTransportBeacon extends TileEntitySpecialRenderer {

    private static final ResourceLocation beam = new ResourceLocation(
            "hardcoreenderexpansion:textures/blocks/transport_beacon_beam.png");

    @Override
    public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTickTime) {
        Tessellator tessellator = Tessellator.instance;
        bindTexture(beam);

        GL11.glTexParameterf(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, 10497F);
        GL11.glTexParameterf(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, 10497F);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glDepthMask(true);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);

        float beamAngle = ((TileEntityTransportBeacon) tile).getBeamAngle();
        BeamRenderUtil.renderBeam(tessellator, x, y, z, beamAngle, 0.1D, 0.2D, 192D);
    }
}
