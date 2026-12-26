package com.hp.malumbackport.content.item;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.LinkedHashMultimap;
import com.google.common.collect.Multimap;
import com.google.common.collect.Sets;
import com.hp.malumbackport.content.entity.SpellweaverToolEffectActivatorEntity;
import com.hp.malumbackport.registry.ModEnchantments;
import com.hp.malumbackport.registry.ModSounds;
import com.sammy.malum.common.item.ISpiritAffiliatedItem;
import com.sammy.malum.core.systems.spirit.MalumSpiritType;
import com.sammy.malum.registry.common.SpiritTypeRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.level.BlockEvent;
import team.lodestar.lodestone.helpers.RandomHelper;
import team.lodestar.lodestone.helpers.SoundHelper;
import team.lodestar.lodestone.systems.item.tools.magic.MagicPickaxeItem;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.IntStream;

/**
 * 织咒镐（Spellweaving Pickaxe）：
 * 提供 +1.5 方块触及距离，右键切换激活/熄灭态，未选中 40 tick 自动熄灭；
 * 激活态破坏适配方块时，基于 BFS 与方块等价组生成 4 + propagationLevel 个采集精魂体。
 */
public class SpellweavingPickaxeItem extends MagicPickaxeItem implements ISpiritAffiliatedItem, ISpellweavingTool {

    public static final UUID BASE_BLOCK_REACH_UUID = UUID.fromString("c4f82e10-7b65-4e33-9f1a-882000000001");

    private Multimap<Attribute, AttributeModifier> reachModifiers;

    public SpellweavingPickaxeItem(Tier tier, int attackDamage, float attackSpeed, float magicDamage, Properties properties) {
        super(tier, attackDamage, attackSpeed, magicDamage, properties);
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot slot) {
        if (slot == EquipmentSlot.MAINHAND) {
            if (reachModifiers == null) {
                ImmutableMultimap.Builder<Attribute, AttributeModifier> builder = ImmutableMultimap.builder();
                builder.putAll(super.getDefaultAttributeModifiers(slot));
                builder.put(ForgeMod.BLOCK_REACH.get(),
                        new AttributeModifier(BASE_BLOCK_REACH_UUID, "Spellweaving tool block reach",
                                1.5D, AttributeModifier.Operation.ADDITION));
                reachModifiers = builder.build();
            }
            return reachModifiers;
        }
        return super.getDefaultAttributeModifiers(slot);
    }

    @Override
    public MalumSpiritType getDefiningSpiritType() {
        return SpiritTypeRegistry.EARTHEN_SPIRIT;
    }

    @Override
    public SearchMode getSearchMode() {
        return SearchMode.NEAREST;
    }

    @Override
    public boolean isValidSpellweavingBlock(BlockState state, ItemStack stack) {
        return state.is(BlockTags.MINEABLE_WITH_PICKAXE) || stack.isCorrectToolForDrops(state);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand usedHand) {
        if (ISpellweavingTool.toggleState(player, usedHand)) {
            return InteractionResultHolder.sidedSuccess(player.getItemInHand(usedHand), level.isClientSide);
        }
        return super.use(level, player, usedHand);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (!level.isClientSide) {
            ISpellweavingTool.tickSpellweavingState(stack, entity, isSelected);
        }
        super.inventoryTick(stack, level, entity, slotId, isSelected);
    }

    /**
     * 在主事件总线注册所有织咒工具的方块破坏触发监听。
     */
    public static void registerEvents() {
        MinecraftForge.EVENT_BUS.addListener(SpellweavingPickaxeItem::onBlockBreak);
    }

    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (event.isCanceled() || !(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        Player player = event.getPlayer();
        if (player == null) {
            return;
        }
        ItemStack tool = player.getMainHandItem();
        if (!(tool.getItem() instanceof ISpellweavingTool spellweavingTool)) {
            return;
        }
        if (!ISpellweavingTool.isPrimed(tool)) {
            return;
        }
        BlockState state = event.getState();
        if (!spellweavingTool.isValidSpellweavingBlock(state, tool)) {
            return;
        }

        RandomSource random = player.getRandom();
        BlockPos originPos = event.getPos();
        Direction primaryDirection = Direction.orderedByNearest(player)[0];
        Direction[] directionOrder = getDirectionOrder(player);

        Multimap<Integer, BlockPos> nearbyBlocks = LinkedHashMultimap.create();
        BlockPos.MutableBlockPos mutable = originPos.mutable();
        int startingIndex = 16;
        int travelTokens = startingIndex;

        Set<BlockPos> exploredBlocks = Sets.newHashSet();
        exploredBlocks.add(originPos.immutable());
        Set<BlockPos> currentLayer = Sets.newHashSet();
        Set<BlockPos> nextLayer = Sets.newHashSet();
        currentLayer.add(originPos.immutable());

        double maxReachSq = Math.pow(player.getAttributeValue(ForgeMod.BLOCK_REACH.get()) + 16.0D, 2);

        while (travelTokens > 0) {
            for (BlockPos markedPos : currentLayer) {
                for (Direction direction : directionOrder) {
                    mutable.setWithOffset(markedPos, direction);
                    propagate(level, exploredBlocks, mutable, nextLayer, state, player.getEyePosition(), maxReachSq);
                }
                if (nextLayer.isEmpty()) {
                    for (int x = -1; x <= 1; x++) {
                        for (int y = -1; y <= 1; y++) {
                            for (int z = -1; z <= 1; z++) {
                                if (x == 0 && y == 0 && z == 0) {
                                    continue;
                                }
                                mutable.set(markedPos).move(x, y, z);
                                propagate(level, exploredBlocks, mutable, nextLayer, state, player.getEyePosition(), maxReachSq);
                            }
                        }
                    }
                }
            }
            if (nextLayer.isEmpty()) {
                break;
            }
            List<BlockPos> toAdd = new ArrayList<>(nextLayer);
            Vec3 eyePos = player.getEyePosition();
            toAdd.sort(Comparator.comparingDouble(bp -> Vec3.atCenterOf(bp).distanceTo(eyePos)));
            for (BlockPos markedPos : toAdd) {
                nearbyBlocks.put(travelTokens, markedPos);
            }
            currentLayer = new HashSet<>(nextLayer);
            travelTokens--;
            nextLayer.clear();
        }

        if (nearbyBlocks.isEmpty()) {
            return;
        }

        boolean isNearest = spellweavingTool.getSearchMode() == SearchMode.NEAREST;
        MalumSpiritType spirit = tool.getItem() instanceof ISpiritAffiliatedItem spiritItem
                ? spiritItem.getDefiningSpiritType()
                : SpiritTypeRegistry.ARCANE_SPIRIT;
        int spawnedLoci = getSpawnedLoci(tool);
        float lociSpeed = getLociSpeed(tool);

        int finalTravelTokens = travelTokens;
        List<BlockPos> backup = IntStream.range(0, startingIndex / 2)
                .map(i -> finalTravelTokens + i)
                .mapToObj(nearbyBlocks::get)
                .flatMap(Collection::stream)
                .toList();

        boolean disallowBeneath = originPos.getY() >= player.getY() && primaryDirection.getAxis().isHorizontal() && isNearest;
        boolean playSound = false;
        int distance = spawnedLoci + 1;

        for (int i = 0; i < distance * 2; i++) {
            int offset = i % distance;
            int index = isNearest ? startingIndex - offset : travelTokens + 1 + offset;
            Collection<BlockPos> blocks = nearbyBlocks.get(index);
            if (!blocks.isEmpty()) {
                List<BlockPos> toRemove = new ArrayList<>();
                for (BlockPos markedPos : blocks) {
                    if (disallowBeneath && markedPos.getY() < player.getY()) {
                        continue;
                    }
                    if (spawnedLoci <= 0) {
                        break;
                    }
                    spawnBreaker(level, markedPos, random, tool, player, lociSpeed, originPos, spirit, backup);
                    toRemove.add(markedPos);
                    playSound = true;
                    spawnedLoci--;
                }
                blocks.removeAll(toRemove);
            }
            if (i == distance) {
                if (disallowBeneath) {
                    disallowBeneath = false;
                } else {
                    break;
                }
            }
        }

        if (playSound) {
            SoundHelper.playSound(player, ModSounds.SPELLWOVEN_SPRITE_SPAWNS.get(), 1.0f, 1.0f);
        }
    }

    private static void propagate(ServerLevel level, Set<BlockPos> exploredBlocks, BlockPos.MutableBlockPos mutable,
                                  Set<BlockPos> nextLayer, BlockState originState, Vec3 eyePos, double maxReachSq) {
        if (exploredBlocks.contains(mutable) || nextLayer.contains(mutable)) {
            return;
        }
        if (Vec3.atCenterOf(mutable).distanceToSqr(eyePos) > maxReachSq) {
            return;
        }
        BlockState markedState = level.getBlockState(mutable);
        if (SpellweavingEqualityReloadListener.areEqual(originState, markedState)) {
            BlockPos immutable = mutable.immutable();
            exploredBlocks.add(immutable);
            nextLayer.add(immutable);
        }
    }

    private static void spawnBreaker(ServerLevel level, BlockPos markedPos, RandomSource random, ItemStack tool,
                                     Player player, float lociSpeed, BlockPos originPos, MalumSpiritType spirit,
                                     List<BlockPos> backup) {
        float velocity = 0.35f;
        Vec3 velocityVector = new Vec3(
                RandomHelper.randomBetween(random, -velocity, velocity),
                RandomHelper.randomBetween(random, -velocity, velocity),
                RandomHelper.randomBetween(random, -velocity, velocity)
        );
        SpellweaverToolEffectActivatorEntity breaker = new SpellweaverToolEffectActivatorEntity(
                level, tool, player.getUUID(), lociSpeed, markedPos, Vec3.atCenterOf(originPos), velocityVector);
        breaker.setSpirit(spirit);
        breaker.addBackupPositions(backup);
        level.addFreshEntity(breaker);
    }

    public static int getSpawnedLoci(ItemStack stack) {
        int propagationLevel = EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.WEAVERS_PROPAGATION.get(), stack);
        return 4 + propagationLevel;
    }

    public static float getLociSpeed(ItemStack stack) {
        int hasteLevel = EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.WEAVERS_HASTE.get(), stack);
        return 0.5f + hasteLevel * 0.5f;
    }

    public static Direction[] getDirectionOrder(Player player) {
        Direction[] lookDirection = Direction.orderedByNearest(player);
        // 优先向与玩家主视线垂直的四个方向展开，使平面开采与树干搜索更自然
        return new Direction[]{
                lookDirection[1],
                lookDirection[2],
                lookDirection[3],
                lookDirection[4],
                lookDirection[0],
                lookDirection[5]
        };
    }
}
