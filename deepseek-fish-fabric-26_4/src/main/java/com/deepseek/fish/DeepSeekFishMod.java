package com.deepseek.fish;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DeepSeekFishMod implements ModInitializer {
    public static final String MOD_ID = "deepseekfish";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ModItems.register();
        registerKillAdvancement();
        LOGGER.info("蓝色大肥鱼模组加载完成！");
    }

    /**
     * 用磐石·钢盔大肥鱼击杀生物时，手动发放成就。
     * 这里用 minecraft:impossible 作为触发条件，避免任何击杀都能解锁。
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
}
