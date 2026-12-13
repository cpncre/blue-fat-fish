package com.deepseek.fish;

import java.util.List;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;

public final class ModItems {
    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(DeepSeekFishMod.MOD_ID, path);
    }

    private static ResourceKey<Item> key(String path) {
        return ResourceKey.create(Registries.ITEM, id(path));
    }

    /** 所有鱼类共用：回满饥饿（20 点）与饱和度。 */
    public static final FoodProperties FISH_FOOD = new FoodProperties.Builder()
        .nutrition(20)
        .saturationModifier(20.0F)
        .alwaysEdible()
        .build();

    /** 蓝色大肥鱼：生命恢复 I，持续 2 分钟。 */
    public static final Consumable BLUE_FISH_CONSUMABLE = Consumable.builder()
        .onConsume(new ApplyStatusEffectsConsumeEffect(
            new MobEffectInstance(MobEffects.REGENERATION, 2400, 0), 1.0F))
        .build();

    /** 钢盔大肥鱼：力量 I + 抗性提升 I，持续 2 分钟。 */
    public static final Consumable HELMET_FISH_CONSUMABLE = Consumable.builder()
        .onConsume(new ApplyStatusEffectsConsumeEffect(List.of(
            new MobEffectInstance(MobEffects.STRENGTH, 2400, 0),
            new MobEffectInstance(MobEffects.RESISTANCE, 2400, 0)), 1.0F))
        .build();

    public static final Item BLUE_FAT_FISH = Registry.register(
        BuiltInRegistries.ITEM,
        id("blue_fat_fish"),
        new BlueFatFishItem(new Item.Properties()
            .setId(key("blue_fat_fish"))
            .food(FISH_FOOD, BLUE_FISH_CONSUMABLE)
            .stacksTo(64))
    );

    /** 钢盔：三铁锭倒 V 形合成，料理材料。 */
    public static final Item STEEL_HELMET = Registry.register(
        BuiltInRegistries.ITEM,
        id("steel_helmet"),
        new Item(new Item.Properties()
            .setId(key("steel_helmet"))
            .stacksTo(64))
    );

    /** 钢盔大肥鱼：钢盔扣在蓝鱼头上，食用得力量与抗性。 */
    public static final Item STEEL_HELMET_FISH = Registry.register(
        BuiltInRegistries.ITEM,
        id("steel_helmet_fish"),
        new TooltipItem(new Item.Properties()
            .setId(key("steel_helmet_fish"))
            .food(FISH_FOOD, HELMET_FISH_CONSUMABLE)
            .stacksTo(64))
    );

    /** 磐石·钢盔：重锤的材料胚子。 */
    public static final Item BEDROCK_STEEL_HELMET = Registry.register(
        BuiltInRegistries.ITEM,
        id("bedrock_steel_helmet"),
        new TooltipItem(new Item.Properties()
            .setId(key("bedrock_steel_helmet"))
            .stacksTo(64))
    );

    /** 磐石·钢盔大肥鱼：原版重锤的全部行为 + 自带击退 I（配方注入）。 */
    public static final Item BEDROCK_STEEL_HELMET_FISH = Registry.register(
        BuiltInRegistries.ITEM,
        id("bedrock_steel_helmet_fish"),
        new BedrockFishMaceItem(new Item.Properties()
            .setId(key("bedrock_steel_helmet_fish"))
            .stacksTo(1)
            .durability(500)
            .attributes(MaceItem.createAttributes())
            .rarity(Rarity.EPIC)
            .component(DataComponents.TOOL, MaceItem.createToolProperties()))
    );

    /** 蓝色小肥鱼：铁砧砸下去会变成 token。 */
    public static final Item BLUE_SMALL_FISH = Registry.register(
        BuiltInRegistries.ITEM,
        id("blue_small_fish"),
        new TooltipItem(new Item.Properties()
            .setId(key("blue_small_fish"))
            .stacksTo(64))
    );

    /** 一亿token：由铁砧砸蓝色小肥鱼获得。 */
    public static final Item TOKEN = Registry.register(
        BuiltInRegistries.ITEM,
        id("token"),
        new TooltipItem(new Item.Properties()
            .setId(key("token"))
            .stacksTo(64))
    );

    /** 大白饭：回满饥饿与饱和，另附饱和效果 2 分钟。 */
    public static final FoodProperties RICE_FOOD = new FoodProperties.Builder()
        .nutrition(20)
        .saturationModifier(20.0F)
        .alwaysEdible()
        .build();

    public static final Consumable RICE_CONSUMABLE = Consumable.builder()
        .onConsume(new ApplyStatusEffectsConsumeEffect(
            new MobEffectInstance(MobEffects.SATURATION, 2400, 0), 1.0F))
        .build();

    public static final Item RICE = Registry.register(
        BuiltInRegistries.ITEM,
        id("rice"),
        new TooltipItem(new Item.Properties()
            .setId(key("rice"))
            .food(RICE_FOOD, RICE_CONSUMABLE)
            .stacksTo(64))
    );

    public static final ResourceKey<CreativeModeTab> FISH_TAB_KEY =
        ResourceKey.create(Registries.CREATIVE_MODE_TAB, id("fish"));

    public static void register() {
        Registry.register(
            BuiltInRegistries.CREATIVE_MODE_TAB,
            FISH_TAB_KEY,
            CreativeModeTab.builder(CreativeModeTab.Row.BOTTOM, 5)
                .title(Component.translatable("itemGroup.deepseekfish.fish"))
                .icon(() -> new ItemStack(BLUE_FAT_FISH))
                .displayItems((params, output) -> {
                    output.accept(BLUE_FAT_FISH);
                    output.accept(STEEL_HELMET);
                    output.accept(STEEL_HELMET_FISH);
                    output.accept(BEDROCK_STEEL_HELMET);
                    output.accept(BEDROCK_STEEL_HELMET_FISH);
                    output.accept(BLUE_SMALL_FISH);
                    output.accept(TOKEN);
                    output.accept(RICE);
                })
                .build()
        );
    }

    private ModItems() {
    }
}
