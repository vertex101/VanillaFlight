package com.vanillaflight.registry;

import com.mojang.serialization.Codec;
import com.vanillaflight.VanillaFlight;
import java.util.function.Supplier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ModAttachments {
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, VanillaFlight.MOD_ID);

    /** The flight speed a charm gave the player. The game saves the speed, so this has to be saved to know what to undo. */
    public static final Supplier<AttachmentType<Float>> CHARM_SPEED = ATTACHMENTS.register("charm_speed",
            () -> AttachmentType.builder(() -> 0F).serialize(Codec.FLOAT.fieldOf("speed")).build());

    private ModAttachments() {}

    public static void register(IEventBus modEventBus) {
        ATTACHMENTS.register(modEventBus);
    }
}
