package com.vanillaflight;

import com.vanillaflight.item.CharmTier;
import com.vanillaflight.item.FlightCharmItem;
import java.util.Optional;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

@EventBusSubscriber(modid = VanillaFlight.MOD_ID)
public final class FlightEvents {
    private FlightEvents() {}

    /**
     * Curios only applies the charm's effect a moment after joining, and the game stops players from flying before that.
     * Applying it right away keeps players who left in mid-air from falling when they come back.
     */
    @SubscribeEvent
    static void keepFlyingAfterJoining(PlayerEvent.PlayerLoggedInEvent event) {
        wornCharm(event.getEntity()).ifPresent(worn -> ICurioItem.forEachModifier(worn.stack(), worn.slotContext(), (attribute, modifier) -> {
            AttributeInstance instance = event.getEntity().getAttribute(attribute);
            if (instance != null) {
                instance.addOrUpdateTransientModifier(modifier);
            }
        }));
    }

    @SubscribeEvent
    static void updateSpeed(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        float current = player.getAbilities().getFlyingSpeed();
        float wanted = wantedSpeed(player, current);
        if (current != wanted) {
            player.getAbilities().setFlyingSpeed(wanted);
            player.onUpdateAbilities();
        }
    }

    private static float wantedSpeed(ServerPlayer player, float current) {
        // Creative and spectator mode keep their own speed.
        if (!player.isCreative() && !player.isSpectator()) {
            Optional<SlotResult> worn = wornCharm(player);
            if (worn.isPresent()) {
                return ((FlightCharmItem) worn.get().stack().getItem()).tier().speed();
            }
        }
        // The speed is saved with the player. Only undo speeds that came from a charm, not those set by other mods.
        for (CharmTier tier : CharmTier.values()) {
            if (current == tier.speed()) {
                return CharmTier.CREATIVE_SPEED;
            }
        }
        return current;
    }

    private static Optional<SlotResult> wornCharm(Player player) {
        return CuriosApi.getCuriosInventory(player)
                .flatMap(curios -> curios.findFirstCurio(stack -> stack.getItem() instanceof FlightCharmItem));
    }
}
