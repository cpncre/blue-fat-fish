package com.deepseek.fish;

import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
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
        TickEvent.LevelTickEvent.Post.BUS.addListener(this::onLevelTick);
        LivingFallEvent.BUS.addListener(this::onLivingFall);
        LOGGER.info("蓝色大肥鱼模组加载完成！");
    }

    /**
     * 戴着钢盔受到摔落伤害时：免去摔落伤害，并在落点产生爆炸。
     * 爆炸最大伤害 = 摔落伤害；范围与 TNT 相同，摔落伤害每多 32 点范围再加一个 TNT。
     * 返回 true 表示取消这次摔落伤害。
     */
    private boolean onLivingFall(LivingFallEvent event) {
        LivingEntity entity = event.getEntity();
        if (!entity.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.STEEL_HELMET.get())) {
            return false;
        }
        float amount = (float) Math.floor(event.getDistance() * event.getDamageMultiplier() - 3.0F);
        if (amount <= 0.0F) {
            return false;
        }
        if (entity.level() instanceof ServerLevel level) {
            float radius = FishExplosion.TNT_RADIUS * (1.0F + (int) (amount / 32.0F));
            FishExplosion.explode(level, entity, entity.getX(), entity.getY(), entity.getZ(),
                radius, amount, false, false, true, false, entity, null, false, 1.0F);
        }
        return true;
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

    /** 铁砧落下压住地上的蓝色小肥鱼时，替换成一亿token（数量 1:1）。 */
    private void onLevelTick(TickEvent.LevelTickEvent.Post event) {
        if (!(event.level() instanceof ServerLevel level)) {
            return;
        }
        List<FallingBlockEntity> anvils = new ArrayList<>();
        for (Entity entity : level.getAllEntities()) {
            if (entity instanceof FallingBlockEntity falling && !falling.isRemoved()) {
                anvils.add(falling);
            }
        }
        for (FallingBlockEntity anvil : anvils) {
            smashNearbyFish(level, anvil);
        }
    }

    private void smashNearbyFish(ServerLevel level, FallingBlockEntity anvil) {
        var state = anvil.getBlockState();
        if (!state.is(Blocks.ANVIL) && !state.is(Blocks.CHIPPED_ANVIL) && !state.is(Blocks.DAMAGED_ANVIL)) {
            return;
        }
        AABB box = anvil.getBoundingBox().inflate(0.25);
        List<ItemEntity> targets = new ArrayList<>();
        for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, box)) {
            if (!item.isRemoved() && item.getItem().is(ModItems.BLUE_SMALL_FISH.get())) {
                targets.add(item);
            }
        }
        for (ItemEntity item : targets) {
            int count = item.getItem().getCount();
            double x = item.getX();
            double y = item.getY();
            double z = item.getZ();
            item.discard();
            ItemEntity token = new ItemEntity(level, x, y + 0.15, z, new ItemStack(ModItems.TOKEN.get(), count));
            token.setDefaultPickUpDelay();
            level.addFreshEntity(token);
        }
    }
}
