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

    public static final Identifier STEEL_HELMET_ID =
        Identifier.fromNamespaceAndPath(DeepSeekFishMod.MOD_ID, "steel_helmet");
    public static final ResourceKey<Item> STEEL_HELMET_KEY =
        ResourceKey.create(Registries.ITEM, STEEL_HELMET_ID);

    public static final Identifier STEEL_HELMET_FISH_ID =
        Identifier.fromNamespaceAndPath(DeepSeekFishMod.MOD_ID, "steel_helmet_fish");
    public static final ResourceKey<Item> STEEL_HELMET_FISH_KEY =
        ResourceKey.create(Registries.ITEM, STEEL_HELMET_FISH_ID);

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

    /** 钢盔：合成材料，由三块铁锭扣成倒 V 形。 */
    public static final Item STEEL_HELMET = Registry.register(
        BuiltInRegistries.ITEM,
        STEEL_HELMET_ID,
        new Item(new Item.Properties()
            .setId(STEEL_HELMET_KEY)
            .stacksTo(64))
    );

    /** 钢盔大肥鱼：把钢盔扣在蓝色大肥鱼头上，食物属性与蓝鱼一致。 */
    public static final Item STEEL_HELMET_FISH = Registry.register(
        BuiltInRegistries.ITEM,
        STEEL_HELMET_FISH_ID,
        new Item(new Item.Properties()
            .setId(STEEL_HELMET_FISH_KEY)
            .food(BLUE_FAT_FISH_FOOD, BLUE_FAT_FISH_CONSUMABLE)
            .stacksTo(64))
    );

    public static void register() {
        ResourceKey<CreativeModeTab> foodTab = ResourceKey.create(
            Registries.CREATIVE_MODE_TAB,
            Identifier.withDefaultNamespace("food_and_drinks")
        );
        CreativeModeTabEvents.modifyOutputEvent(foodTab).register(output -> {
            output.accept(BLUE_FAT_FISH);
            output.accept(STEEL_HELMET_FISH);
        });

        ResourceKey<CreativeModeTab> ingredientsTab = ResourceKey.create(
            Registries.CREATIVE_MODE_TAB,
            Identifier.withDefaultNamespace("ingredients")
        );
        CreativeModeTabEvents.modifyOutputEvent(ingredientsTab).register(
            output -> output.accept(STEEL_HELMET));
    }

    private ModItems() {
    }
}
