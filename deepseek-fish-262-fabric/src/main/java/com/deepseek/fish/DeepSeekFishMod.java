package com.deepseek.fish;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DeepSeekFishMod implements ModInitializer {
    public static final String MOD_ID = "deepseekfish";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ModItems.register();
        registerKillAdvancement();
        registerAnvilSmash();
        registerSteelHelmetFall();
        LOGGER.info("蓝色大肥鱼模组加载完成！");
    }

    /**
     * 戴着钢盔受到摔落伤害时：免去摔落伤害，并在落点产生爆炸。
     * 爆炸最大伤害 = 摔落伤害；范围与 TNT 相同，摔落伤害每多 32 点范围再加一个 TNT。
     */
    private void registerSteelHelmetFall() {
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
            if (amount <= 0.0F || !source.is(DamageTypeTags.IS_FALL)) {
                return true;
            }
            ItemStack helmet = entity.getItemBySlot(EquipmentSlot.HEAD);
            if (!helmet.is(ModItems.STEEL_HELMET)) {
                return true;
            }
            if (entity.level() instanceof ServerLevel level) {
                float radius = FishExplosion.TNT_RADIUS * (1.0F + (int) (amount / 32.0F));
                FishExplosion.explode(level, entity, entity.getX(), entity.getY(), entity.getZ(),
                    radius, amount, false, false, true, false, entity, null, false, 1.0F);
            }
            return false;
        });
    }

    /**
     * 用磐石·钢盔大肥鱼击杀生物时，手动发放成就。
     * 成就的 trigger 是 minecraft:impossible，只靠这里触发。
     */
    private void registerKillAdvancement() {
        ServerLivingEntityEvents.AFTER_DEATH.register(this::onLivingDeath);
    }

    private void onLivingDeath(LivingEntity entity, DamageSource source) {
        if (!(source.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (!player.getMainHandItem().is(ModItems.BEDROCK_STEEL_HELMET_FISH)) {
            return;
        }
        var server = player.level().getServer();
        if (server == null) {
            return;
        }
        var holder = server.getAdvancements()
            .get(Identifier.fromNamespaceAndPath(MOD_ID, "very_powerful_fish"));
        if (holder != null) {
            player.getAdvancements().award(holder, "killed");
        }
    }

    /**
     * 铁砧落下压住地上的蓝色小肥鱼时，替换成一亿token（数量 1:1）。
     * 每 tick 扫一次下落中的铁砧，先只读收集，再统一处理，避免遍历时改动实体列表。
     */
    private void registerAnvilSmash() {
        ServerTickEvents.END_LEVEL_TICK.register(level -> {
            List<FallingBlockEntity> anvils = new ArrayList<>();
            for (Entity entity : level.getAllEntities()) {
                if (entity instanceof FallingBlockEntity falling && !falling.isRemoved()) {
                    anvils.add(falling);
                }
            }
            for (FallingBlockEntity anvil : anvils) {
                smashNearbyFish(level, anvil);
            }
        });
    }

    private void smashNearbyFish(ServerLevel level, FallingBlockEntity anvil) {
        var state = anvil.getBlockState();
        if (!state.is(Blocks.ANVIL) && !state.is(Blocks.CHIPPED_ANVIL) && !state.is(Blocks.DAMAGED_ANVIL)) {
            return;
        }
        AABB box = anvil.getBoundingBox().inflate(0.25);
        List<ItemEntity> targets = new ArrayList<>();
        for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, box)) {
            if (!item.isRemoved() && item.getItem().is(ModItems.BLUE_SMALL_FISH)) {
                targets.add(item);
            }
        }
        for (ItemEntity item : targets) {
            int count = item.getItem().getCount();
            double x = item.getX();
            double y = item.getY();
            double z = item.getZ();
            item.discard();
            ItemEntity token = new ItemEntity(level, x, y + 0.15, z, new ItemStack(ModItems.TOKEN, count));
            token.setDefaultPickUpDelay();
            level.addFreshEntity(token);
            LOGGER.debug("铁砧砸中蓝色小肥鱼 x{} -> token x{}", count, count);
        }
    }
}
