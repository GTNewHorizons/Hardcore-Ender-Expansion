package chylex.hee.system.savedata.types;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagDouble;
import net.minecraft.nbt.NBTTagList;
import net.minecraftforge.common.util.Constants.NBT;

import chylex.hee.system.savedata.WorldSavefile;
import gnu.trove.iterator.TByteObjectIterator;
import gnu.trove.iterator.TLongObjectIterator;
import gnu.trove.map.hash.TByteObjectHashMap;
import gnu.trove.map.hash.TLongObjectHashMap;

public class WorldGenSavefile extends WorldSavefile {

    private static final long CHUNK_COORDINATE_OFFSET = 1875000L;
    private static final long PACKED_COORDINATE_BITS = 24L;
    private static final long PACKED_Z_MASK = (1L << PACKED_COORDINATE_BITS) - 1L;

    public enum WorldGenElement {

        DUNGEON_TOWER(1),
        BIOME_ISLAND(6),
        LEGACY_UNUSED(0);

        private final byte rad;

        private WorldGenElement(int rad) {
            this.rad = (byte) rad;
        }
    }

    private final TLongObjectHashMap<WorldGenElement> elements = new TLongObjectHashMap<>();

    public WorldGenSavefile() {
        super("worldgen.nbt");
    }

    public void addElementAt(int chunkX, int chunkZ, WorldGenElement element) {
        elements.put(packChunkPosition(chunkX, chunkZ), element);
        setModified();
    }

    public boolean isAreaBlocked(int chunkX, int chunkZ, WorldGenElement element) {
        for (TLongObjectIterator<WorldGenElement> iter = elements.iterator(); iter.hasNext();) {
            iter.advance();

            if (Math.abs(getX(iter.key()) - chunkX) <= iter.value().rad + element.rad
                    && Math.abs(getZ(iter.key()) - chunkZ) <= iter.value().rad + element.rad) {
                return true;
            }
        }

        return false;
    }

    private final long packChunkPosition(int x, int z) {
        if (x >= -CHUNK_COORDINATE_OFFSET && z >= -CHUNK_COORDINATE_OFFSET
                && x < CHUNK_COORDINATE_OFFSET
                && z < CHUNK_COORDINATE_OFFSET)
            return ((x + CHUNK_COORDINATE_OFFSET) << PACKED_COORDINATE_BITS) | (z + CHUNK_COORDINATE_OFFSET);
        else return Long.MAX_VALUE;
    }

    private static final int getX(long pos) {
        return (int) ((pos >> PACKED_COORDINATE_BITS) - CHUNK_COORDINATE_OFFSET);
    }

    private static final int getZ(long pos) {
        return (int) ((pos & PACKED_Z_MASK) - CHUNK_COORDINATE_OFFSET);
    }

    @Override
    protected void onSave(NBTTagCompound nbt) {
        TByteObjectHashMap<NBTTagList> saved = new TByteObjectHashMap<>();
        byte ord;

        for (TLongObjectIterator<WorldGenElement> iter = elements.iterator(); iter.hasNext();) {
            iter.advance();
            ord = (byte) iter.value().ordinal();

            if (!saved.containsKey(ord)) saved.put(ord, new NBTTagList());
            saved.get(ord).appendTag(new NBTTagDouble(Double.longBitsToDouble(iter.key())));
        }

        for (TByteObjectIterator<NBTTagList> iter = saved.iterator(); iter.hasNext();) {
            iter.advance();
            nbt.setTag(String.valueOf(iter.key()), iter.value());
        }
    }

    @Override
    protected void onLoad(NBTTagCompound nbt) {
        WorldGenElement[] vals = WorldGenElement.values();

        for (int a = 0; a < vals.length; a++) {
            NBTTagList list = nbt.getTagList(String.valueOf(a), NBT.TAG_DOUBLE);

            for (int index = 0; index < list.tagCount(); index++) {
                elements.put(Double.doubleToLongBits(list.func_150309_d(index)), vals[a]);
            }
        }
    }
}
