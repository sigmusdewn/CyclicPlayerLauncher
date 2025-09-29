package com.sigmusdewn.cyclicplayerlauncher.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public class BounceEffect extends MobEffect {
    
    private static final double VERTICAL_MOMENTUM_FACTOR = 0.917;
    
    public BounceEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x91E459); // Green color like slime
    }
    
    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        // Preserve momentum while in air - reduces gravity's effect and maintains horizontal speed
        if (!entity.onGround() && !entity.isFallFlying()) {
            double currentY = entity.getDeltaMovement().y;
            double currentX = entity.getDeltaMovement().x;
            double currentZ = entity.getDeltaMovement().z;
            
            // Counteract gravity when falling
            double newY = currentY + (currentY < 0 ? 0.012 : 0);
            
            // Preserve horizontal momentum by counteracting air resistance (0.91 drag factor)
            // Multiply by ~1.0989 to cancel out the 0.91 drag that will be applied
            double dragCompensation = 1.0 / 0.91;
            double newX = currentX * dragCompensation;
            double newZ = currentZ * dragCompensation;
            
            entity.setDeltaMovement(newX, newY, newZ);
        }
        return true;
    }
    
    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        // Apply every tick
        return true;
    }
}