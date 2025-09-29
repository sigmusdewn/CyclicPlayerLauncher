package com.sigmusdewn.cyclicplayerlauncher.event;

import com.sigmusdewn.cyclicplayerlauncher.Config;
import com.sigmusdewn.cyclicplayerlauncher.CyclicPlayerLauncher;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

public class BounceEventHandler {
    
    private static final float DAMAGE_REDUCTION = 0.1f;
    private static final String NBT_MOTIONY = "BounceMotionY";
    private static final String NBT_TICK = "BounceTick";
    private static final String NBT_LAST_Y = "BounceLastY";
    private static final String NBT_FALLING_DIST = "BounceFallDist";
    
    @SubscribeEvent
    public void onFall(LivingFallEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        
        if (!player.hasEffect(CyclicPlayerLauncher.BOUNCE_EFFECT)) {
            return;
        }
        
        // If sneaking, reduce damage instead of bouncing
        if (player.isCrouching()) {
            if (!player.level().isClientSide) {
                event.setDamageMultiplier(DAMAGE_REDUCTION);
            }
            return;
        }
        
        // Only bounce if falling from a significant height
        if (event.getDistance() >= Config.MIN_BOUNCE_HEIGHT.get()) {
            event.setDamageMultiplier(0);
            
            if (!player.level().isClientSide) {
                // Cancel fall damage on server
                event.setCanceled(true);
            } else {
                // Client-side effects
                float volume = Math.min(1.0F, 0.5F / event.getDistance());
                player.level().playSound(
                    player,
                    player.getX(), player.getY(), player.getZ(),
                    SoundEvents.SLIME_BLOCK_FALL,
                    SoundSource.PLAYERS,
                    volume, 1.0F
                );
                
                // Spawn slime particles
                for (int i = 0; i < 8; i++) {
                    player.level().addParticle(
                        ParticleTypes.ITEM_SLIME,
                        player.getX() + (Math.random() - 0.5) * player.getBbWidth(),
                        player.getY(),
                        player.getZ() + (Math.random() - 0.5) * player.getBbWidth(),
                        0, 0, 0
                    );
                }
                
                event.setDistance(0);
                
                // Reverse vertical momentum for bounce (works even with elytra/creative)
                double newMotionY = -player.getDeltaMovement().y * Config.BOUNCE_HEIGHT_MULTIPLIER.get();
                
                // Store bounce info for next tick
                CompoundTag data = player.getPersistentData();
                data.putInt(NBT_TICK, player.tickCount + 1);
                data.putDouble(NBT_MOTIONY, newMotionY);
                
                // Adjust position slightly to prevent ground detection
                player.setPos(player.getX(), player.getY() + 0.01, player.getZ());
            }
        }
    }
    
    @SubscribeEvent
    public void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        
        if (player == null || !player.isAlive()) {
            return;
        }
        
        if (!player.hasEffect(CyclicPlayerLauncher.BOUNCE_EFFECT)) {
            return;
        }
        
        // Apply delayed bounce from previous tick
        CompoundTag data = player.getPersistentData();
        if (data.contains(NBT_TICK) && data.getInt(NBT_TICK) == player.tickCount) {
            double motionY = data.getDouble(NBT_MOTIONY);
            if (motionY > 0) {
                player.setDeltaMovement(
                    player.getDeltaMovement().x,
                    motionY,
                    player.getDeltaMovement().z
                );
                // Clear the stored data
                data.remove(NBT_TICK);
                data.remove(NBT_MOTIONY);
            }
        }
        
        // Check for "landing" even when flying/creative to trigger bounce
        if ((player.getAbilities().flying || player.isFallFlying()) && !player.onGround()) {
            double currentY = player.getY();
            
            // Store last Y position
            if (!data.contains(NBT_LAST_Y)) {
                data.putDouble(NBT_LAST_Y, currentY);
                data.putDouble(NBT_FALLING_DIST, 0);
            }
            
            double lastY = data.getDouble(NBT_LAST_Y);
            double fallDist = data.getDouble(NBT_FALLING_DIST);
            
            // Track falling distance
            if (currentY < lastY) {
                fallDist += (lastY - currentY);
                data.putDouble(NBT_FALLING_DIST, fallDist);
            }
            
            data.putDouble(NBT_LAST_Y, currentY);
            
            // Check if player is about to touch ground
            AABB checkBox = player.getBoundingBox().move(0, -0.5, 0);
            boolean nearGround = !player.level().noCollision(player, checkBox);
            
            if (nearGround && fallDist >= Config.MIN_BOUNCE_HEIGHT.get() && player.getDeltaMovement().y < 0) {
                // Trigger bounce for flying players
                double bounceVelocity = -player.getDeltaMovement().y * Config.BOUNCE_HEIGHT_MULTIPLIER.get();
                
                player.setDeltaMovement(
                    player.getDeltaMovement().x,
                    bounceVelocity,
                    player.getDeltaMovement().z
                );
                
                // Play effects
                player.level().playSound(
                    player,
                    player.getX(), player.getY(), player.getZ(),
                    SoundEvents.SLIME_BLOCK_FALL,
                    SoundSource.PLAYERS,
                    0.5F, 1.0F
                );
                
                for (int i = 0; i < 8; i++) {
                    player.level().addParticle(
                        ParticleTypes.ITEM_SLIME,
                        player.getX() + (Math.random() - 0.5) * player.getBbWidth(),
                        player.getY(),
                        player.getZ() + (Math.random() - 0.5) * player.getBbWidth(),
                        0, 0, 0
                    );
                }
                
                // Reset fall distance
                data.putDouble(NBT_FALLING_DIST, 0);
            }
        } else {
            // Reset tracking when on ground
            data.remove(NBT_LAST_Y);
            data.remove(NBT_FALLING_DIST);
        }
    }
}