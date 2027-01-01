package com.vanillaflight.client;

import com.vanillaflight.VanillaFlight;
import com.vanillaflight.registry.ModItems;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import top.theillusivec4.curios.api.client.ICurioRenderer;

@Mod(value = VanillaFlight.MOD_ID, dist = Dist.CLIENT)
public final class VanillaFlightClient {
    public VanillaFlightClient(IEventBus modEventBus, ModContainer container) {
        // The Config button in the Mods menu.
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        modEventBus.addListener(VanillaFlightClient::registerModels);
        modEventBus.addListener(VanillaFlightClient::registerWings);
    }

    private static void registerModels(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(WingsModel.LAYER, WingsModel::createLayer);
    }

    private static void registerWings(FMLClientSetupEvent event) {
        event.enqueueWork(() -> ModItems.CHARMS.forEach((tier, charm) -> ICurioRenderer.register(charm.get(), () -> new WingsRenderer(tier))));
    }
}
