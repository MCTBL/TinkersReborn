package mctbl.tinkersreborn.library.entity;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.util.ForgeDirection;

import mctbl.tinkersreborn.library.blocks.IActiveLogic;
import mctbl.tinkersreborn.library.entity.multiblock.MultiblockCuboid;
import mctbl.tinkersreborn.library.entity.multiblock.MultiblockDetection;
import mctbl.tinkersreborn.library.utils.BlockPos;
import mctbl.tinkersreborn.smeltery.entity.ItemIOHatchLogic;
import mctbl.tinkersreborn.util.TinkersRebornUtils;

public abstract class TinkersRebornMultiBlockInvenotryLogic<T extends MultiblockDetection>
    extends TinkersRebornInventoryLogic implements IMasterLogic, IActiveLogic {

    // NBT Tags
    public static final String TAG_TANKS = "tanks";
    public static final String TAG_FUEL_QUALITY = "fuelQuality";
    public static final String TAG_CURRENT_FUEL = "currentFuel";
    public static final String TAG_CURRENT_TANK = "currentTank";
    public static final String TAG_ACTIVE = "active";
    public static final String TAG_MINPOS = "minPos";
    public static final String TAG_MAXPOS = "maxPos";
    protected static final int TIME_FACTOR = 8;
    public static final BlockPos DEFAULT_POS = BlockPos.of(0, 0, 0);

    // Info about the structure/multiblock
    protected MultiblockDetection.MultiblockStructure info;
    protected T multiblock;
    /** smallest coordinate INSIDE the multiblock */
    public BlockPos minPos = DEFAULT_POS;
    /** biggest coordinate INSIDE the multiblock */
    public BlockPos maxPos = DEFAULT_POS;
    public boolean validStructure;
    protected int tickCounter = 0;
    protected int secondCounter = 0;
    protected boolean needsUpdate;
    /**
     * used by {@link #checkSteppingingValid()} and {@link #stepNextInnerPos()}
     */
    protected BlockPos nextCheckInner;
    /**
     * @see #getDefaultName
     */
    protected String name;

    public int blocksPerLayer;
    public int multiLayers;
    protected Block controller;

    protected final List<Block> validWall;
    protected final List<Block> validCeiling;
    protected final List<Block> validFloor;

    protected final List<BlockPos> tempList = new ArrayList<>();

    protected TinkersRebornMultiBlockInvenotryLogic(String name, Block block) {
        super(0);
        this.controller = block;
        this.name = "tinkersreborn.gui." + name;

        List<Block> tempValidWall = new ArrayList<>();
        List<Block> tempValidCeiling = new ArrayList<>();
        List<Block> tempValidFloor = new ArrayList<>();

        initValidBlock(tempValidWall, tempValidCeiling, tempValidFloor);

        this.validWall = Collections.unmodifiableList(tempValidWall);
        this.validCeiling = Collections.unmodifiableList(tempValidCeiling);
        this.validFloor = Collections.unmodifiableList(tempValidFloor);
    }

    protected abstract void initValidBlock(List<Block> tempValidWall, List<Block> tempValidCeiling,
        List<Block> tempValidFloor);

    /** Call in the constructor. Set the multiblock */
    protected void setMultiblock(T multiblock) {
        this.multiblock = multiblock;
    }

    @Override
    public void checkWholeStructureValid() {
        if (this.worldObj.isRemote) return;

        boolean wasActive = this.getActive();

        ForgeDirection in = this.getForgeDirection()
            .getOpposite();
        // we only check if the chunks we want to check are loaded. Otherwise we assume
        // the previous state is/was correct
        if (info == null || multiblock.checkIfMultiblockCanBeRechecked(this.worldObj, info)) {
            MultiblockDetection.MultiblockStructure structure = multiblock.detectMultiblock(
                this.worldObj,
                this.getBlockPos()
                    .offset(in),
                this.getMaxMultiSize());
            if (structure == null) {
                this.setActive(false);
                this.reset();
                updateStructureInfoInternal(null);
            } else {
                // we found a valid tank. booyah!
                this.setActive(true);
                MultiblockDetection.assignMultiBlock(this.worldObj, this.getBlockPos(), structure.blocks);
                updateStructureInfoInternal(structure);
                // we still have to update since something caused us to rebuild our stats
                // might be the tank size changed
                if (wasActive) {
                    this.worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
                    // this.worldObj
                    // .notifyBlockChange(xCoord, yCoord, zCoord, this.worldObj.getBlock(xCoord, yCoord, zCoord));
                    this.markDirty();
                }
            }
        }

        // mark the block for updating so the controller block updates its graphics
        if (wasActive != this.getActive()) {
            this.worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
            // this.worldObj.notifyBlockChange(xCoord, yCoord, zCoord, this.worldObj.getBlock(xCoord, yCoord, zCoord));
            this.markDirty();
        }
    }

    protected final void updateStructureInfoInternal(MultiblockDetection.MultiblockStructure structure) {
        info = structure;

        if (structure == null) {
            structure = new MultiblockDetection.MultiblockStructure(0, 0, 0, Arrays.asList(this.getBlockPos()));
        }
        boolean hasCeiling = false;
        if (multiblock instanceof MultiblockCuboid cuboid) {
            hasCeiling = cuboid.hasCeiling;
        }

        if (info != null) {
            minPos = info.minPos.add(1, 1, 1); // add walls and floor
            maxPos = info.maxPos.add(-1, hasCeiling ? -1 : 0, -1); // subtract walls, no ceiling
        } else {
            minPos = maxPos = this.getBlockPos();
        }
        updateStructureInfo(structure);
    }

    protected abstract void updateStructureInfo(MultiblockDetection.MultiblockStructure structure);

    protected void adjustLayers() {
        this.blocksPerLayer = (this.maxPos.x - this.minPos.x + 1) * (this.maxPos.z - this.minPos.z + 1);
        this.multiLayers = (this.maxPos.y - this.minPos.y + 1);
        this.resizeInventory(calculateInnerBlockCount());
    }

    @Override
    public int calculateInnerBlockCount() {
        return this.blocksPerLayer * this.multiLayers;
    }

    protected void reset() {
        this.setActive(false);
        this.blocksPerLayer = 0;
        this.multiLayers = 0;
    }

    public boolean validCeilingBlock(Block b, BlockPos pos) {
        return validCeiling.contains(b);
    }

    public boolean validFrameBlock(Block b, BlockPos pos) {
        return validWall.contains(b);
    }

    public boolean validWallBlock(Block b, BlockPos pos) {
        return validWall.contains(b);
    }

    public boolean validFloorBlock(Block b, BlockPos pos) {
        return validFloor.contains(b);
    }

    @Override
    public void notifyChange(IServantLogic servant, int x, int y, int z) {
        this.checkWholeStructureValid();
    }

    @Override
    public boolean getActive() {
        return this.validStructure;
    }

    @Override
    public void setActive(boolean flag) {
        this.validStructure = flag;
        worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
    }

    @Override
    protected String getDefaultName() {
        return this.name;
    }

    @Override
    public void updateEntity() {
        if (this.worldObj.isRemote) return;
        this.tickPre();
        if ((!this.getActive() && this.tickCounter == 0) || this.needsUpdate) {
            // check for once per second
            this.needsUpdate = false;
            this.checkWholeStructureValid();
        } else if (this.getActive() && this.tickCounter == 0) {
            // called every second, we check every 15s or so
            if (++this.secondCounter >= 15) {
                this.secondCounter = 0;
                this.checkWholeStructureValid();
            } else {
                this.checkSteppingingValid();
            }
        }
        this.tickPost();
        this.tickCounter = (this.tickCounter + 1) % 20;
    }

    @Override
    public void writeToNBT(NBTTagCompound tags) {
        super.writeToNBT(tags);

        tags.setBoolean(TAG_ACTIVE, validStructure);
        tags.setTag(TAG_MINPOS, writePos(minPos));
        tags.setTag(TAG_MAXPOS, writePos(maxPos));
    }

    @Override
    public void readFromNBT(NBTTagCompound tags) {
        super.readFromNBT(tags);

        validStructure = tags.getBoolean(TAG_ACTIVE);
        minPos = readPos(tags.getCompoundTag(TAG_MINPOS));
        maxPos = readPos(tags.getCompoundTag(TAG_MAXPOS));

        needsUpdate = true;
    }

    public static NBTTagCompound writePos(BlockPos pos) {
        NBTTagCompound tag = new NBTTagCompound();
        if (pos != null) {
            tag.setInteger("x", pos.getX());
            tag.setInteger("y", pos.getY());
            tag.setInteger("z", pos.getZ());
        }
        return tag;
    }

    public static BlockPos readPos(NBTTagCompound tag) {
        if (tag != null) {
            return new BlockPos(tag.getInteger("x"), tag.getInteger("y"), tag.getInteger("z"));
        }
        return null;
    }

    protected void resizeInventory(int newSize) {
        ItemStack[] oldInv = this.inventory;
        this.inventory = new ItemStack[newSize];
        int loopIdx = Math.min(oldInv.length, this.inventory.length);
        System.arraycopy(oldInv, 0, this.inventory, 0, loopIdx);
        for (int idx = loopIdx; idx < oldInv.length; idx++) {
            if (oldInv[idx] != null && oldInv[idx].stackSize != 0) TinkersRebornUtils.dropItemAtPos(
                this.worldObj,
                this.getBlockPos()
                    .offset(this.faceDirection),
                oldInv[idx]);
        }
    }

    /**
     * special for {@link ItemIOHatchLogic#canExtractItem(int, ItemStack, int)}
     * 
     * @param slot
     * @param stack
     * @return
     */
    public abstract boolean canExtractItem(int slot, ItemStack stack);
}
