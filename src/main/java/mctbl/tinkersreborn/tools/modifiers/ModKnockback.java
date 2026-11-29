package mctbl.tinkersreborn.tools.modifiers;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;

import mctbl.tinkersreborn.library.tools.modifiers.ModifierNBT;
import mctbl.tinkersreborn.library.tools.modifiers.ModifierTrait;
import mctbl.tinkersreborn.util.ToolTagsHelper;

public class ModKnockback extends ModifierTrait {

    public ModKnockback() {
        super("knockback", 0x9F9F9F, 99, 10); // the sky is the limit, wheeeee
    }

    @Override
    public float knockBack(ItemStack tool, EntityLivingBase player, EntityLivingBase target, float damage,
        float knockback, float newKnockback, boolean isCritical) {
        return newKnockback + calcKnockback(ToolTagsHelper.getModifierTag(tool, identifier));
    }

    protected float calcKnockback(NBTTagCompound modifierTag) {
        ModifierNBT.IntegerNBT data = ModifierNBT.readInteger(modifierTag);
        return data.current * 0.1f;
    }

    @Override
    public void convertTConstractNBT(ItemStack tool, NBTTagCompound tcToolNBTCompound) {
        final int[] intArray = tcToolNBTCompound.getIntArray("Piston");
        if (intArray.length == 3) {
            this.generalSetProgress(tool, intArray[0]);
        }
    }

    @Override
    protected void generalSetProgress(ItemStack tool, int progress) {
        progress = MathHelper.clamp_int(progress, 0, maxLevel * countPerLevel);
        super.generalSetProgress(tool, progress);
    }
}
