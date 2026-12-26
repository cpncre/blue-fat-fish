package com.deepseek.fish;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * 晕倒的大肥鱼：可以吃（回满饥饿 + 抗性提升 II）；
 * 也可以像玻璃瓶装水一样，对着水源右键把它浇醒，复原成满耐久的钢盔大肥鱼（不消耗水源）。
 */
public class FaintedFishItem extends Item {
    public FaintedFishItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
        if (hit.getType() == HitResult.Type.BLOCK) {
            BlockPos pos = hit.getBlockPos();
            if (level.mayInteract(player, pos) && player.mayUseItemAt(pos, hit.getDirection(), stack)) {
                FluidState state = level.getFluidState(pos);
                if (state.isSourceOfType(Fluids.WATER)) {
                    if (level instanceof ServerLevel serverLevel) {
                        serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(),
                            SoundEvents.BOTTLE_FILL, SoundSource.PLAYERS, 1.0F, 1.0F);
                    }
                    level.gameEvent(player, GameEvent.FLUID_PICKUP, pos);
                    return InteractionResult.SUCCESS.heldItemTransformedTo(new ItemStack(ModItems.STEEL_HELMET_FISH.get()));
                }
            }
        }
        // 没对着水源就按普通食物处理（吃东西）。
        return super.use(level, player, hand);
    }
}
