package chylex.hee.entity.mob;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.Item.ToolMaterial;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemArmor.ArmorMaterial;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemMinecart;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemTool;
import net.minecraftforge.common.IPlantable;

import chylex.hee.block.BlockCrossedDecoration;
import chylex.hee.init.BlockList;
import chylex.hee.init.ItemList;
import chylex.hee.system.util.IItemSelector;

enum ItemPriorityLevel {

    ENCHANTED(ItemStack::isItemEnchanted),

    SHINYARMORTOOLS(new IItemSelector() {

        @Override
        public boolean isValid(ItemStack is) {
            Item item = is.getItem();

            if (item instanceof ItemArmor) {
                ArmorMaterial armorMat = ((ItemArmor) item).getArmorMaterial();
                return armorMat == ArmorMaterial.IRON || armorMat == ArmorMaterial.GOLD
                        || armorMat == ArmorMaterial.DIAMOND;
            } else if (item instanceof ItemTool || item instanceof ItemSword) {
                ToolMaterial toolMat = getMaterial(item);
                return toolMat == ToolMaterial.IRON || toolMat == ToolMaterial.GOLD || toolMat == ToolMaterial.EMERALD;
            } else return false;
        }

        private ToolMaterial getMaterial(Item item) {
            String matName = item instanceof ItemTool ? ((ItemTool) item).getToolMaterialName()
                    : item instanceof ItemSword ? ((ItemSword) item).getToolMaterialName() : null;
            if (matName == null) return null;

            for (ToolMaterial mat : ToolMaterial.values()) {
                if (mat.toString().equals(matName)) return mat;
            }

            return null;
        }
    }),

    SHINYBLOCKS(is -> {
        if (!(is.getItem() instanceof ItemBlock)) return false;
        Block block = Block.getBlockFromItem(is.getItem());
        return block == Blocks.diamond_block || block == Blocks.gold_block
                || block == Blocks.iron_block
                || block == Blocks.emerald_block
                || block == Blocks.redstone_block
                || block == Blocks.quartz_block;
    }),

    SHINYITEMS(is -> {
        Item item = is.getItem();
        return item == Items.diamond || item == Items.gold_ingot
                || item == Items.iron_ingot
                || item == Items.gold_nugget
                || item == Items.emerald;
    }),

    IRONMAT(is -> (is.getItem() instanceof ItemBlock)
            ? Block.getBlockFromItem(is.getItem()).getMaterial() == Material.iron
            : is.getItem() instanceof ItemMinecart),

    ENDER(is -> {
        Item item = is.getItem();
        return item == Items.ender_pearl || item == Items.ender_eye
                || item == ItemList.end_powder
                || item == ItemList.transference_gem
                || item == ItemList.spatial_dash_gem;
    }),

    FOOD(is -> is.getItemUseAction() == EnumAction.eat),

    POTION(is -> is.getItem() == Items.potionitem || is.getItem() == Items.experience_bottle),

    PLANTS(is -> {
        Item item = is.getItem();
        if (item instanceof IPlantable) return true;
        if (!(item instanceof ItemBlock)) return false;

        Block block = Block.getBlockFromItem(item);
        return block == BlockList.death_flower
                || (block == BlockList.crossed_decoration && is.getItemDamage() == BlockCrossedDecoration.dataLilyFire);
    }),

    WOOD(is -> (is.getItem() instanceof ItemBlock) ? Block.getBlockFromItem(is.getItem()).getMaterial() == Material.wood
            : is.getItem() == Items.stick),

    GROUNDMAT(is -> {
        if (is.getItem() instanceof ItemBlock) {
            Material mat = Block.getBlockFromItem(is.getItem()).getMaterial();
            return mat == Material.rock || mat == Material.grass || mat == Material.ground || mat == Material.sand;
        }
        return false;
    }),

    RANDOM(is -> true);

    static final ItemPriorityLevel[] values = values();

    private final IItemSelector selector;

    private ItemPriorityLevel(IItemSelector selector) {
        this.selector = selector;
    }

    public boolean isValid(ItemStack is) {
        return selector.isValid(is);
    }
}
