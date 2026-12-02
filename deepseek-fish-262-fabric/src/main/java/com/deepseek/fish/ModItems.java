package com.deepseek.fish;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;

public final class ModItems {
    public static final Identifier BLUE_FAT_FISH_ID =
        Identifier.fromNamespaceAndPath(DeepSeekFishMod.MOD_ID, "blue_fat_fish");
    public static final ResourceKey<Item> BLUE_FAT_FISH_KEY =
        ResourceKey.create(Registries.ITEM, BLUE_FAT_FISH_ID);

    /** 回满饥饿值（20 点 = 10 个鸡腿），饱和度给足。 */
    public static final FoodProperties BLUE_FAT_FISH_FOOD = new FoodProperties.Builder()
        .nutrition(20)
        .saturationModifier(20.0F)
        .alwaysEdible()
        .build();

    /** 食用后获得生命恢复 II，持续 2 分钟（2400 tick）。 */
    public static final Consumable BLUE_FAT_FISH_CONSUMABLE = Consumable.builder()
        .onConsume(new ApplyStatusEffectsConsumeEffect(
            new MobEffectInstance(MobEffects.REGENERATION, 2400, 1), 1.0F))
        .build();

    public static final Item BLUE_FAT_FISH = Registry.register(
        BuiltInRegistries.ITEM,
        BLUE_FAT_FISH_ID,
        new BlueFatFishItem(new Item.Properties()
            .setId(BLUE_FAT_FISH_KEY)
            .food(BLUE_FAT_FISH_FOOD, BLUE_FAT_FISH_CONSUMABLE)
            .stacksTo(64))
    );

    public static void register() {
        ResourceKey<CreativeModeTab> foodTab = ResourceKey.create(
            Registries.CREATIVE_MODE_TAB,
            Identifier.withDefaultNamespace("food_and_drinks")
        );
        CreativeModeTabEvents.modifyOutputEvent(foodTab).register(output -> output.accept(BLUE_FAT_FISH));
    }

    private ModItems() {
    }
}
