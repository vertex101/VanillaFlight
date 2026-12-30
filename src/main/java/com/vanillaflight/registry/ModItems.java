package com.vanillaflight.registry;

import com.vanillaflight.VanillaFlight;
import com.vanillaflight.item.CharmTier;
import com.vanillaflight.item.FlightCharmItem;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(VanillaFlight.MOD_ID);

    public static final Map<CharmTier, DeferredItem<FlightCharmItem>> CHARMS = new EnumMap<>(CharmTier.class);

    static {
        for (CharmTier tier : CharmTier.values()) {
            CHARMS.put(tier, ITEMS.registerItem(tier.id() + "_flight_charm", properties ->
                    // Netherite items survive lava.
                    new FlightCharmItem(tier, tier == CharmTier.NETHERITE ? properties.fireResistant() : properties)));
        }
    }

    private ModItems() {}

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
        modEventBus.addListener(ModItems::addToCreativeTabs);
    }

    private static void addToCreativeTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            CHARMS.values().forEach(charm -> event.accept(charm.get()));
        }
    }
}
