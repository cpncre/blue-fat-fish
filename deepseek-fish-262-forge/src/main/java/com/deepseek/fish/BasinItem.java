package com.deepseek.fish;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.cow.AbstractCow;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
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
        /** 空钢盆：可以装水、岩浆、牛奶，攻击爆炸最大伤害 32，范围同 TNT，破坏方块。 */
        STEEL,
        /** 水盆：同水桶，攻击爆炸最大伤害 16，范围同 TNT，不破坏方块。 */
        WATER,
        /** 岩浆盆：同岩浆桶，攻击爆炸最大伤害 48，范围同 TNT，破坏方块并生成火焰。 */
        LAVA,
        /** 奶盆：可饮用清除自身效果并留下空盆；攻击去除目标增益，不爆炸。 */
        MILK,
        /** 大钢盆：不能装东西，攻击爆炸伤害 108，范围比 TNT 大一圈，不破坏方块。 */
        BIG
    }

    private final Kind kind;

    public BasinItem(Kind kind, Properties properties) {
        super(properties);
        this.kind = kind;
    }

    private boolean hasTooltip() {
        return this.kind == Kind.STEEL || this.kind == Kind.BIG;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltip, TooltipFlag flag) {
        if (this.hasTooltip()) {
            tooltip.accept(Component.translatable(this.getDescriptionId() + ".tooltip"));
        }
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        return switch (this.kind) {
            case MILK -> {
                if (!level.isClientSide()) {
                    player.removeAllEffects();
                    level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.GENERIC_DRINK, SoundSource.PLAYERS, 1.0F, 1.0F);
                }
                yield InteractionResult.SUCCESS.heldItemTransformedTo(new ItemStack(ModItems.STEEL_BASIN.get()));
            }
            case WATER -> pourFluid(level, player, hand, stack, Items.WATER_BUCKET);
            case LAVA -> pourFluid(level, player, hand, stack, Items.LAVA_BUCKET);
            case STEEL -> scoopFluid(level, player, hand, stack);
            case BIG -> InteractionResult.PASS;
        };
    }

    /** 水盆 / 岩浆盆：借用原版水桶、岩浆桶的倾倒逻辑，倒完变回空钢盆。 */
    private InteractionResult pourFluid(Level level, Player player, InteractionHand hand, ItemStack stack, Item bucket) {
        InteractionResult result = bucket.use(level, player, hand);
        if (result instanceof InteractionResult.Success) {
            ItemStack transformed = player.hasInfiniteMaterials() ? stack : new ItemStack(ModItems.STEEL_BASIN.get());
            return InteractionResult.SUCCESS.heldItemTransformedTo(transformed);
        }
        return result;
    }

    /** 空钢盆：右键水源 / 岩浆源，真正把源头收走，变成对应的盆。 */
    private InteractionResult scoopFluid(Level level, Player player, InteractionHand hand, ItemStack stack) {
        BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
        if (hit.getType() != HitResult.Type.BLOCK) {
            return InteractionResult.PASS;
        }
        BlockPos pos = hit.getBlockPos();
        if (!level.mayInteract(player, pos) || !player.mayUseItemAt(pos, hit.getDirection(), stack)) {
            return InteractionResult.FAIL;
        }
        BlockState blockState = level.getBlockState(pos);
        if (!(blockState.getBlock() instanceof BucketPickup pickup)) {
            return InteractionResult.PASS;
        }
        FluidState state = level.getFluidState(pos);
        if (!state.isSource()) {
            return InteractionResult.PASS;
        }
        Item filledItem;
        if (state.isSourceOfType(Fluids.WATER)) {
            filledItem = ModItems.WATER_BASIN.get();
        } else if (state.isSourceOfType(Fluids.LAVA)) {
            filledItem = ModItems.LAVA_BASIN.get();
        } else {
            return InteractionResult.PASS;
        }
        ItemStack picked = pickup.pickupBlock(player, level, pos, blockState);
        if (picked.isEmpty()) {
            return InteractionResult.PASS;
        }
        level.gameEvent(player, GameEvent.FLUID_PICKUP, pos);
        pickup.getPickupSound().ifPresent(sound ->
            level.playSound(player, pos, sound, SoundSource.PLAYERS, 1.0F, 1.0F));
        ItemStack filled = ItemUtils.createFilledResult(stack, player, new ItemStack(filledItem));
        return InteractionResult.SUCCESS.heldItemTransformedTo(filled);
    }

    /** 空钢盆对着成年牛右键：挤奶，变成奶盆。 */
    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity entity, InteractionHand hand) {
        if (this.kind != Kind.STEEL || !(entity instanceof AbstractCow) || entity.isBaby()) {
            return InteractionResult.PASS;
        }
        if (entity.level() instanceof ServerLevel serverLevel) {
            serverLevel.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                SoundEvents.COW_MILK, SoundSource.NEUTRAL, 1.0F, 1.0F);
        }
        ItemStack filled = ItemUtils.createFilledResult(stack, player, new ItemStack(ModItems.MILK_BASIN.get()));
        return InteractionResult.SUCCESS.heldItemTransformedTo(filled);
    }

    @Override
    public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (this.kind == Kind.MILK) {
            removeBeneficialEffects(target);
            return;
        }
        if (!(attacker.level() instanceof ServerLevel level)) {
            return;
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
                return;
            }
        }
        FishExplosion.explode(level, attacker, target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ(),
            radius, maxDamage, breakBlocks, fire, false, lavaDamage, null, target, true, 1.0F);
    }

    private static void removeBeneficialEffects(LivingEntity target) {
        List<Holder<MobEffect>> toRemove = new ArrayList<>();
        for (MobEffectInstance instance : target.getActiveEffects()) {
            if (instance.getEffect().value().getCategory() == MobEffectCategory.BENEFICIAL) {
                toRemove.add(instance.getEffect());
            }
        }
        for (Holder<MobEffect> effect : toRemove) {
            target.removeEffect(effect);
        }
    }
}
