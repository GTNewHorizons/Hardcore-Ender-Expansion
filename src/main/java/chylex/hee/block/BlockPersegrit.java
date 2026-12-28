package chylex.hee.block;

import java.util.List;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

import chylex.hee.init.BlockList;
import chylex.hee.item.block.ItemBlockWithSubtypes.IBlockSubtypes;
import chylex.hee.system.util.MathUtil;
import chylex.hee.world.structure.util.pregen.LargeStructureWorld;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class BlockPersegrit extends Block implements IBlockSubtypes {

    @SideOnly(Side.CLIENT)
    private IIcon[] iconArray;

    public BlockPersegrit() {
        super(Material.cloth);
    }

    @Override
    public boolean canCreatureSpawn(EnumCreatureType type, IBlockAccess world, int x, int y, int z) {
        return false;
    }

    @Override
    public int damageDropped(int meta) {
        return meta;
    }

    @Override
    public String getUnlocalizedName(ItemStack is) {
        return getUnlocalizedName();
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return iconArray[MathUtil.clamp(meta, 0, iconArray.length - 1)];
    }

    @SuppressWarnings("unchecked")
    @Override
    @SideOnly(Side.CLIENT)
    public void getSubBlocks(Item item, CreativeTabs tab, List list) {
        for (int a = 0; a < iconArray.length; a++) list.add(new ItemStack(item, 1, a));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister iconRegister) {
        iconArray = new IIcon[16];
        iconArray[0] = iconRegister.registerIcon(textureName);

        String tex = textureName + "_"; // 1 2 3 4 5 6 7 8 9 10 11 12 13 14 15
        String[] names = new String[] { "h", "v", "hl", "hr", "vb", "vt", "tl", "tr", "bl", "br", "trb", "trl", "tbl",
                "rbl", "x" };

        for (int a = 1; a < 16; a++) iconArray[a] = iconRegister.registerIcon(tex + names[a - 1]);
    }

    public static int getConnectionMeta(LargeStructureWorld world, Random rand, int x, int y, int z) {
        boolean connectedLeft = false, connectedRight = false, connectedTop = false, connectedBottom = false;

        if (world.getBlock(x, y - 1, z) != BlockList.persegrit || world.getBlock(x, y + 1, z) != BlockList.persegrit) { // xz
                                                                                                                        // plane
            connectedLeft = isConnectable(world, x - 1, y, z);
            connectedRight = isConnectable(world, x + 1, y, z);
            connectedTop = isConnectable(world, x, y, z - 1);
            connectedBottom = isConnectable(world, x, y, z + 1);
        } else if (world.getBlock(x - 1, y, z) != BlockList.persegrit
                || world.getBlock(x + 1, y, z) != BlockList.persegrit) { // yz plane
                    connectedLeft = isConnectable(world, x, y, z - 1);
                    connectedRight = isConnectable(world, x, y, z + 1);
                    connectedTop = isConnectable(world, x, y + 1, z);
                    connectedBottom = isConnectable(world, x, y - 1, z);
                } else
            if (world.getBlock(x, y, z - 1) != BlockList.persegrit
                    || world.getBlock(x, y, z + 1) != BlockList.persegrit) { // xy plane
                        connectedLeft = isConnectable(world, x + 1, y, z);
                        connectedRight = isConnectable(world, x - 1, y, z);
                        connectedTop = isConnectable(world, x, y + 1, z);
                        connectedBottom = isConnectable(world, x, y - 1, z);
                    }

        if (rand.nextBoolean()) {
            boolean oldL = connectedLeft;
            connectedLeft = connectedRight;
            connectedRight = oldL;
        }

        if (rand.nextBoolean()) {
            boolean oldT = connectedTop;
            connectedTop = connectedBottom;
            connectedBottom = oldT;
        }

        if (connectedLeft && connectedRight && connectedTop && connectedBottom) return 15;
        else if (connectedRight && connectedBottom && connectedLeft) return 14;
        else if (connectedTop && connectedBottom && connectedLeft) return 13;
        else if (connectedTop && connectedRight && connectedLeft) return 12;
        else if (connectedTop && connectedRight && connectedBottom) return 11;
        else if (connectedBottom && connectedRight) return 10;
        else if (connectedBottom && connectedLeft) return 9;
        else if (connectedTop && connectedRight) return 8;
        else if (connectedTop && connectedLeft) return 7;
        else if (connectedTop && connectedBottom) return 2;
        else if (connectedLeft && connectedRight) return 1;
        else return 0;
    }

    public static int getEndMeta(LargeStructureWorld world, int addX, int addY, int addZ, boolean wall) {
        if (wall) {
            if (addY == 0) return addX == 1 || addZ == 1 ? 3 : 4;
            else return addY == -1 ? 5 : 6;

        } else {
            if (addX != 0) return addX == -1 ? 3 : 4;
            else if (addZ != 0) return addZ == 1 ? 5 : 6;
        }

        return 0;
    }

    public static boolean isConnectable(LargeStructureWorld world, int x, int y, int z) {
        if (world.getBlock(x, y, z) == BlockList.persegrit) {
            int meta = world.getMetadata(x, y, z);

            if (meta == 0) return false;
            else if (meta >= 3 && meta <= 6) {
                return false;
            } else return true;
        } else return false;
    }
}
