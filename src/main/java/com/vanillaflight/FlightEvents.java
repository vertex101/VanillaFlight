package com.vanillaflight;

import com.vanillaflight.item.CharmTier;
import com.vanillaflight.item.FlightCharmItem;
import com.vanillaflight.registry.ModAttachments;
import java.util.Optional;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import top.theillusivec4.curios.api.CuriosApi;

@EventBusSubscriber(modid = VanillaFlight.MOD_ID)
public final class FlightEvents {
    /** How fast players fly in creative mode. */
    public static final float CREATIVE_SPEED = 0.05F;

    private static final AttributeModifier FLIGHT = new AttributeModifier(
            Identifier.fromNamespaceAndPath(VanillaFlight.MOD_ID, "flight"), 1, AttributeModifier.Operation.ADD_VALUE);

    private FlightEvents() {}

    /** The game stops players who may not fly later in the same tick, so players who left in mid-air keep flying when they come back. */
    @SubscribeEvent
    static void tick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            Optional<CharmTier> charm = Config.canFlyIn(player.level().dimension()) ? wornCharm(player) : Optional.empty();
            updateFlight(player, charm.isPresent());
            // Creative and spectator mode keep their own speed.
            updateSpeed(player, player.isCreative() || player.isSpectator() ? Optional.empty() : charm);
        }
    }

    private static void updateFlight(ServerPlayer player, boolean fly) {
        AttributeInstance attribute = player.getAttribute(NeoForgeMod.CREATIVE_FLIGHT);
        if (attribute == null || attribute.hasModifier(FLIGHT.id()) == fly) {
            return;
        }
        if (fly) {
            attribute.addTransientModifier(FLIGHT);
        } else {
            attribute.removeModifier(FLIGHT.id());
        }
    }

    private static void updateSpeed(ServerPlayer player, Optional<CharmTier> charm) {
        float current = player.getAbilities().getFlyingSpeed();
        float wanted = current;
        if (charm.isPresent()) {
            wanted = speed(charm.get());
            if (player.getData(ModAttachments.CHARM_SPEED) != wanted) {
                player.setData(ModAttachments.CHARM_SPEED, wanted);
            }
        } else if (player.hasData(ModAttachments.CHARM_SPEED)) {
            // Only undo the charm's speed, not one that another mod set since.
            if (current == player.getData(ModAttachments.CHARM_SPEED)) {
                wanted = CREATIVE_SPEED;
            }
            player.removeData(ModAttachments.CHARM_SPEED);
        }
        if (current != wanted) {
            player.getAbilities().setFlyingSpeed(wanted);
            player.onUpdateAbilities();
        }
    }

    public static float speed(CharmTier tier) {
        return CREATIVE_SPEED * Config.percent(tier) / 100;
    }

    private static Optional<CharmTier> wornCharm(ServerPlayer player) {
        return CuriosApi.getCuriosInventory(player)
                .flatMap(curios -> curios.findFirstCurio(stack -> stack.getItem() instanceof FlightCharmItem))
                .map(worn -> ((FlightCharmItem) worn.stack().getItem()).tier());
    }
}
