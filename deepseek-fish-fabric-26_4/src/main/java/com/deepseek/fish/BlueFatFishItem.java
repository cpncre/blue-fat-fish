package com.deepseek.fish;

import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

/**
 * 蓝色大肥鱼物品：在提示框中显示那句可爱的“窝不是吃的！”。
 */
public class BlueFatFishItem extends Item {
    public BlueFatFishItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.translatable("item.deepseekfish.blue_fat_fish.tooltip"));
    }
}
