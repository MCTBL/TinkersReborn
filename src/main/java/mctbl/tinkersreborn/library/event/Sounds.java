package mctbl.tinkersreborn.library.event;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.play.server.S29PacketSoundEffect;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

public class Sounds {

    private Sounds() {}

    private static final Map<String, ResourceLocation> SOUNDS = new HashMap<>();

    public static final String saw = sound("little_saw");
    public static final String sizzle = sound("sizzle");
    public static final String sweep = sound("sweep");
    public static final String crit_hit = sound("crit");

    public static final String stone_hit = sound("stone_hit");
    public static final String wood_hit = sound("wood_hit");

    public static final String crossbow_reload = sound("crossbow_reload");
    public static final String chime = sound("chime");

    public static final String toy_squeak = sound("toy_squeak");
    public static final String nodamage = sound("nodamage");
    public static final String turn_page = sound("turn_page");
    public static final String blocking = sound("blocking");
    public static final String blocking_break = sound("blocking_faild");

    public static final String smeltery_loop = sound("smeltery_loop");

    private static String sound(String name) {
        String soundName = "tinkersreborn:" + name;
        SOUNDS.put(soundName, new ResourceLocation(soundName));
        return soundName;
    }

    public static ResourceLocation getSoundResourceLocation(String name) {
        return SOUNDS.get(name);
    }

    public static void playSoundForAll(Entity entity, String sound, float volume, float pitch) {
        entity.worldObj.playSoundAtEntity(entity, sound, volume, pitch);
    }

    public static void playSoundForPlayer(Entity entity, String sound, float volume, float pitch) {
        if (entity instanceof EntityPlayerMP player) {
            player.playerNetServerHandler
                .sendPacket(new S29PacketSoundEffect(sound, entity.posX, entity.posY, entity.posZ, volume, pitch));
        }
    }

    public static void playSoundAtPos(World world, double x, double y, double z, String sound, float volume,
        float pitch) {
        world.playSoundEffect(x, y, z, sound, volume, pitch);
    }
}
