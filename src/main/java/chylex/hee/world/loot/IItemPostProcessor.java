package chylex.hee.world.loot;

import java.util.Random;

import net.minecraft.item.ItemStack;

public interface IItemPostProcessor {

    public static final IItemPostProcessor genericPostProcessor = (is, rand) -> is;

    public ItemStack processItem(ItemStack is, Random rand);
}
