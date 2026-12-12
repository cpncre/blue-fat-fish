package com.deepseek.fish;

import com.mojang.logging.LogUtils;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(DeepSeekFishMod.MOD_ID)
public class DeepSeekFishMod {
    public static final String MOD_ID = "deepseekfish";
    public static final Logger LOGGER = LogUtils.getLogger();

    public DeepSeekFishMod(FMLJavaModLoadingContext context) {
        var modBusGroup = context.getModBusGroup();
        ModItems.ITEMS.register(modBusGroup);
        ModItems.TABS.register(modBusGroup);
        LivingDeathEvent.BUS.addListener(this::onLivingDeath);
        LOGGER.info("蓝色大肥鱼模组加载完成！");
    }

    /**
     * 用磐石·钢盔大肥鱼击杀生物时手动发放成就。
     * 成就的 trigger 是 minecraft:impossible，只靠这里触发。
     */
    private void onLivingDeath(LivingDeathEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (!player.getMainHandItem().is(ModItems.BEDROCK_STEEL_HELMET_FISH.get())) {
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
