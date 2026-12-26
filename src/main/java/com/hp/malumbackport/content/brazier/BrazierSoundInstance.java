package com.hp.malumbackport.content.brazier;

import com.hp.malumbackport.registry.ModSounds;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import team.lodestar.lodestone.systems.sound.CachedBlockEntitySoundInstance;

/**
 * 魂缚火盆仪式进行期间的客户端循环环境音效实例。
 */
@OnlyIn(Dist.CLIENT)
public class BrazierSoundInstance extends CachedBlockEntitySoundInstance<SoulBrazierBlockEntity> {

    public BrazierSoundInstance(SoulBrazierBlockEntity blockEntity, float volume, float pitch) {
        super(blockEntity, ModSounds.BRAZIER_LOOP, volume, pitch);
        this.x = blockEntity.getBlockPos().getX() + 0.5f;
        this.y = blockEntity.getBlockPos().getY() + 0.5f;
        this.z = blockEntity.getBlockPos().getZ() + 0.5f;
        this.pitch = 0.8f;
    }

    @Override
    public void tick() {
        if (blockEntity.isIdle()) {
            stop();
        }
        super.tick();
    }

    public static void playSound(SoulBrazierBlockEntity blockEntity) {
        playSound(blockEntity, new BrazierSoundInstance(blockEntity, 1.0f, 1.0f));
    }
}
