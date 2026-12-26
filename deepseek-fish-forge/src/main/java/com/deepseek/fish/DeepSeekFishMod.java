package com.deepseek.fish;

import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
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
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(DeepSeekFishMod.MOD_ID)
public class DeepSeekFishMod {
    public static final String MOD_ID = "deepseekfish";
    public static final Logger LOGGER = LogUtils.getLogger();

    public DeepSeekFishMod(FMLJavaModLoadingContext context) {
        IEventBus modEventBus = context.getModEventBus();
        ModItems.register(modEventBus);
        MinecraftForge.EVENT_BUS.addListener(this::onLevelTick);
        MinecraftForge.EVENT_BUS.addListener(this::onLivingAttack);
        LOGGER.info("蓝色大肥鱼模组加载完成！");
    }

    /**
     * 戴着钢盔受到摔落伤害时：免去摔落伤害，并在落点产生爆炸。
     * 爆炸最大伤害 = 摔落伤害；范围与 TNT 相同，摔落伤害每多 32 点范围再加一个 TNT。
     */
    private void onLivingAttack(LivingAttackEvent event) {
        LivingEntity entity = event.getEntity();
        DamageSource source = event.getSource();
        float amount = event.getAmount();
        if (amount <= 0.0F || !source.is(DamageTypeTags.IS_FALL)) {
            return;
        }
        if (!entity.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.STEEL_HELMET.get())) {
            return;
        }
        if (entity.level() instanceof ServerLevel level) {
            float radius = FishExplosion.TNT_RADIUS * (1.0F + (int) (amount / 32.0F));
            FishExplosion.explode(level, entity, entity.getX(), entity.getY(), entity.getZ(),
                radius, amount, false, false, true, false, entity, null, false, 1.0F);
        }
        event.setCanceled(true);
    }

    /** 铁砧落下压住地上的蓝色小肥鱼时，替换成一亿token（数量 1:1）。 */
    private void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        if (!(event.level instanceof ServerLevel level)) {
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
