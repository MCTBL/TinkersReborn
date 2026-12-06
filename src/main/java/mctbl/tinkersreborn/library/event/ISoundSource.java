package mctbl.tinkersreborn.library.event;

import net.minecraft.util.ResourceLocation;

public interface ISoundSource {

    boolean shouldPlaySound();

    ResourceLocation getSound();

}
