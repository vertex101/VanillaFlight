package com.vanillaflight;

import com.vanillaflight.registry.ModItems;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(VanillaFlight.MOD_ID)
public class VanillaFlight {
    // Must match mod_id in gradle.properties.
    public static final String MOD_ID = "vanillaflight";

    public VanillaFlight(IEventBus modEventBus) {
        ModItems.register(modEventBus);
    }
}
