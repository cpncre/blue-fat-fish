package com.deepseek.fish;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
        DeferredRegister.create(ForgeRegistries.ITEMS, DeepSeekFishMod.MOD_ID);

    /** 回满饥饿值（20 点），饱和度给足。 */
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

    public static final RegistryObject<Item> BLUE_FAT_FISH = ITEMS.register("blue_fat_fish",
        () -> new BlueFatFishItem(new Item.Properties()
            .setId(ITEMS.key("blue_fat_fish"))
            .food(BLUE_FAT_FISH_FOOD, BLUE_FAT_FISH_CONSUMABLE)
            .stacksTo(64)));

    static void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FOOD_AND_DRINKS) {
            event.accept(BLUE_FAT_FISH);
        }
    }

    private ModItems() {
    }
}
