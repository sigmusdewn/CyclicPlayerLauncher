package com.sigmusdewn.cyclicplayerlauncher.item;

import com.sigmusdewn.cyclicplayerlauncher.Config;
import com.sigmusdewn.cyclicplayerlauncher.CyclicPlayerLauncher;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class PlayerLauncherItem extends Item {
    
    private static final int POTION_TIME = 200; // 10 seconds
    private static final float POWER_UPSCALE = 5.18F;
    private static final float MAX_POWER = 6.7F;
    private static final float VERTICAL_FACTOR = 2.88F;
    private static final int MAX_USE_DURATION = 53000;
    
    private static final String NBT_MODE = "LauncherMode";
    private static final String NBT_TIMEOUT = "ModeTimeout";
    
    private final int baseDurability;
    
    public PlayerLauncherItem(Properties properties, int durability) {
        super(properties.durability(durability));
        this.baseDurability = durability;
    }
    
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResultHolder.fail(player.getItemInHand(hand));
        }
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }
    
    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        if (!(entity instanceof Player player)) {
            return;
        }
        
        if (player.getCooldowns().isOnCooldown(this)) {
            return;
        }
        
        int charge = this.getUseDuration(stack, entity) - timeLeft;
        float power = Math.min(MAX_POWER, BowItem.getPowerForTime(charge) * POWER_UPSCALE);
        
        Vec3 lookVec = player.getLookAngle().normalize();
        boolean isForward = isForwardMode(stack);
        int direction = isForward ? 1 : -1;
        power *= direction;
        
        player.push(
            lookVec.x * power,
            lookVec.y * power / VERTICAL_FACTOR,
            lookVec.z * power
        );
        
        player.hurtMarked = true; // Sync velocity to client
        
        // Add bounce effect instead of jump boost
        player.addEffect(new MobEffectInstance(CyclicPlayerLauncher.BOUNCE_EFFECT, POTION_TIME, 0));
        
        level.playSound(null, player.getX(), player.getY(), player.getZ(), 
            SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.PLAYERS, 1.0F, 1.0F);
        
        player.getCooldowns().addCooldown(this, Config.COOLDOWN.get());
        
        // Damage the item
        stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(InteractionHand.MAIN_HAND));
    }
    
    @Override
    public void inventoryTick(ItemStack stack, Level level, net.minecraft.world.entity.Entity entity, int slotId, boolean isSelected) {
        tickTimeout(stack);
    }
    
    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return MAX_USE_DURATION;
    }
    
    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }
    
    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        boolean isForward = isForwardMode(stack);
        String mode = isForward ? "Forward Launch" : "Reverse Launch";
        tooltipComponents.add(Component.literal(mode).withStyle(ChatFormatting.GREEN));
        tooltipComponents.add(Component.literal("Left-click block to toggle mode").withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
    }
    
    @Override
    public boolean isFoil(ItemStack stack) {
        return stack.isEnchanted() || isForwardMode(stack);
    }
    
    // Mode management methods
    public static boolean isForwardMode(ItemStack stack) {
        CustomData customData = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        return customData.copyTag().getBoolean(NBT_MODE);
    }
    
    public static void toggleMode(ItemStack stack) {
        CustomData customData = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        var tag = customData.copyTag();
        boolean current = tag.getBoolean(NBT_MODE);
        tag.putBoolean(NBT_MODE, !current);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }
    
    public static void setTimeout(ItemStack stack) {
        CustomData customData = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        var tag = customData.copyTag();
        tag.putInt(NBT_TIMEOUT, 15);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }
    
    public static int getTimeout(ItemStack stack) {
        CustomData customData = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        return customData.copyTag().getInt(NBT_TIMEOUT);
    }
    
    private static void tickTimeout(ItemStack stack) {
        CustomData customData = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        var tag = customData.copyTag();
        int timeout = tag.getInt(NBT_TIMEOUT);
        if (timeout > 0) {
            tag.putInt(NBT_TIMEOUT, timeout - 1);
            stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        }
    }
}