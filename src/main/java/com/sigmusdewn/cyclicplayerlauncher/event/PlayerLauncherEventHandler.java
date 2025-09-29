package com.sigmusdewn.cyclicplayerlauncher.event;

import com.sigmusdewn.cyclicplayerlauncher.item.PlayerLauncherItem;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

public class PlayerLauncherEventHandler {
    
    @SubscribeEvent
    public void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        Player player = event.getEntity();
        ItemStack held = player.getItemInHand(event.getHand());
        
        if (held.getItem() instanceof PlayerLauncherItem) {
            // Check if timeout is still active
            if (PlayerLauncherItem.getTimeout(held) > 0) {
                return;
            }
            
            PlayerLauncherItem.setTimeout(held);
            event.setCanceled(true);
            
            // Play sound
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.3F, 1.0F);
            
            if (!player.level().isClientSide) {
                PlayerLauncherItem.toggleMode(held);
                String mode = PlayerLauncherItem.isForwardMode(held) ? "Forward Launch" : "Reverse Launch";
                player.displayClientMessage(Component.literal(mode), true);
            }
        }
    }
}