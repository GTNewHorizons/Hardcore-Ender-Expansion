package chylex.hee.packets.server;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent.Action;

import chylex.hee.init.BlockList;
import chylex.hee.packets.AbstractServerPacket;
import chylex.hee.system.util.BlockPosM;
import cpw.mods.fml.common.eventhandler.Event.Result;
import io.netty.buffer.ByteBuf;

public class S00DeathFlowerPot extends AbstractServerPacket {

    private BlockPosM pos;

    public S00DeathFlowerPot() {}

    public S00DeathFlowerPot(BlockPosM pos) {
        this.pos = pos.copy();
    }

    @Override
    public void write(ByteBuf buffer) {
        buffer.writeLong(pos.toLong());
    }

    @Override
    public void read(ByteBuf buffer) {
        pos = new BlockPosM(buffer.readLong());
    }

    /** Same checks as a normal right click on the pot. */
    private boolean canInteract(EntityPlayerMP player) {
        double reach = player.theItemInWorldManager.getBlockReachDistance() + 1;
        if (player.getDistanceSq(pos.x + 0.5D, pos.y + 0.5D, pos.z + 0.5D) >= reach * reach) return false;
        if (!player.worldObj.canMineBlock(player, pos.x, pos.y, pos.z)) return false;

        PlayerInteractEvent event = ForgeEventFactory
                .onPlayerInteract(player, Action.RIGHT_CLICK_BLOCK, pos.x, pos.y, pos.z, 1, player.worldObj);
        return !event.isCanceled() && event.useBlock != Result.DENY;
    }

    @Override
    protected void handle(EntityPlayerMP player) {
        if (canInteract(player) && pos.checkBlock(player.worldObj, Blocks.flower_pot, 0)) {
            ItemStack is = player.inventory.getCurrentItem();

            if (is != null && is.getItem() == Item.getItemFromBlock(BlockList.death_flower)) {
                if (!player.capabilities.isCreativeMode) --is.stackSize;
                pos.setBlock(player.worldObj, BlockList.death_flower_pot, is.getItemDamage());
            }
        }
    }
}
