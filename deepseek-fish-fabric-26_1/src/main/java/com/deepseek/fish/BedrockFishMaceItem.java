package com.deepseek.fish;

import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

/**
 * 磐石·钢盔大肥鱼：完全沿用原版重锤（Mace）的行为，只额外加一行说明文字。
 */
public class BedrockFishMaceItem extends MaceItem {
    public BedrockFishMaceItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltip, flag);
        tooltip.accept(Component.translatable(this.getDescriptionId() + ".tooltip"));
    }
}
