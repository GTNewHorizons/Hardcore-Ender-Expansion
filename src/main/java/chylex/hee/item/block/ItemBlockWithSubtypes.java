package chylex.hee.item.block;

import net.minecraft.block.Block;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;

public class ItemBlockWithSubtypes extends ItemBlock {

    private final boolean hasBlockSubtypes;

    public ItemBlockWithSubtypes(Block block) {
        super(block);
        setHasSubtypes(true);
        setUnlocalizedName(block.getUnlocalizedName());

        hasBlockSubtypes = block instanceof IBlockSubtypes;
    }

    @Override
    public IIcon getIconFromDamage(int damage) {
        return field_150939_a.getIcon(0, damage);
    }

    @Override
    public int getMetadata(int damage) {
        return damage;
    }

    @Override
    public String getUnlocalizedName(ItemStack is) {
        if (hasBlockSubtypes) return ((IBlockSubtypes) field_150939_a).getUnlocalizedName(is);
        else return super.getUnlocalizedName(is);
    }

    public static interface IBlockSubtypes {

        String getUnlocalizedName(ItemStack is);
    }
}
