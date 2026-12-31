package chylex.hee.tileentity;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;

import chylex.hee.system.util.MathUtil;

public class TileEntityVoidChest extends TileEntity {

    private static final double PLAYER_ACCESS_DISTANCE_SQ = 64D;

    private static final int UPDATE_INTERVAL = 80;

    public float lidAnim;
    public float prevLidAnim;
    private int openedAmount;
    private int ticksExisted;

    @Override
    public void updateEntity() {
        super.updateEntity();

        if (++ticksExisted % UPDATE_INTERVAL == 0)
            worldObj.addBlockEvent(xCoord, yCoord, zCoord, Blocks.ender_chest, 1, openedAmount);

        prevLidAnim = lidAnim;

        if (openedAmount > 0 && lidAnim == 0F) {
            worldObj.playSoundEffect(
                    xCoord + 0.5D,
                    yCoord + 0.5D,
                    zCoord + 0.5D,
                    "random.chestopen",
                    0.5F,
                    worldObj.rand.nextFloat() * 0.1F + 0.9F);
        }

        if (openedAmount == 0 && lidAnim > 0F || openedAmount > 0 && lidAnim < 1F) {
            float oldAnim = lidAnim;
            lidAnim = MathUtil.clamp(openedAmount > 0 ? lidAnim + 0.1F : lidAnim - 0.1F, 0F, 1F);

            if (lidAnim < 0.5F && oldAnim >= 0.5F) {
                worldObj.playSoundEffect(
                        xCoord + 0.5D,
                        yCoord + 0.5D,
                        zCoord + 0.5D,
                        "random.chestclosed",
                        0.5F,
                        worldObj.rand.nextFloat() * 0.1F + 0.9F);
            }
        }
    }

    @Override
    public boolean receiveClientEvent(int eventId, int eventData) {
        if (eventId == 1) {
            openedAmount = eventData;
            return true;
        }
        return super.receiveClientEvent(eventId, eventData);
    }

    @Override
    public void invalidate() {
        updateContainingBlockInfo();
        super.invalidate();
    }

    public void addPlayerToOpenList() {
        ++openedAmount;
        worldObj.addBlockEvent(xCoord, yCoord, zCoord, Blocks.ender_chest, 1, openedAmount);
    }

    public void removePlayerFromOpenList() {
        --openedAmount;
        worldObj.addBlockEvent(xCoord, yCoord, zCoord, Blocks.ender_chest, 1, openedAmount);
    }

    public boolean canPlayerUse(EntityPlayer player) {
        return worldObj.getTileEntity(xCoord, yCoord, zCoord) == this
                && player.getDistanceSq(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D) <= PLAYER_ACCESS_DISTANCE_SQ;
    }
}
