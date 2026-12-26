package com.deepseek.fish;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * 钢盆系列（钢盆 / 水盆 / 岩浆盆 / 奶盆 / 大钢盆）。
 * 既继承了「桶」的装取液体功能（大钢盆除外），也是一把命中即爆的武器。
 */
public class BasinItem extends Item {
    public enum Kind {
        STEEL, WATER, LAVA, MILK, BIG
    }

    private final Kind kind;
    private final double totalDamage;

    public BasinItem(Kind kind, double totalDamage, Properties properties) {
        super(properties);
        this.kind = kind;
        this.totalDamage = totalDamage;
    }

    private boolean hasTooltip() {
        return this.kind == Kind.STEEL || this.kind == Kind.BIG;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        if (this.hasTooltip()) {
            tooltip.add(Component.translatable(this.getDescriptionId() + ".tooltip"));
        }
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot slot) {
        Multimap<Attribute, AttributeModifier> base = super.getDefaultAttributeModifiers(slot);
        if (slot != EquipmentSlot.MAINHAND) {
            return base;
        }
        ImmutableMultimap.Builder<Attribute, AttributeModifier> builder = ImmutableMultimap.builder();
        builder.putAll(base);
        UUID damageId = UUID.nameUUIDFromBytes(("deepseekfish:" + this.kind + ":damage").getBytes(StandardCharsets.UTF_8));
        UUID speedId = UUID.nameUUIDFromBytes(("deepseekfish:" + this.kind + ":speed").getBytes(StandardCharsets.UTF_8));
        builder.put(Attributes.ATTACK_DAMAGE, new AttributeModifier(damageId, "Weapon modifier",
            this.totalDamage - 1.0, AttributeModifier.Operation.ADDITION));
        builder.put(Attributes.ATTACK_SPEED, new AttributeModifier(speedId, "Weapon modifier",
            -2.4, AttributeModifier.Operation.ADDITION));
        return builder.build();
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        switch (this.kind) {
            case MILK: {
                if (!level.isClientSide) {
                    player.removeAllEffects();
                    level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.GENERIC_DRINK, SoundSource.PLAYERS, 1.0F, 1.0F);
                }
                return InteractionResultHolder.success(new ItemStack(ModItems.STEEL_BASIN.get()));
            }
            case WATER:
                return this.pourFluid(level, player, hand, stack, Items.WATER_BUCKET);
            case LAVA:
                return this.pourFluid(level, player, hand, stack, Items.LAVA_BUCKET);
            case STEEL:
                return this.scoopFluid(level, player, hand, stack);
            case BIG:
            default:
                return InteractionResultHolder.pass(stack);
        }
    }

    /** 水盆 / 岩浆盆：借用原版水桶、岩浆桶的倾倒逻辑，倒完变回空钢盆。 */
    private InteractionResultHolder<ItemStack> pourFluid(Level level, Player player, InteractionHand hand,
                                                         ItemStack stack, Item bucket) {
        InteractionResultHolder<ItemStack> result = bucket.use(level, player, hand);
        if (result.getResult().consumesAction()) {
            ItemStack transformed = player.getAbilities().instabuild ? stack : new ItemStack(ModItems.STEEL_BASIN.get());
            return new InteractionResultHolder<>(result.getResult(), transformed);
        }
        return result;
    }

    /** 空钢盆：右键水源 / 岩浆源，真正把源头收走，变成对应的盆。 */
    private InteractionResultHolder<ItemStack> scoopFluid(Level level, Player player, InteractionHand hand,
                                                          ItemStack stack) {
        BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
        if (hit.getType() != HitResult.Type.BLOCK) {
            return InteractionResultHolder.pass(stack);
        }
        BlockPos pos = hit.getBlockPos();
        if (!level.mayInteract(player, pos) || !player.mayUseItemAt(pos, hit.getDirection(), stack)) {
            return InteractionResultHolder.fail(stack);
        }
        BlockState blockState = level.getBlockState(pos);
        if (!(blockState.getBlock() instanceof BucketPickup pickup)) {
            return InteractionResultHolder.pass(stack);
        }
        FluidState state = level.getFluidState(pos);
        if (!state.isSource()) {
            return InteractionResultHolder.pass(stack);
        }
        Item filledItem;
        if (state.is(Fluids.WATER)) {
            filledItem = ModItems.WATER_BASIN.get();
        } else if (state.is(Fluids.LAVA)) {
            filledItem = ModItems.LAVA_BASIN.get();
        } else {
            return InteractionResultHolder.pass(stack);
        }
        ItemStack picked = pickup.pickupBlock(level, pos, blockState);
        if (picked.isEmpty()) {
            return InteractionResultHolder.pass(stack);
        }
        pickup.getPickupSound().ifPresent(sound ->
            level.playSound(player, pos, sound, SoundSource.PLAYERS, 1.0F, 1.0F));
        ItemStack filled = ItemUtils.createFilledResult(stack, player, new ItemStack(filledItem));
        return InteractionResultHolder.success(filled);
    }

    /** 空钢盆对着成年牛右键：挤奶，变成奶盆。 */
    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity entity, InteractionHand hand) {
        if (this.kind != Kind.STEEL || !(entity instanceof Cow) || entity.isBaby()) {
            return InteractionResult.PASS;
        }
        if (entity.level() instanceof ServerLevel serverLevel) {
            serverLevel.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                SoundEvents.COW_MILK, SoundSource.NEUTRAL, 1.0F, 1.0F);
        }
        ItemStack filled = ItemUtils.createFilledResult(stack, player, new ItemStack(ModItems.MILK_BASIN.get()));
        player.setItemInHand(hand, filled);
        return InteractionResult.sidedSuccess(player.level().isClientSide);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (this.kind == Kind.MILK) {
            removeBeneficialEffects(target);
            return true;
        }
        if (!(attacker.level() instanceof ServerLevel level)) {
            return true;
        }
        float radius;
        float maxDamage;
        boolean breakBlocks = false;
        boolean fire = false;
        boolean lavaDamage = false;
        switch (this.kind) {
            case STEEL -> {
                radius = FishExplosion.TNT_RADIUS;
                maxDamage = 32.0F;
                breakBlocks = true;
            }
            case WATER -> {
                radius = FishExplosion.TNT_RADIUS;
                maxDamage = 16.0F;
            }
            case LAVA -> {
                radius = FishExplosion.TNT_RADIUS;
                maxDamage = 48.0F;
                breakBlocks = true;
                fire = true;
                lavaDamage = true;
            }
            case BIG -> {
                radius = FishExplosion.TNT_RADIUS + 1.0F;
                maxDamage = 108.0F;
            }
            default -> {
                return true;
            }
        }
        FishExplosion.explode(level, attacker, target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ(),
            radius, maxDamage, breakBlocks, fire, false, lavaDamage, null, target, true, 1.0F);
        return true;
    }

    private static void removeBeneficialEffects(LivingEntity target) {
        List<MobEffect> toRemove = new ArrayList<>();
        for (MobEffectInstance instance : target.getActiveEffects()) {
            if (instance.getEffect().getCategory() == MobEffectCategory.BENEFICIAL) {
                toRemove.add(instance.getEffect());
            }
        }
        for (MobEffect effect : toRemove) {
            target.removeEffect(effect);
        }
    }
}
