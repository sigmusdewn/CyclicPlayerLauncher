package com.sigmusdewn.cyclicplayerlauncher.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public class ReinforcedPlayerLauncherItem extends PlayerLauncherItem {
    
    public ReinforcedPlayerLauncherItem(Properties properties) {
        super(properties, 25000);
    }
    
    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
        tooltipComponents.add(Component.literal("Reinforced with diamonds for extended durability").withStyle(ChatFormatting.AQUA));
    }
}