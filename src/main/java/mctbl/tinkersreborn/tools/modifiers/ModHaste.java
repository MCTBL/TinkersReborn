package mctbl.tinkersreborn.tools.modifiers;

import java.util.List;
import java.util.Set;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;

import mctbl.tinkersreborn.library.tools.ProjectileLauncherNBT;
import mctbl.tinkersreborn.library.tools.ToolCore;
import mctbl.tinkersreborn.library.tools.ToolNBT;
import mctbl.tinkersreborn.library.tools.modifiers.ModifierNBT;
import mctbl.tinkersreborn.library.tools.modifiers.ModifierTrait;
import mctbl.tinkersreborn.tools.Category;
import mctbl.tinkersreborn.util.TinkersRebornUtils;
import mctbl.tinkersreborn.util.ToolTagsHelper;

public class ModHaste extends ModifierTrait {

    public ModHaste() {
        super("haste", 0x910000, 5, 50);
    }

    @Override
    public void applyEffect(NBTTagCompound rootCompound, NBTTagCompound modifierTag) {
        ModifierNBT.IntegerNBT modData = ModifierNBT.readInteger(modifierTag);

        Set<Category> categories = ImmutableSet.copyOf(ToolTagsHelper.getCategories(rootCompound));
        boolean harvest = categories.contains(Category.HARVEST);
        boolean weapon = categories.contains(Category.WEAPON);
        boolean launcher = categories.contains(Category.LAUNCHER);

        ToolNBT data = ToolTagsHelper.getToolStats(rootCompound);
        int level = modData.current / this.countPerLevel;

        // only boost mining speed if we have a harvest tool
        if (harvest) {
            applyHarvestBoost(modData, data, level);
        }

        // attack speed: each total level adds 0.2 to the modifier, though individual
        // redstone piece above the level add
        // 0.004 each
        // so in short: 0.004 per redstone
        if (weapon) {
            data.attackSpeedMultiplier += getSpeedBonus(modData);
        }

        data.write(ToolTagsHelper.getToolDataNBTSafe(rootCompound));

        // bow speed:
        if (launcher) {
            ProjectileLauncherNBT launcherData = new ProjectileLauncherNBT(
                ToolTagsHelper.getToolDataNBTSafe(rootCompound));
            launcherData.drawSpeed += launcherData.drawSpeed * getDrawspeedBonus(modData);
            launcherData.write(ToolTagsHelper.getToolDataNBTSafe(rootCompound));
        }
    }

    protected void applyHarvestBoost(ModifierNBT.IntegerNBT modData, ToolNBT data, int level) {
        float speed = data.speed;
        final float step1 = 15f;
        final float step2 = 25f;
        for (int count = modData.current; count > 0; count--) {
            if (speed <= step1) {
                speed += 0.15f - 0.05f * speed / step1;
            } else if (speed <= step2) {
                speed += 0.1f - 0.05 * (speed - step1) / (step2 - step1);
            } else {
                speed += 0.05;
            }
        }

        // each full level gives a flat 0.5 bonus, not influenced by dimishing returns
        speed += level * 0.5f;

        // save it to the tool
        data.speed = speed;
    }

    protected float getSpeedBonus(ModifierNBT.IntegerNBT modData) {
        return 0.2f * modData.current / this.countPerLevel;
    }

    protected float getDrawspeedBonus(ModifierNBT.IntegerNBT modData) {
        return 0.1f * modData.current / this.countPerLevel;
    }

    // don't allow on projectiles
    @Override
    public boolean canApplyCustom(ItemStack stack) {
        return !((ToolCore) stack.getItem()).hasCategory(Category.PROJECTILE);
    }

    @Override
    public String getTooltip(NBTTagCompound modifierTag, boolean detailed) {
        return getLeveledTooltip(modifierTag, detailed);
    }

    @Override
    public void convertTConstractNBT(ItemStack tool, NBTTagCompound tcToolNBTCompound) {
        final int[] intArray = tcToolNBTCompound.getIntArray("Redstone");
        if (intArray.length == 3) {
            this.generalSetProgress(tool, intArray[0]);
        }
    }

    @Override
    protected void generalSetProgress(ItemStack tool, int progress) {
        progress = MathHelper.clamp_int(progress, 0, maxLevel * countPerLevel);
        super.generalSetProgress(tool, progress);
    }

    @Override
    public List<String> getExtraInfo(ItemStack tool, NBTTagCompound modifierTag) {
        String loc = TinkersRebornUtils.translate(String.format(LOC_Extra, getIdentifier()));

        Set<Category> categories = ImmutableSet.copyOf(ToolTagsHelper.getCategories(ToolTagsHelper.getTagSafe(tool)));
        boolean weapon = categories.contains(Category.WEAPON);
        boolean launcher = categories.contains(Category.LAUNCHER);

        ImmutableList.Builder<String> builder = ImmutableList.builder();

        if (weapon) {
            float bonus = getSpeedBonus(ModifierNBT.readInteger(modifierTag));
            builder.add(String.format(loc, TinkersRebornUtils.dfPercent.format(bonus)));
        }
        if (launcher) {
            float bonus = getDrawspeedBonus(ModifierNBT.readInteger(modifierTag));
            builder.add(String.format(loc, TinkersRebornUtils.dfPercent.format(bonus)));
        }
        return builder.build();
    }
}
