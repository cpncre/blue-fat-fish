package com.deepseek.fish;

import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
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
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
        DeferredRegister.create(ForgeRegistries.ITEMS, DeepSeekFishMod.MOD_ID);
    public static final DeferredRegister<CreativeModeTab> TABS =
        DeferredRegister.create(Registries.CREATIVE_MODE_TAB, DeepSeekFishMod.MOD_ID);

    /** 所有鱼类共用：回满饥饿（20 点）与饱和度。 */
    public static final FoodProperties FISH_FOOD = new FoodProperties.Builder()
        .nutrition(20)
        .saturationModifier(20.0F)
        .alwaysEdible()
        .build();

    /** 蓝色大肥鱼：生命恢复 I。 */
    public static final Consumable BLUE_FISH_CONSUMABLE = Consumable.builder()
        .onConsume(new ApplyStatusEffectsConsumeEffect(
            new MobEffectInstance(MobEffects.REGENERATION, 2400, 0), 1.0F))
        .build();

    /** 钢盔大肥鱼：力量 I + 抗性提升 I。 */
    public static final Consumable HELMET_FISH_CONSUMABLE = Consumable.builder()
        .onConsume(new ApplyStatusEffectsConsumeEffect(List.of(
            new MobEffectInstance(MobEffects.STRENGTH, 2400, 0),
            new MobEffectInstance(MobEffects.RESISTANCE, 2400, 0)), 1.0F))
        .build();

    public static final RegistryObject<Item> BLUE_FAT_FISH = ITEMS.register("blue_fat_fish",
        () -> new BlueFatFishItem(new Item.Properties()
            .setId(ITEMS.key("blue_fat_fish"))
            .food(FISH_FOOD, BLUE_FISH_CONSUMABLE)
            .stacksTo(64)));

    public static final RegistryObject<Item> STEEL_HELMET = ITEMS.register("steel_helmet",
        () -> new Item(new Item.Properties()
            .setId(ITEMS.key("steel_helmet"))
            .stacksTo(64)));

    public static final RegistryObject<Item> STEEL_HELMET_FISH = ITEMS.register("steel_helmet_fish",
        () -> new TooltipItem(new Item.Properties()
            .setId(ITEMS.key("steel_helmet_fish"))
            .food(FISH_FOOD, HELMET_FISH_CONSUMABLE)
            .stacksTo(64)));

    public static final RegistryObject<Item> BEDROCK_STEEL_HELMET = ITEMS.register("bedrock_steel_helmet",
        () -> new TooltipItem(new Item.Properties()
            .setId(ITEMS.key("bedrock_steel_helmet"))
            .stacksTo(64)));

    public static final RegistryObject<Item> BEDROCK_STEEL_HELMET_FISH = ITEMS.register("bedrock_steel_helmet_fish",
        () -> new BedrockFishMaceItem(new Item.Properties()
            .setId(ITEMS.key("bedrock_steel_helmet_fish"))
            .stacksTo(1)
            .durability(500)
            .attributes(MaceItem.createAttributes())
            .rarity(Rarity.EPIC)
            .component(DataComponents.TOOL, MaceItem.createToolProperties())));

    /** 本模组专属创造模式栏位。 */
    public static final RegistryObject<CreativeModeTab> FISH_TAB = TABS.register("fish",
        () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.deepseekfish.fish"))
            .icon(() -> new ItemStack(BLUE_FAT_FISH.get()))
            .displayItems((params, output) -> {
                output.accept(BLUE_FAT_FISH.get());
                output.accept(STEEL_HELMET.get());
                output.accept(STEEL_HELMET_FISH.get());
                output.accept(BEDROCK_STEEL_HELMET.get());
                output.accept(BEDROCK_STEEL_HELMET_FISH.get());
            })
            .build());

    private ModItems() {
    }
}
