package com.deepseek.fish;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * 钢盔大肥鱼：自带击退 V 的武器（攻击力 13、有耐久）。
 * 命中生物时额外产生一次烈焰弹范围的小爆炸（不破坏方块、不生成火焰，推力相当于 12 个 TNT）。
 * 耐久耗尽时不消失，而是变成「晕倒的大肥鱼」。
 */
public class FishWeaponItem extends TooltipItem {
    private final double totalDamage;

    public FishWeaponItem(double totalDamage, Properties properties) {
        super(properties);
        this.totalDamage = totalDamage;
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot slot) {
        Multimap<Attribute, AttributeModifier> base = super.getDefaultAttributeModifiers(slot);
        if (slot != EquipmentSlot.MAINHAND) {
            return base;
        }
        ImmutableMultimap.Builder<Attribute, AttributeModifier> builder = ImmutableMultimap.builder();
        builder.putAll(base);
        UUID damageId = UUID.nameUUIDFromBytes("deepseekfish:steel_helmet_fish:damage".getBytes(StandardCharsets.UTF_8));
        UUID speedId = UUID.nameUUIDFromBytes("deepseekfish:steel_helmet_fish:speed".getBytes(StandardCharsets.UTF_8));
        builder.put(Attributes.ATTACK_DAMAGE, new AttributeModifier(damageId, "Weapon modifier",
            this.totalDamage - 1.0, AttributeModifier.Operation.ADDITION));
        builder.put(Attributes.ATTACK_SPEED, new AttributeModifier(speedId, "Weapon modifier",
            -2.4, AttributeModifier.Operation.ADDITION));
        return builder.build();
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (!(attacker.level() instanceof ServerLevel level)) {
            return true;
        }
        FishExplosion.explode(level, attacker, target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ(),
            FishExplosion.FIRE_CHARGE_RADIUS, 32.0F, false, false, true, false, attacker, null, false, 12.0F);
        if (attacker instanceof Player player && player.getAbilities().instabuild) {
            return true;
        }
        if (stack.isDamageableItem()) {
            int nextDamage = stack.getDamageValue() + 1;
            if (nextDamage >= stack.getMaxDamage()) {
                stack.shrink(1);
                ItemStack fainted = new ItemStack(ModItems.FAINTED_FISH.get());
                if (attacker instanceof Player player) {
                    if (!player.getInventory().add(fainted)) {
                        player.drop(fainted, false);
                    }
                } else {
                    attacker.spawnAtLocation(fainted);
                }
            } else {
                stack.setDamageValue(nextDamage);
            }
        }
        return true;
    }
}
