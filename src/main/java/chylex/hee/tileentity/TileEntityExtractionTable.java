package chylex.hee.tileentity;

import java.util.Collections;
import java.util.List;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import org.apache.commons.lang3.ArrayUtils;

import chylex.hee.init.BlockList;
import chylex.hee.init.ItemList;
import chylex.hee.mechanics.energy.EnergyChunkData;
import chylex.hee.mechanics.energy.EnergyValues;
import chylex.hee.system.savedata.WorldDataHandler;
import chylex.hee.system.savedata.types.EnergySavefile;
import chylex.hee.system.util.BlockPosM;
import chylex.hee.system.util.MathUtil;

public class TileEntityExtractionTable extends TileEntityAbstractTable {

    private static final int MAX_PLACEMENT_ATTEMPTS = 8;
    private static final int MAX_PLACEMENTS = 4;

    private static final byte LEAK_INTERVAL = 100;

    private static final int[] slotsTop = new int[] { 0 }, slotsSides = new int[] { 1, 2 };
    private static final float MAX_STORED_ENERGY = EnergyChunkData.energyDrainUnit * 15F;

    private byte leakTimer = LEAK_INTERVAL;

    @Override
    protected float getDrainAmount() {
        return time < totalTime ? EnergyChunkData.energyDrainUnit * 0.25F : 0F;
    }

    @Override
    public void updateEntity() {
        super.updateEntity();

        if (!worldObj.isRemote && leakTimer < 0
                || (leakTimer -= (items[2] == null || items[2].getItem() != ItemList.instability_orb ? 16
                        : Math.max(0, 16 - items[2].stackSize))) < 0) {
            leakTimer = LEAK_INTERVAL;

            if (storedEnergy >= EnergyChunkData.minSignificantEnergy) {
                float release = EnergyChunkData.energyDrainUnit * 0.08F + (float) Math.sqrt(storedEnergy) * 0.005F;
                storedEnergy = Math.max(storedEnergy - release, 0F);

                List<TileEntityEnergyCluster> clusters = findNearbyEnergyClusters();

                if (!clusters.isEmpty()) {
                    Collections.shuffle(clusters);

                    for (TileEntityEnergyCluster cluster : clusters) {
                        if ((release = cluster.addEnergy(release, this)) < EnergyChunkData.minSignificantEnergy) break;
                    }
                }

                if (release >= EnergyChunkData.minSignificantEnergy && worldObj.provider.dimensionId == 1) {
                    release = WorldDataHandler.<EnergySavefile>get(EnergySavefile.class)
                            .getFromBlockCoords(worldObj, xCoord, zCoord, true).addEnergy(release);
                }

                if (release >= EnergyChunkData.minSignificantEnergy) {
                    BlockPosM tmpPos = BlockPosM.tmp();

                    for (int attempt = 0, placed = 0; attempt < MAX_PLACEMENT_ATTEMPTS
                            && placed < MAX_PLACEMENTS; attempt++) {
                        tmpPos.set(
                                xCoord + worldObj.rand.nextInt(7) - 3,
                                yCoord + worldObj.rand.nextInt(7) - 3,
                                zCoord + worldObj.rand.nextInt(7) - 3);

                        if (tmpPos.isAir(worldObj)) {
                            tmpPos.setBlock(
                                    worldObj,
                                    BlockList.corrupted_energy_low,
                                    3 + MathUtil.floor(release * 4.5F));
                            ++placed;
                        }
                    }
                }
            }
        }
    }

    @Override
    public void invalidateInventory() {
        if (worldObj != null && worldObj.isRemote) return;
        if (requiredStardust == 0 || items[0] == null) resetTable();

        if (items[0] != null) {
            float energy = EnergyValues.getItemEnergy(items[0]);

            if (energy > 0F) {
                requiredStardust = (byte) (1 + 1.5F * Math.sqrt(energy * 4F / EnergyChunkData.energyDrainUnit));
                timeStep = (short) Math.max(1, 20 - (requiredStardust >> 1));
                updateComparatorStatus();
            }
        }
    }

    @Override
    protected boolean onWorkFinished() {
        float energy = EnergyValues.getItemEnergy(items[0]);
        if (storedEnergy + energy > MAX_STORED_ENERGY) return false;

        storedEnergy += energy;
        if ((items[0].stackSize -= 1) <= 0) items[0] = null;
        if ((items[1].stackSize -= requiredStardust) <= 0) items[1] = null;

        return true;
    }

    @Override
    public float getMaxStoredEnergy() {
        return MAX_STORED_ENERGY;
    }

    @Override
    public int getHoldingStardust() {
        return items[1] == null ? 0 : items[1].stackSize;
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);
        nbt.setByte("leakTimer", leakTimer);
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);
        leakTimer = nbt.getByte("leakTimer");
        invalidateInventory();
    }

    @Override
    public int getSizeInventory() {
        return 3;
    }

    @Override
    public void setInventorySlotContents(int slot, ItemStack is) {
        super.setInventorySlotContents(slot, is);
        if (slot == 0) invalidateInventory();
    }

    @Override
    public boolean isItemValidForSlot(int slot, ItemStack is) {
        return slot == 1 ? is.getItem() == ItemList.stardust
                : slot == 2 ? is.getItem() == ItemList.instability_orb : true;
    }

    @Override
    public int[] getAccessibleSlotsFromSide(int side) {
        return side == 0 ? ArrayUtils.EMPTY_INT_ARRAY : side == 1 ? slotsTop : slotsSides;
    }

    @Override
    protected String getContainerDefaultName() {
        return "container.extractionTable";
    }
}
