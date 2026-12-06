package mctbl.tinkersreborn.common;

import net.minecraft.client.audio.ISound;
import net.minecraft.item.ItemStack;

public class TinkersRebornGeneralProxyCommon {

    public void preInit() {}

    public void init() {}

    public void postInit() {}

    public void openManual(ItemStack stack) {
        // Dedicated server does nothing.
    }

    public void playSound(ISound sound) {
        // do nothing in server
    }
}
