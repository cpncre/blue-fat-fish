package com.deepseek.fish;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
        DeferredRegister.create(ForgeRegistries.ITEMS, DeepSeekFishMod.MOD_ID);
    public static final DeferredRegister<CreativeModeTab> TABS =
        DeferredRegister.create(Registries.CREATIVE_MODE_TAB, DeepSeekFishMod.MOD_ID);

    /** 钢盔：一个头盔顶一整套铁装备（全套铁甲 = 15 点护甲），外观沿用铁甲。 */
    public static final ArmorMaterial STEEL_HELMET_MATERIAL = new ArmorMaterial() {
        @Override
        public int getDurabilityForType(ArmorItem.Type type) {
            return switch (type) {
                case HELMET -> 165;
                case CHESTPLATE -> 240;
                case LEGGINGS -> 225;
                case BOOTS -> 195;
            };
        }

        @Override
        public int getDefenseForType(ArmorItem.Type type) {
            return type == ArmorItem.Type.HELMET ? 15 : 0;
        }

        @Override
        public int getEnchantmentValue() {
            return 9;
        }

        @Override
        public SoundEvent getEquipSound() {
            return SoundEvents.ARMOR_EQUIP_IRON;
        }

        @Override
        public Ingredient getRepairIngredient() {
            return Ingredient.of(Items.IRON_BLOCK);
        }

        @Override
        public String getName() {
            return "iron";
        }

        @Override
        public float getToughness() {
            return 0.0F;
        }

        @Override
        public float getKnockbackResistance() {
            return 0.0F;
        }
    };

    /** 蓝色大肥鱼：回满饥饿与饱和度，附带生命恢复 I 2 分钟。 */
    public static final FoodProperties BLUE_FAT_FISH_FOOD = new FoodProperties.Builder()
        .nutrition(20)
        .saturationMod(20.0F)
        .alwaysEat()
        .effect(() -> new MobEffectInstance(MobEffects.REGENERATION, 2400, 0), 1.0F)
        .build();

    /** 晕倒的大肥鱼：回满饥饿与饱和度，附带抗性提升 II 2 分钟。 */
    public static final FoodProperties FAINTED_FISH_FOOD = new FoodProperties.Builder()
        .nutrition(20)
        .saturationMod(20.0F)
        .alwaysEat()
        .effect(() -> new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 2400, 1), 1.0F)
        .build();

    /** 大白饭：回满饥饿与饱和，另附饱和效果 2 分钟。 */
    public static final FoodProperties RICE_FOOD = new FoodProperties.Builder()
        .nutrition(20)
        .saturationMod(20.0F)
        .alwaysEat()
        .effect(() -> new MobEffectInstance(MobEffects.SATURATION, 2400, 0), 1.0F)
        .build();

    /** 吃白饭的大肥鱼：金苹果效果 + 速度 I 2 分钟 + 急迫 I 2 分钟。 */
    public static final FoodProperties RICE_FISH_FOOD = new FoodProperties.Builder()
        .nutrition(20)
        .saturationMod(20.0F)
        .alwaysEat()
        .effect(() -> new MobEffectInstance(MobEffects.ABSORPTION, 2400, 0), 1.0F)
        .effect(() -> new MobEffectInstance(MobEffects.REGENERATION, 100, 1), 1.0F)
        .effect(() -> new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 2400, 0), 1.0F)
        .effect(() -> new MobEffectInstance(MobEffects.DIG_SPEED, 2400, 0), 1.0F)
        .build();

    /** 大肥鱼盖浇饭：附魔金苹果效果 + 速度 II / 急迫 I / 抗性提升 II / 跳跃提升 I / 力量 II（各 2 分钟）+ 生命恢复 II 1 分钟。 */
    public static final FoodProperties FISH_RICE_BOWL_FOOD = new FoodProperties.Builder()
        .nutrition(20)
        .saturationMod(20.0F)
        .alwaysEat()
        .effect(() -> new MobEffectInstance(MobEffects.ABSORPTION, 2400, 3), 1.0F)
        .effect(() -> new MobEffectInstance(MobEffects.REGENERATION, 1200, 1), 1.0F)
        .effect(() -> new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 6000, 0), 1.0F)
        .effect(() -> new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 2400, 1), 1.0F)
        .effect(() -> new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 2400, 1), 1.0F)
        .effect(() -> new MobEffectInstance(MobEffects.DIG_SPEED, 2400, 0), 1.0F)
        .effect(() -> new MobEffectInstance(MobEffects.JUMP, 2400, 0), 1.0F)
        .effect(() -> new MobEffectInstance(MobEffects.DAMAGE_BOOST, 2400, 1), 1.0F)
        .build();

    public static final RegistryObject<Item> BLUE_FAT_FISH = ITEMS.register("blue_fat_fish",
        () -> new BlueFatFishItem(new Item.Properties()
            .food(BLUE_FAT_FISH_FOOD)
            .stacksTo(64)));

    /** 钢盔：五个铁块 + 煤炭合成，可以戴在头上，一个顶一套铁装备。 */
    public static final RegistryObject<Item> STEEL_HELMET = ITEMS.register("steel_helmet",
        () -> new ArmorItem(STEEL_HELMET_MATERIAL, ArmorItem.Type.HELMET, new Item.Properties()));

    /** 钢盔大肥鱼：近战武器，伤害 13，自带击退 V（配方 NBT），有耐久，耐久耗尽变成晕倒的大肥鱼。 */
    public static final RegistryObject<Item> STEEL_HELMET_FISH = ITEMS.register("steel_helmet_fish",
        () -> new FishWeaponItem(13.0, new Item.Properties()
            .stacksTo(1)
            .durability(150)));

    /** 晕倒的大肥鱼：钢盔大肥鱼耐久耗尽后的样子，可以吃。 */
    public static final RegistryObject<Item> FAINTED_FISH = ITEMS.register("fainted_fish",
        () -> new FaintedFishItem(new Item.Properties()
            .food(FAINTED_FISH_FOOD)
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

    /** 钢盆：与桶一样能装液体，也能当武器（伤害 4，命中爆炸，最大伤害 32）。 */
    public static final RegistryObject<Item> STEEL_BASIN = ITEMS.register("steel_basin",
        () -> new BasinItem(BasinItem.Kind.STEEL, 4.0, new Item.Properties().stacksTo(1)));

    /** 水盆：与水桶作用相同，伤害 9，爆炸最大伤害 16。 */
    public static final RegistryObject<Item> WATER_BASIN = ITEMS.register("water_basin",
        () -> new BasinItem(BasinItem.Kind.WATER, 9.0, new Item.Properties().stacksTo(1)));

    /** 岩浆盆：与岩浆桶作用相同，伤害 11，爆炸最大伤害 48，生成火焰并附加岩浆伤害。 */
    public static final RegistryObject<Item> LAVA_BASIN = ITEMS.register("lava_basin",
        () -> new BasinItem(BasinItem.Kind.LAVA, 11.0, new Item.Properties().stacksTo(1)));

    /** 奶盆：与奶桶作用相同（可饮用清除效果），攻击去除目标增益，不爆炸。 */
    public static final RegistryObject<Item> MILK_BASIN = ITEMS.register("milk_basin",
        () -> new BasinItem(BasinItem.Kind.MILK, 4.0, new Item.Properties().stacksTo(1)));

    /** 大钢盆：只能通过吃大肥鱼盖浇饭获得，没有桶功能，伤害 16，爆炸最大伤害 108。 */
    public static final RegistryObject<Item> BIG_STEEL_BASIN = ITEMS.register("big_steel_basin",
        () -> new BasinItem(BasinItem.Kind.BIG, 16.0, new Item.Properties().stacksTo(1)));

    /** 吃白饭的大肥鱼：大白饭 + 蓝色大肥鱼，吃完留下钢盆。 */
    public static final RegistryObject<Item> RICE_FISH = ITEMS.register("rice_fish",
        () -> new Item(new Item.Properties()
            .stacksTo(16)
            .craftRemainder(STEEL_BASIN.get())
            .food(RICE_FISH_FOOD)));

    /** 大肥鱼盖浇饭：四个大白饭围着一条蓝色大肥鱼，吃完留下唯一的大钢盆。 */
    public static final RegistryObject<Item> FISH_RICE_BOWL = ITEMS.register("fish_rice_bowl",
        () -> new Item(new Item.Properties()
            .stacksTo(16)
            .craftRemainder(BIG_STEEL_BASIN.get())
            .food(FISH_RICE_BOWL_FOOD)));

    public static final RegistryObject<CreativeModeTab> FISH_TAB = TABS.register("fish",
        () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.deepseekfish.fish"))
            .icon(() -> new ItemStack(BLUE_FAT_FISH.get()))
            .displayItems((params, output) -> {
                output.accept(BLUE_FAT_FISH.get());
                output.accept(STEEL_HELMET.get());
                output.accept(STEEL_HELMET_FISH.get());
                output.accept(FAINTED_FISH.get());
                output.accept(BLUE_SMALL_FISH.get());
                output.accept(TOKEN.get());
                output.accept(RICE.get());
                output.accept(RICE_FISH.get());
                output.accept(FISH_RICE_BOWL.get());
                output.accept(STEEL_BASIN.get());
                output.accept(WATER_BASIN.get());
                output.accept(LAVA_BASIN.get());
                output.accept(MILK_BASIN.get());
                output.accept(BIG_STEEL_BASIN.get());
            })
            .build());

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
        TABS.register(modEventBus);
    }

    private ModItems() {
    }
}
