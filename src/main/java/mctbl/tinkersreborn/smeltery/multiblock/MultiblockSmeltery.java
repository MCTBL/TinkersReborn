package mctbl.tinkersreborn.smeltery.multiblock;

import net.minecraft.block.Block;
import net.minecraft.world.World;

import mctbl.tinkersreborn.library.utils.BlockPos;
import mctbl.tinkersreborn.smeltery.TinkersRebornSmeltery;
import mctbl.tinkersreborn.smeltery.entity.SmelteryLogic;

public class MultiblockSmeltery extends MultiblockTinker {

    public boolean hasTank;

    public MultiblockSmeltery(SmelteryLogic smeltery) {
        super(smeltery, true, false, false);

        this.hasTank = false;
    }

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
        if (pos.equals(new BlockPos(tile))) {
            return true;
        }

        if (!isValidSlave(world, pos)) {
            return false;
        }

        final Block b = world.getBlock(pos.getX(), pos.getY(), pos.getZ());
        // we need a tank
        if (b == TinkersRebornSmeltery.lavaTank) {
            hasTank = true;
            return true;
        }

        return tile.validWallBlock(b, pos);
    }

    @Override
    public boolean isFloorBlock(World world, BlockPos pos) {
        // only bricks for the floor
        return tile.validFloorBlock(world.getBlock(pos.getX(), pos.getY(), pos.getZ()), pos);
    }
}
