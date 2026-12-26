package com.hp.malumbackport.registry;

import net.minecraft.world.level.block.SoundType;
import net.minecraftforge.common.util.ForgeSoundType;

/**
 * 二期方块专用 SoundType 定义（波形二极管、瘢石、奇异水晶、彩釉陶瓦）。
 */
public class ModSoundTypes {

    public static final SoundType SPIRIT_DIODE = new ForgeSoundType(
            1.0f, 1.0f,
            ModSounds.SPIRIT_DIODE_BREAK,
            ModSounds.SPIRIT_DIODE_STEP,
            ModSounds.SPIRIT_DIODE_PLACE,
            ModSounds.SPIRIT_DIODE_HIT,
            ModSounds.SPIRIT_DIODE_FALL
    );

    public static final SoundType SCARSTONE = new ForgeSoundType(
            1.0f, 1.0f,
            ModSounds.SCARSTONE_BREAK,
            ModSounds.SCARSTONE_STEP,
            ModSounds.SCARSTONE_PLACE,
            ModSounds.SCARSTONE_HIT,
            ModSounds.SCARSTONE_FALL
    );

    public static final SoundType STRANGE_CRYSTAL = new ForgeSoundType(
            1.0f, 1.0f,
            ModSounds.STRANGE_CRYSTAL_BREAK,
            ModSounds.STRANGE_CRYSTAL_STEP,
            ModSounds.STRANGE_CRYSTAL_PLACE,
            ModSounds.STRANGE_CRYSTAL_HIT,
            ModSounds.STRANGE_CRYSTAL_FALL
    );

    public static final SoundType VARNISHED_TERRACOTTA = new ForgeSoundType(
            1.0f, 1.0f,
            ModSounds.VARNISHED_TERRACOTTA_BREAK,
            ModSounds.VARNISHED_TERRACOTTA_STEP,
            ModSounds.VARNISHED_TERRACOTTA_PLACE,
            ModSounds.VARNISHED_TERRACOTTA_HIT,
            ModSounds.VARNISHED_TERRACOTTA_FALL
    );
}
