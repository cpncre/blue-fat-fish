package com.deepseek.fish;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
        DeferredRegister.create(ForgeRegistries.ITEMS, DeepSeekFishMod.MOD_ID);
    public static final DeferredRegister<CreativeModeTab> TABS =
        DeferredRegister.create(Registries.CREATIVE_MODE_TAB, DeepSeekFishMod.MOD_ID);

    /** 回满饥饿值（20 点）与饱和度。 */
    public static final FoodProperties BLUE_FAT_FISH_FOOD = new FoodProperties.Builder()
        .nutrition(20)
        .saturationMod(20.0F)
        .alwaysEat()
        .build();

    public static final FoodProperties HELMET_FISH_FOOD = new FoodProperties.Builder()
        .nutrition(20)
        .saturationMod(20.0F)
        .alwaysEat()
        .effect(() -> new MobEffectInstance(MobEffects.DAMAGE_BOOST, 2400, 0), 1.0F)
        .effect(() -> new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 2400, 0), 1.0F)
        .build();

    public static final FoodProperties RICE_FOOD = new FoodProperties.Builder()
        .nutrition(20)
        .saturationMod(20.0F)
        .alwaysEat()
        .effect(() -> new MobEffectInstance(MobEffects.SATURATION, 2400, 0), 1.0F)
        .build();

    public static final RegistryObject<Item> BLUE_FAT_FISH = ITEMS.register("blue_fat_fish",
        () -> new BlueFatFishItem(new Item.Properties()
            .food(BLUE_FAT_FISH_FOOD)
            .stacksTo(64)));

    public static final RegistryObject<Item> STEEL_HELMET = ITEMS.register("steel_helmet",
        () -> new Item(new Item.Properties()
            .stacksTo(64)));

    /** 钢盔大肥鱼：力量 I + 抗性提升 I。 */
    public static final RegistryObject<Item> STEEL_HELMET_FISH = ITEMS.register("steel_helmet_fish",
        () -> new TooltipItem(new Item.Properties()
            .food(HELMET_FISH_FOOD)
            .stacksTo(64)));

    public static final RegistryObject<Item> BLUE_SMALL_FISH = ITEMS.register("blue_small_fish",
        () -> new TooltipItem(new Item.Properties()
            .stacksTo(64)));

    public static final RegistryObject<Item> TOKEN = ITEMS.register("token",
        () -> new TooltipItem(new Item.Properties()
            .stacksTo(64)));

    /** 大白饭：回满饥饿与饱和，另附饱和效果 2 分钟。 */
    public static final RegistryObject<Item> RICE = ITEMS.register("rice",
        () -> new TooltipItem(new Item.Properties()
            .food(RICE_FOOD)
            .stacksTo(64)));

    public static final RegistryObject<CreativeModeTab> FISH_TAB = TABS.register("fish",
        () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.deepseekfish.fish"))
            .icon(() -> new ItemStack(BLUE_FAT_FISH.get()))
            .displayItems((params, output) -> {
                output.accept(BLUE_FAT_FISH.get());
                output.accept(STEEL_HELMET.get());
                output.accept(STEEL_HELMET_FISH.get());
                output.accept(BLUE_SMALL_FISH.get());
                output.accept(TOKEN.get());
                output.accept(RICE.get());
            })
            .build());

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
        TABS.register(modEventBus);
    }

    private ModItems() {
    }
}
