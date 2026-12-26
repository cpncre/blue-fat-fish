package com.deepseek.fish;

import java.util.List;
import java.util.Map;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Weapon;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;

public final class ModItems {
    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(DeepSeekFishMod.MOD_ID, path);
    }

    private static ResourceKey<Item> key(String path) {
        return ResourceKey.create(Registries.ITEM, id(path));
    }

    /** 武器属性：给定最终攻击伤害（玩家空手基础 1 点 + 附加），攻击速度按剑的 -2.4 计算。 */
    private static ItemAttributeModifiers weaponAttributes(String name, double totalDamage) {
        return ItemAttributeModifiers.builder()
            .add(Attributes.ATTACK_DAMAGE,
                new AttributeModifier(id(name + "/attack_damage"), totalDamage - 1.0, AttributeModifier.Operation.ADD_VALUE),
                EquipmentSlotGroup.MAINHAND)
            .add(Attributes.ATTACK_SPEED,
                new AttributeModifier(id(name + "/attack_speed"), -2.4, AttributeModifier.Operation.ADD_VALUE),
                EquipmentSlotGroup.MAINHAND)
            .build();
    }

    /** 钢盔：一个头盔顶一整套铁装备（全套铁甲 = 15 点护甲）。 */
    public static final ArmorMaterial STEEL_HELMET_MATERIAL = new ArmorMaterial(
        15,
        Map.of(
            ArmorType.BOOTS, 2,
            ArmorType.LEGGINGS, 5,
            ArmorType.CHESTPLATE, 6,
            ArmorType.HELMET, 15,
            ArmorType.BODY, 5),
        9,
        SoundEvents.ARMOR_EQUIP_IRON,
        0.0F,
        0.0F,
        ItemTags.REPAIRS_IRON_ARMOR,
        EquipmentAssets.IRON);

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

    /** 晕倒的大肥鱼：抗性提升 II，持续 2 分钟。 */
    public static final Consumable FAINTED_FISH_CONSUMABLE = Consumable.builder()
        .onConsume(new ApplyStatusEffectsConsumeEffect(
            new MobEffectInstance(MobEffects.RESISTANCE, 2400, 1), 1.0F))
        .build();

    /** 吃白饭的大肥鱼：金苹果效果 + 速度 I 2 分钟 + 急迫 I 2 分钟。 */
    public static final Consumable RICE_FISH_CONSUMABLE = Consumable.builder()
        .onConsume(new ApplyStatusEffectsConsumeEffect(List.of(
            new MobEffectInstance(MobEffects.ABSORPTION, 2400, 0),
            new MobEffectInstance(MobEffects.REGENERATION, 100, 1),
            new MobEffectInstance(MobEffects.SPEED, 2400, 0),
            new MobEffectInstance(MobEffects.HASTE, 2400, 0)), 1.0F))
        .build();

    /** 大肥鱼盖浇饭：附魔金苹果效果 + 速度 II / 急迫 I / 抗性提升 II / 跳跃提升 I / 力量 II（各 2 分钟）+ 生命恢复 II 1 分钟。 */
    public static final Consumable FISH_RICE_BOWL_CONSUMABLE = Consumable.builder()
        .onConsume(new ApplyStatusEffectsConsumeEffect(List.of(
            new MobEffectInstance(MobEffects.ABSORPTION, 2400, 3),
            new MobEffectInstance(MobEffects.REGENERATION, 1200, 1),
            new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 6000, 0),
            new MobEffectInstance(MobEffects.RESISTANCE, 2400, 1),
            new MobEffectInstance(MobEffects.SPEED, 2400, 1),
            new MobEffectInstance(MobEffects.HASTE, 2400, 0),
            new MobEffectInstance(MobEffects.JUMP_BOOST, 2400, 0),
            new MobEffectInstance(MobEffects.STRENGTH, 2400, 1)), 1.0F))
        .build();

    public static final Item BLUE_FAT_FISH = Registry.register(
        BuiltInRegistries.ITEM,
        id("blue_fat_fish"),
        new BlueFatFishItem(new Item.Properties()
            .setId(key("blue_fat_fish"))
            .food(FISH_FOOD, BLUE_FISH_CONSUMABLE)
            .stacksTo(64))
    );

    /** 钢盔：五个铁块 + 煤炭合成，可以戴在头上，一个顶一套铁装备。 */
    public static final Item STEEL_HELMET = Registry.register(
        BuiltInRegistries.ITEM,
        id("steel_helmet"),
        new Item(new Item.Properties()
            .setId(key("steel_helmet"))
            .humanoidArmor(STEEL_HELMET_MATERIAL, ArmorType.HELMET)
            .stacksTo(1))
    );

    /** 钢盔大肥鱼：近战武器，伤害 13，自带击退 V，有耐久，耐久耗尽变成晕倒的大肥鱼。 */
    public static final Item STEEL_HELMET_FISH = Registry.register(
        BuiltInRegistries.ITEM,
        id("steel_helmet_fish"),
        new FishWeaponItem(new Item.Properties()
            .setId(key("steel_helmet_fish"))
            .stacksTo(1)
            .durability(150)
            .attributes(weaponAttributes("steel_helmet_fish", 13.0))
            .component(DataComponents.WEAPON, new Weapon(1)))
    );

    /** 晕倒的大肥鱼：钢盔大肥鱼耐久耗尽后的样子，可以吃（回满饥饿 + 抗性提升 II）。 */
    public static final Item FAINTED_FISH = Registry.register(
        BuiltInRegistries.ITEM,
        id("fainted_fish"),
        new FaintedFishItem(new Item.Properties()
            .setId(key("fainted_fish"))
            .food(FISH_FOOD, FAINTED_FISH_CONSUMABLE)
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

    /** 钢盆：与桶一样能装液体，也能当武器（伤害 4，命中爆炸，最大伤害 32）。 */
    public static final Item STEEL_BASIN = Registry.register(
        BuiltInRegistries.ITEM,
        id("steel_basin"),
        new BasinItem(BasinItem.Kind.STEEL, new Item.Properties()
            .setId(key("steel_basin"))
            .stacksTo(1)
            .attributes(weaponAttributes("steel_basin", 4.0))
            .component(DataComponents.WEAPON, new Weapon(1)))
    );

    /** 水盆：与水桶作用相同，伤害 9，爆炸最大伤害 16。 */
    public static final Item WATER_BASIN = Registry.register(
        BuiltInRegistries.ITEM,
        id("water_basin"),
        new BasinItem(BasinItem.Kind.WATER, new Item.Properties()
            .setId(key("water_basin"))
            .stacksTo(1)
            .attributes(weaponAttributes("water_basin", 9.0))
            .component(DataComponents.WEAPON, new Weapon(1)))
    );

    /** 岩浆盆：与岩浆桶作用相同，伤害 11，爆炸最大伤害 48，生成火焰并附加岩浆伤害。 */
    public static final Item LAVA_BASIN = Registry.register(
        BuiltInRegistries.ITEM,
        id("lava_basin"),
        new BasinItem(BasinItem.Kind.LAVA, new Item.Properties()
            .setId(key("lava_basin"))
            .stacksTo(1)
            .attributes(weaponAttributes("lava_basin", 11.0))
            .component(DataComponents.WEAPON, new Weapon(1)))
    );

    /** 奶盆：与奶桶作用相同（可饮用清除效果），攻击去除目标增益，不爆炸。 */
    public static final Item MILK_BASIN = Registry.register(
        BuiltInRegistries.ITEM,
        id("milk_basin"),
        new BasinItem(BasinItem.Kind.MILK, new Item.Properties()
            .setId(key("milk_basin"))
            .stacksTo(1)
            .attributes(weaponAttributes("milk_basin", 4.0))
            .component(DataComponents.WEAPON, new Weapon(1)))
    );

    /** 大钢盆：只能通过吃大肥鱼盖浇饭获得，没有桶功能，伤害 16，爆炸最大伤害 108。 */
    public static final Item BIG_STEEL_BASIN = Registry.register(
        BuiltInRegistries.ITEM,
        id("big_steel_basin"),
        new BasinItem(BasinItem.Kind.BIG, new Item.Properties()
            .setId(key("big_steel_basin"))
            .stacksTo(1)
            .attributes(weaponAttributes("big_steel_basin", 16.0))
            .component(DataComponents.WEAPON, new Weapon(1)))
    );

    /** 吃白饭的大肥鱼：大白饭 + 蓝色大肥鱼，吃完留下钢盆。 */
    public static final Item RICE_FISH = Registry.register(
        BuiltInRegistries.ITEM,
        id("rice_fish"),
        new Item(new Item.Properties()
            .setId(key("rice_fish"))
            .stacksTo(16)
            .food(RICE_FOOD, RICE_FISH_CONSUMABLE)
            .usingConvertsTo(STEEL_BASIN))
    );

    /** 大肥鱼盖浇饭：四个大白饭围着一条蓝色大肥鱼，吃完留下唯一的大钢盆。 */
    public static final Item FISH_RICE_BOWL = Registry.register(
        BuiltInRegistries.ITEM,
        id("fish_rice_bowl"),
        new Item(new Item.Properties()
            .setId(key("fish_rice_bowl"))
            .stacksTo(16)
            .food(RICE_FOOD, FISH_RICE_BOWL_CONSUMABLE)
            .usingConvertsTo(BIG_STEEL_BASIN))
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
                    output.accept(FAINTED_FISH);
                    output.accept(BEDROCK_STEEL_HELMET);
                    output.accept(BEDROCK_STEEL_HELMET_FISH);
                    output.accept(BLUE_SMALL_FISH);
                    output.accept(TOKEN);
                    output.accept(RICE);
                    output.accept(RICE_FISH);
                    output.accept(FISH_RICE_BOWL);
                    output.accept(STEEL_BASIN);
                    output.accept(WATER_BASIN);
                    output.accept(LAVA_BASIN);
                    output.accept(MILK_BASIN);
                    output.accept(BIG_STEEL_BASIN);
                })
                .build()
        );
    }

    private ModItems() {
    }
}
