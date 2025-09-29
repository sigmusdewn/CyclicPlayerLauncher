package com.sigmusdewn.cyclicplayerlauncher;

import net.neoforged.neoforge.common.ModConfigSpec;

public class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue ENABLED = BUILDER
            .comment("Enable or disable the Player Launcher item")
            .define("enabled", true);

    public static final ModConfigSpec.IntValue COOLDOWN = BUILDER
            .comment("Cooldown in ticks after using the launcher (20 ticks = 1 second)")
            .defineInRange("cooldown", 20, 0, 1200);

    public static final ModConfigSpec.IntValue BASIC_DURABILITY = BUILDER
            .comment("Durability of the basic Player Launcher")
            .defineInRange("basicDurability", 2000, 1, 100000);

    public static final ModConfigSpec.IntValue REINFORCED_DURABILITY = BUILDER
            .comment("Durability of the Reinforced Player Launcher")
            .defineInRange("reinforcedDurability", 25000, 1, 100000);

    public static final ModConfigSpec.DoubleValue POWER_MULTIPLIER = BUILDER
            .comment("Multiplier for launch power (higher = faster)")
            .defineInRange("powerMultiplier", 1.0, 0.1, 5.0);

    public static final ModConfigSpec.IntValue POTION_DURATION = BUILDER
            .comment("Duration of bounce effect in ticks (20 ticks = 1 second)")
            .defineInRange("potionDuration", 200, 0, 6000);

    public static final ModConfigSpec.DoubleValue BOUNCE_HEIGHT_MULTIPLIER = BUILDER
            .comment("How high you bounce (1.0 = same height, 1.2 = 20% higher)")
            .defineInRange("bounceHeightMultiplier", 1.2, 0.1, 3.0);

    public static final ModConfigSpec.IntValue MIN_BOUNCE_HEIGHT = BUILDER
            .comment("Minimum fall distance in blocks to trigger a bounce")
            .defineInRange("minBounceHeight", 3, 0, 20);

    static final ModConfigSpec SPEC = BUILDER.build();
}