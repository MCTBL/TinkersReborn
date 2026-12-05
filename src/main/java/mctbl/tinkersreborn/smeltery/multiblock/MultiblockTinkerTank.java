package mctbl.tinkersreborn.smeltery.multiblock;

import net.minecraft.block.Block;
import net.minecraft.world.World;

import mctbl.tinkersreborn.library.utils.BlockPos;
import mctbl.tinkersreborn.smeltery.entity.TinkerTankLogic;

public class MultiblockTinkerTank extends MultiblockTinker {

    public MultiblockTinkerTank(TinkerTankLogic tank) {
        // ceiling, floor, and walls
        super(tank, true, true, true);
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

        // main structure can use anything
        return tile.validWallBlock(b, pos);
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

        // the side frames are fine to be anything like normal blocks
        final Block block = world.getBlock(pos.getX(), pos.getY(), pos.getZ());

        if (type == EnumFrameType.WALL) {
            return tile.validWallBlock(block, pos);
        }

        // the bottom and top frames have to be seared blocks or drains, for structure
        return tile.validFrameBlock(block, pos);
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

        // allow stairs and slabs, but they must be upside down
        final Block block = world.getBlock(pos.getX(), pos.getY(), pos.getZ());

        return tile.validCeilingBlock(block, pos);
    }

    @Override
    public boolean isFloorBlock(World world, BlockPos pos) {
        // only bricks for the floor
        // controller always is valid
        if (pos.equals(tile.getBlockPos())) {
            return true;
        }

        if (!isValidSlave(world, pos)) {
            return false;
        }

        // the side frames are fine to be anything like normal blocks
        final Block block = world.getBlock(pos.getX(), pos.getY(), pos.getZ());

        // the bottom and top frames have to be seared blocks or drains, for structure
        return tile.validFloorBlock(block, pos);
    }
}
