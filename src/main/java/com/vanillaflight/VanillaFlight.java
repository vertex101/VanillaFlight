package com.vanillaflight;

import com.vanillaflight.registry.ModAttachments;
import com.vanillaflight.registry.ModItems;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;

@Mod(VanillaFlight.MOD_ID)
public class VanillaFlight {
    // Must match mod_id in gradle.properties.
    public static final String MOD_ID = "vanillaflight";

    public VanillaFlight(IEventBus modEventBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.SYNCED, Config.SPEC);
        ModItems.register(modEventBus);
        ModAttachments.register(modEventBus);
    }
}
