package mctbl.tinkersreborn.library.event;

import net.minecraft.client.audio.ITickableSound;
import net.minecraft.client.audio.PositionedSound;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import mctbl.tinkersreborn.library.utils.BlockPos;

@SideOnly(Side.CLIENT)
public class SoundFading extends PositionedSound implements ITickableSound {

    protected ISoundSource source;

    public SoundFading(ISoundSource source, BlockPos pos, float volume) {
        super(source.getSound());
        this.repeat = true;
        this.source = source;
        this.volume = volume;
        this.xPosF = pos.getX() + 0.5F;
        this.yPosF = pos.getY() + 0.5F;
        this.zPosF = pos.getZ() + 0.5F;
    }

    @Override
    public void update() {
        if (!source.shouldPlaySound()) {
            this.volume -= 0.02F;
        }
    }

    @Override
    public boolean isDonePlaying() {
        return this.volume <= 0.0F;
    }
}
