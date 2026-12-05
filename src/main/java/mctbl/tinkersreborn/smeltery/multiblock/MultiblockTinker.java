package mctbl.tinkersreborn.smeltery.multiblock;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import mctbl.tinkersreborn.library.entity.TinkersRebornMultiBlockInvenotryLogic;
import mctbl.tinkersreborn.library.entity.multiblock.MultiblockCuboid;
import mctbl.tinkersreborn.library.utils.BlockPos;
import mctbl.tinkersreborn.smeltery.entity.MultiServantLogic;

public abstract class MultiblockTinker extends MultiblockCuboid {

    public final TinkersRebornMultiBlockInvenotryLogic<?> tile;

    protected MultiblockTinker(TinkersRebornMultiBlockInvenotryLogic<?> tile, boolean hasFloor, boolean hasFrame,
        boolean hasCeiling) {
        super(hasFloor, hasFrame, hasCeiling);
        this.tile = tile;
    }

    protected boolean isValidSlave(World world, BlockPos pos) {
        if (!world.blockExists(pos.getX(), pos.getY(), pos.getZ())) {
            return false;
        }
        TileEntity te = world.getTileEntity(pos.getX(), pos.getY(), pos.getZ());

        // slave-blocks are only allowed if they already belong to this smeltery
        return !(te instanceof MultiServantLogic slave && slave.hasValidMaster()
            && !new BlockPos(tile).equals(slave.getMasterPosition()));
    }
}
