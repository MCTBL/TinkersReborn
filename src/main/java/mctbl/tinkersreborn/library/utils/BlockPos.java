package mctbl.tinkersreborn.library.utils;

import java.util.Iterator;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.ChunkPosition;
import net.minecraftforge.common.util.ForgeDirection;

import com.google.common.collect.AbstractIterator;

public class BlockPos implements Comparable<BlockPos> {

    public int x;
    public int y;
    public int z;

    public static BlockPos of(int x, int y, int z) {
        return new BlockPos(x, y, z);
    }

    public static BlockPos of(float x, float y, float z) {
        return new BlockPos(MathHelper.floor_float(x), MathHelper.floor_float(y), MathHelper.floor_float(z));
    }

    public static BlockPos of(double x, double y, double z) {
        return new BlockPos(MathHelper.floor_double(x), MathHelper.floor_double(y), MathHelper.floor_double(z));
    }

    public BlockPos() {
        super();
    }

    public BlockPos set(int x, int y, int z) {
        this.x = x;
        this.y = y;
        this.z = z;
        return this;
    }

    public BlockPos(int x, int y, int z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public BlockPos(ChunkPosition chunkPosition) {
        this(chunkPosition.chunkPosX, chunkPosition.chunkPosY, chunkPosition.chunkPosZ);
    }

    public BlockPos(TileEntity entity) {
        this(entity.xCoord, entity.yCoord, entity.zCoord);
    }

    public int getX() {
        return this.x;
    }

    public int getY() {
        return this.y;
    }

    public int getZ() {
        return this.z;
    }

    /**
     * Offset this BlockPos 1 block up
     */
    public BlockPos up() {
        return this.up(1);
    }

    /**
     * Offset this BlockPos n blocks up
     */
    public BlockPos up(int n) {
        return this.offset(ForgeDirection.UP, n);
    }

    /**
     * Offset this BlockPos 1 block down
     */
    public BlockPos down() {
        return this.down(1);
    }

    /**
     * Offset this BlockPos n blocks down
     */
    public BlockPos down(int n) {
        return this.offset(ForgeDirection.DOWN, n);
    }

    /**
     * Offset this BlockPos 1 block in northern direction
     */
    public BlockPos north() {
        return this.north(1);
    }

    /**
     * Offset this BlockPos n blocks in northern direction
     */
    public BlockPos north(int n) {
        return this.offset(ForgeDirection.NORTH, n);
    }

    /**
     * Offset this BlockPos 1 block in southern direction
     */
    public BlockPos south() {
        return this.south(1);
    }

    /**
     * Offset this BlockPos n blocks in southern direction
     */
    public BlockPos south(int n) {
        return this.offset(ForgeDirection.SOUTH, n);
    }

    /**
     * Offset this BlockPos 1 block in western direction
     */
    public BlockPos west() {
        return this.west(1);
    }

    /**
     * Offset this BlockPos n blocks in western direction
     */
    public BlockPos west(int n) {
        return this.offset(ForgeDirection.WEST, n);
    }

    /**
     * Offset this BlockPos 1 block in eastern direction
     */
    public BlockPos east() {
        return this.east(1);
    }

    /**
     * Offset this BlockPos n blocks in eastern direction
     */
    public BlockPos east(int n) {
        return this.offset(ForgeDirection.EAST, n);
    }

    public BlockPos offset(ForgeDirection d) {
        return offset(d, 1);
    }

    public BlockPos offset(ForgeDirection d, int n) {
        return new BlockPos(this.x + d.offsetX * n, this.y + d.offsetY * n, this.z + d.offsetZ * n);
    }

    public BlockPos offset(int x, int y, int z) {
        return new BlockPos(this.x + x, this.y + y, this.z + z);
    }

    public BlockPos copy() {
        return new BlockPos(this.x, this.y, this.z);
    }

    @Override
    public String toString() {
        return "(" + x + ", " + y + ", " + z + ")";
    }

    /**
     * Returns an iterable of all BlockPos objects within the specified box. The
     * range is inclusive.
     *
     * @param from the starting BlockPos of the box
     * @param to   the ending BlockPos of the box
     * @return an iterable of all BlockPos objects within the box
     */
    public static Iterable<BlockPos> getAllInBox(BlockPos from, BlockPos to) {
        return getAllInBox(
            Math.min(from.getX(), to.getX()),
            Math.min(from.getY(), to.getY()),
            Math.min(from.getZ(), to.getZ()),
            Math.max(from.getX(), to.getX()),
            Math.max(from.getY(), to.getY()),
            Math.max(from.getZ(), to.getZ()));
    }

    /**
     * Returns an iterable of BlockPos objects representing all positions within the
     * specified box. The range is inclusive.
     *
     * @param xMin The minimum x-coordinate of the box.
     * @param yMin The minimum y-coordinate of the box.
     * @param zMin The minimum z-coordinate of the box.
     * @param xMax The maximum x-coordinate of the box.
     * @param yMax The maximum y-coordinate of the box.
     * @param zMax The maximum z-coordinate of the box.
     * @return An iterable of BlockPos objects representing all positions within the
     *         specified box.
     */
    public static Iterable<BlockPos> getAllInBox(final int xMin, final int yMin, final int zMin, final int xMax,
        final int yMax, final int zMax) {
        return new Iterable<>() {

            public Iterator<BlockPos> iterator() {
                return new AbstractIterator<>() {

                    private BlockPos pos;

                    protected BlockPos computeNext() {
                        if (this.pos == null) {
                            this.pos = new BlockPos(xMin, yMin, zMin);
                            return this.pos;
                        } else if (this.pos.x == xMax && this.pos.y == yMax && this.pos.z == zMax) {
                            return this.endOfData();
                        } else {
                            if (this.pos.x < xMax) {
                                ++this.pos.x;
                            } else if (this.pos.y < yMax) {
                                this.pos.x = xMin;
                                ++this.pos.y;
                            } else if (this.pos.z < zMax) {
                                this.pos.x = xMin;
                                this.pos.y = yMin;
                                ++this.pos.z;
                            }

                            return this.pos;
                        }
                    }
                };
            }
        };
    }

    @Override
    public int compareTo(BlockPos o) {
        if (this.getY() == o.getY()) {
            return this.getZ() == o.getZ() ? this.getX() - o.getX() : this.getZ() - o.getZ();
        } else {
            return this.getY() - o.getY();
        }
    }

    public BlockPos add(int x, int y, int z) {
        BlockPos newPos = new BlockPos(this.x, this.y, this.z);
        newPos.x += x;
        newPos.y += y;
        newPos.z += z;
        return newPos;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof BlockPos)) return false;
        BlockPos other = (BlockPos) obj;
        return x == other.x && y == other.y && z == other.z;
    }

    public boolean equals(int x, int y, int z) {
        return this.x == x && this.y == y && this.z == z;
    }

    @Override
    public int hashCode() {
        int result = x;
        result = 31 * result + y;
        result = 31 * result + z;
        return result;
    }
}
