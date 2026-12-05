package mctbl.tinkersreborn.smeltery.multiblock;

import net.minecraft.block.Block;
import net.minecraft.world.World;

import mctbl.tinkersreborn.library.utils.BlockPos;
import mctbl.tinkersreborn.smeltery.TinkersRebornSmeltery;
import mctbl.tinkersreborn.smeltery.entity.FurnaceLogic;

public class MultiblockFurnace extends MultiblockTinker {

    public boolean hasTank;

    public MultiblockFurnace(FurnaceLogic furnace) {
        // perfect cubes only
        super(furnace, true, true, true);
    }

    // we need a tank bro
    @Override
    public MultiblockStructure detectMultiblock(World world, BlockPos center, int limit) {
        hasTank = false;
        MultiblockStructure ret = super.detectMultiblock(world, center, limit);
        if (!hasTank) {
            return null;
        }
        return ret;
    }

    @Override
    public boolean isValidBlock(World world, BlockPos pos) {
        // controller always is valid
        if (pos.equals(tile.getBlockPos())) {
            return true;
        }

        if (!isValidSlave(world, pos)) {
            return false;
        }

        final Block b = world.getBlock(pos.getX(), pos.getY(), pos.getZ());

        // only seared blocks in the main structure
        return tile.validWallBlock(b, pos);
    }

    @Override
    public boolean isCeilingBlock(World world, BlockPos pos) {
        // controller always is valid
        if (pos.equals(tile.getBlockPos())) {
            return true;
        }

        if (!isValidSlave(world, pos)) {
            return false;
        }

        final Block b = world.getBlock(pos.getX(), pos.getY(), pos.getZ());

        return tile.validCeilingBlock(b, pos);
    }

    @Override
    public boolean isFrameBlock(World world, BlockPos pos, EnumFrameType type) {
        // controller always is valid
        if (pos.equals(tile.getBlockPos())) {
            return true;
        }

        if (!isValidSlave(world, pos)) {
            return false;
        }

        // we need a tank, but they are only valid in the frame
        final Block b = world.getBlock(pos.getX(), pos.getY(), pos.getZ());
        if (b == TinkersRebornSmeltery.lavaTank) {
            hasTank = true;
            return true;
        }

        // anything is allowed on the ceiling and floor of the frame, just the walls matter
        if (type != EnumFrameType.WALL) {
            return true;
        }

        // the above also allows slabs and stairs on the ceiling, so no need to add it here
        return tile.validFrameBlock(b, pos);
    }
}
