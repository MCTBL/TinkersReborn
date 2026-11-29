package mctbl.tinkersreborn.tools.modifiers;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;

import mctbl.tinkersreborn.library.tools.ToolNBT;
import mctbl.tinkersreborn.library.tools.modifiers.ModifierNBT;
import mctbl.tinkersreborn.library.tools.modifiers.ModifierTrait;
import mctbl.tinkersreborn.util.ToolTagsHelper;

public class ModSharpness extends ModifierTrait {

    public ModSharpness() {
        super("sharpness", 0xFFF6F6, 5, 72);
    }

    @Override
    public void applyEffect(NBTTagCompound rootCompound, NBTTagCompound modifierTag) {
        ModifierNBT.IntegerNBT data = ModifierNBT.readInteger(modifierTag);

        ToolNBT toolData = ToolTagsHelper.getToolOriginStats(rootCompound);
        float attack = toolData.attack;
        int level = data.current / this.countPerLevel;
        for (int count = data.current; count > 0; count--) {
            if (attack <= 10f) {
                // linear scaling from 0.05 to 0.035 per piece till 10 damage
                attack += 0.05f - 0.025f * attack / 10f;
            } else if (attack <= 20f) {
                // 0.035 to 0.02
                attack += 0.025f - 0.01 * attack / 20f;
            } else {
                // flat +0.02
                attack += 0.015;
            }
        }

        // each full level gives a flat 0.25 bonus (1/8 heart), not influenced by dimishing returns
        attack += level * 0.25f;

        // save it to the tool
        attack -= toolData.attack;
        attack += ToolTagsHelper.getAttackStat(rootCompound);
        ToolTagsHelper.setAttackStat(rootCompound, attack);
    }

    @Override
    public void convertTConstractNBT(ItemStack tool, NBTTagCompound tcToolNBTCompound) {
        final int[] intArray = tcToolNBTCompound.getIntArray("ModAttack");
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
    public String getTooltip(NBTTagCompound modifierTag, boolean detailed) {
        return getLeveledTooltip(modifierTag, detailed);
    }
}
