package com.deepseek.fish;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * 钢盔大肥鱼：自带击退 V 的武器（攻击力 13、有耐久）。
 * 命中生物时额外产生一次烈焰弹范围的小爆炸（不破坏方块、不生成火焰，推力相当于 12 个 TNT）。
 * 耐久耗尽时不消失，而是变成「晕倒的大肥鱼」。
 */
public class FishWeaponItem extends TooltipItem {
    public FishWeaponItem(Properties properties) {
        super(properties);
    }

    @Override
    public void hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (attacker.level() instanceof ServerLevel level) {
            FishExplosion.explode(level, attacker, target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ(),
                FishExplosion.FIRE_CHARGE_RADIUS, 32.0F, false, false, true, false, attacker, null, false, 12.0F);
        }
    }

    @Override
    public void postHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (!stack.isDamageableItem()) {
            return;
        }
        if (attacker instanceof Player player && player.hasInfiniteMaterials()) {
            return;
        }
        int nextDamage = stack.getDamageValue() + 1;
        if (nextDamage < stack.getMaxDamage()) {
            // 还没坏：交给原版 WEAPON 组件扣 1 点耐久。
            return;
        }
        // 最后一击：先把原物品清空，避免原版组件继续扣耐久把物品直接弄没。
        stack.shrink(1);
        if (attacker.level() instanceof ServerLevel level) {
            ItemStack fainted = new ItemStack(ModItems.FAINTED_FISH.get());
            if (attacker instanceof ServerPlayer player) {
                if (!player.getInventory().add(fainted)) {
                    player.spawnAtLocation(level, fainted);
                }
            } else {
                attacker.spawnAtLocation(level, fainted);
            }
        }
    }
}
