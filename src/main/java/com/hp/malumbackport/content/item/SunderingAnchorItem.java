package com.hp.malumbackport.content.item;

import com.google.common.collect.ImmutableMultimap;
import com.hp.malumbackport.content.entity.SunderingAnchorProjectileEntity;
import com.hp.malumbackport.core.system.DelayedDamageHandler;
import com.hp.malumbackport.network.ModNetwork;
import com.hp.malumbackport.network.SpawnBackportParticlePacket;
import com.hp.malumbackport.registry.ModDamageTypes;
import com.hp.malumbackport.registry.ModItems;
import com.hp.malumbackport.registry.ModMobEffects;
import com.hp.malumbackport.registry.ModSounds;
import com.hp.malumbackport.registry.ModTags;
import com.sammy.malum.common.item.IMalumEventResponderItem;
import com.sammy.malum.common.item.ISpiritAffiliatedItem;
import com.sammy.malum.core.systems.spirit.MalumSpiritType;
import com.sammy.malum.registry.common.SpiritTypeRegistry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import team.lodestar.lodestone.helpers.EntityHelper;
import team.lodestar.lodestone.helpers.RandomHelper;
import team.lodestar.lodestone.helpers.SoundHelper;
import team.lodestar.lodestone.registry.common.LodestoneAttributeRegistry;
import team.lodestar.lodestone.registry.common.tag.LodestoneDamageTypeTags;
import team.lodestar.lodestone.systems.item.ModCombatItem;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 裂界锚（Sundering Anchor）：
 * 右键投掷裂界锚投射物并将当前槽位替换为锚之灵魂占位物品；
 * 近战挥砍触发双段物理+魔法延迟连击并叠加憎恨（Hatred）状态效果。
 */
public class SunderingAnchorItem extends ModCombatItem implements IMalumEventResponderItem, ISpiritAffiliatedItem {

    public static final List<MalumSpiritType> SPIRITS = List.of(
            SpiritTypeRegistry.INFERNAL_SPIRIT,
            SpiritTypeRegistry.SACRED_SPIRIT,
            SpiritTypeRegistry.AQUEOUS_SPIRIT,
            SpiritTypeRegistry.EARTHEN_SPIRIT
    );

    public final float magicDamage;

    public SunderingAnchorItem(Tier tier, float magicDamage, Properties properties) {
        super(tier, -2.0f, -2.0f, properties);
        this.magicDamage = magicDamage;
    }

    public static MalumSpiritType getSunderingAnchorSpirit() {
        return SPIRITS.get(ThreadLocalRandom.current().nextInt(SPIRITS.size()));
    }

    @Override
    public ImmutableMultimap.Builder<Attribute, AttributeModifier> createExtraAttributes() {
        ImmutableMultimap.Builder<Attribute, AttributeModifier> builder = new ImmutableMultimap.Builder<>();
        builder.put(LodestoneAttributeRegistry.MAGIC_DAMAGE.get(),
                new AttributeModifier(LodestoneAttributeRegistry.UUIDS.get(LodestoneAttributeRegistry.MAGIC_DAMAGE),
                        "Weapon magic damage", magicDamage, AttributeModifier.Operation.ADDITION));
        return builder;
    }

    @Override
    public MalumSpiritType getDefiningSpiritType() {
        return getSunderingAnchorSpirit();
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        if (state.is(Blocks.COBWEB)) {
            return 15.0F;
        }
        if (state.is(ModTags.Blocks.SUNDERING_ANCHOR_KNIFE_MINEABLE)) {
            return getTier().getSpeed();
        }
        if (state.is(BlockTags.SWORD_EFFICIENT)) {
            return 1.5F;
        }
        return super.getDestroySpeed(stack, state);
    }

    @Override
    public boolean isCorrectToolForDrops(BlockState state) {
        return state.is(Blocks.COBWEB) || state.is(ModTags.Blocks.SUNDERING_ANCHOR_KNIFE_MINEABLE) || super.isCorrectToolForDrops(state);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand usedHand) {
        ItemStack stack = player.getItemInHand(usedHand);
        double reach = player.getAttributeValue(ForgeMod.BLOCK_REACH.get());
        HitResult pickResult = player.pick(reach, 0.0f, false);
        if (pickResult instanceof BlockHitResult blockHitResult) {
            if (level.getBlockState(blockHitResult.getBlockPos()).is(ModTags.Blocks.SUNDERING_ANCHOR_KNIFE_MINEABLE)) {
                return InteractionResultHolder.pass(stack);
            }
        }
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.pass(stack);
        }
        if (player instanceof ServerPlayer serverPlayer) {
            int slot = usedHand == InteractionHand.OFF_HAND
                    ? player.getInventory().getContainerSize() - 1
                    : player.getInventory().selected;
            float physicalDamage = (float) player.getAttributes().getValue(Attributes.ATTACK_DAMAGE);
            float magic = (float) player.getAttributes().getValue(LodestoneAttributeRegistry.MAGIC_DAMAGE.get());
            Vec3 pos = getProjectileSpawnPos(player, usedHand, 0.5f, 0.5f);
            SunderingAnchorProjectileEntity entity = new SunderingAnchorProjectileEntity(level, pos.x, pos.y, pos.z);
            entity.setData(player, physicalDamage, magic, slot);
            entity.setItem(stack.copy());
            entity.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0f, 2.5f, 0.0f);
            level.addFreshEntity(entity);
            SoundHelper.playSound(player, ModSounds.SUNDERING_ANCHOR_LEAPS.get(), 0.5f,
                    RandomHelper.randomBetween(level.getRandom(), 1.5f, 2.0f));
            TemporarilyDisabledItem.disable(serverPlayer, slot, ModItems.SOUL_OF_THE_ANCHOR, entity.getUUID());
            applyCooldown(stack, player);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void hurtEvent(LivingHurtEvent event, LivingEntity attacker, LivingEntity target, ItemStack stack) {
        if (!(attacker.level() instanceof ServerLevel level)) {
            return;
        }
        DamageSource source = event.getSource();
        RandomSource random = level.random;

        if (source.is(LodestoneDamageTypeTags.IS_MAGIC)) {
            applyHatred(target);
        }
        if (source.is(LodestoneDamageTypeTags.CAN_TRIGGER_MAGIC)) {
            int slashCount = 3 + Mth.floor(random.nextFloat() * 3.0f);
            float splitDamage = event.getAmount() / slashCount;
            if (target.isAlive()) {
                for (int i = 0; i < slashCount; i++) {
                    DelayedDamageHandler.schedule(
                            level,
                            target,
                            attacker,
                            ModDamageTypes.SUNDERING_ANCHOR_PHYSICAL_COMBO,
                            0.0f,
                            splitDamage,
                            Math.max(1, i * 2),
                            ModSounds.SUNDERING_ANCHOR_TWISTS.get(),
                            null
                    );
                }
            }
            event.setAmount(splitDamage);
            float pitch = RandomHelper.randomBetween(random, 1.0f, 1.2f);
            SoundHelper.playSound(attacker, ModSounds.SUNDERING_ANCHOR_CUTS.get(), 2.0f, pitch);

            Vec3 look = attacker.getLookAngle();
            Vec3 slashPos = attacker.getEyePosition().add(look.scale(1.5D)).add(0.0D, -0.2D, 0.0D);
            CompoundTag extra = new CompoundTag();
            extra.putInt("slashCount", slashCount);
            extra.putDouble("dx", look.x);
            extra.putDouble("dy", look.y);
            extra.putDouble("dz", look.z);
            ModNetwork.sendToNear(level, slashPos.x, slashPos.y, slashPos.z, 48.0D,
                    new SpawnBackportParticlePacket(SpawnBackportParticlePacket.EffectId.SUNDERING_ANCHOR_SLASH,
                            slashPos.x, slashPos.y, slashPos.z, extra));
        }
    }

    public static void applyCooldown(ItemStack stack, Player player) {
        applyCooldown(stack, player, 1.0f);
    }

    public static void applyCooldown(ItemStack stack, Player player, float scalar) {
        if (!player.isCreative()) {
            int cooldown = (int) (200 * scalar);
            player.getCooldowns().addCooldown(stack.getItem(), cooldown);
        }
    }

    public static void applyHatred(LivingEntity target) {
        MobEffectInstance effect = target.getEffect(ModMobEffects.HATRED.get());
        if (effect == null) {
            target.addEffect(new MobEffectInstance(ModMobEffects.HATRED.get(), 120, 0, true, true, true));
        } else {
            EntityHelper.amplifyEffect(effect, target, 1, 49);
            EntityHelper.extendEffect(effect, target, 60, 3000);
        }
    }

    public Vec3 getProjectileSpawnPos(LivingEntity player, InteractionHand hand, float distance, float spread) {
        int angle = hand == InteractionHand.MAIN_HAND ? 225 : 90;
        double radians = Math.toRadians(angle - player.yHeadRot);
        return player.position()
                .add(player.getLookAngle().scale(distance))
                .add(spread * Math.sin(radians), player.getBbHeight() * 0.9f, spread * Math.cos(radians));
    }
}
