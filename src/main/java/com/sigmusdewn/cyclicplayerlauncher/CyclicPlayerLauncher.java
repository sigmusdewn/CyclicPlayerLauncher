package com.sigmusdewn.cyclicplayerlauncher;

import com.mojang.logging.LogUtils;
import com.sigmusdewn.cyclicplayerlauncher.effect.BounceEffect;
import com.sigmusdewn.cyclicplayerlauncher.event.BounceEventHandler;
import com.sigmusdewn.cyclicplayerlauncher.event.PlayerLauncherEventHandler;
import com.sigmusdewn.cyclicplayerlauncher.item.PlayerLauncherItem;
import com.sigmusdewn.cyclicplayerlauncher.item.ReinforcedPlayerLauncherItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.slf4j.Logger;

@Mod(CyclicPlayerLauncher.MODID)
public class CyclicPlayerLauncher {
    public static final String MODID = "cyclicplayerlauncher";
    public static final Logger LOGGER = LogUtils.getLogger();
    
    // Item Registry
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    
    // Mob Effect Registry
    public static final DeferredRegister<MobEffect> MOB_EFFECTS = 
        DeferredRegister.create(Registries.MOB_EFFECT, MODID);
    
    // Creative Tab Registry
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = 
        DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);
    
    // Register the Player Launcher item (use hardcoded durability, config won't be loaded yet)
    public static final DeferredItem<PlayerLauncherItem> PLAYER_LAUNCHER = 
        ITEMS.register("player_launcher", () -> new PlayerLauncherItem(new Item.Properties(), 2000));
    
    // Register the Reinforced Player Launcher item
    public static final DeferredItem<ReinforcedPlayerLauncherItem> REINFORCED_PLAYER_LAUNCHER = 
        ITEMS.register("reinforced_player_launcher", () -> new ReinforcedPlayerLauncherItem(new Item.Properties()));
    
    // Register the Bounce effect
    public static final DeferredHolder<MobEffect, BounceEffect> BOUNCE_EFFECT = 
        MOB_EFFECTS.register("bounce", BounceEffect::new);
    
    // Register creative tab
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> LAUNCHER_TAB = 
        CREATIVE_MODE_TABS.register("launcher_tab", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.cyclicplayerlauncher"))
            .icon(() -> PLAYER_LAUNCHER.get().getDefaultInstance())
            .displayItems((parameters, output) -> {
                output.accept(PLAYER_LAUNCHER.get());
                output.accept(REINFORCED_PLAYER_LAUNCHER.get());
            }).build());
    
    public CyclicPlayerLauncher(IEventBus modEventBus, ModContainer modContainer) {
        // Register items
        ITEMS.register(modEventBus);
        
        // Register mob effects
        MOB_EFFECTS.register(modEventBus);
        
        // Register creative tabs
        CREATIVE_MODE_TABS.register(modEventBus);
        
        // Register event handlers
        NeoForge.EVENT_BUS.register(new PlayerLauncherEventHandler());
        NeoForge.EVENT_BUS.register(new BounceEventHandler());
        
        // Register config
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
        
        LOGGER.info("Cyclic Player Launcher initialized!");
    }
}