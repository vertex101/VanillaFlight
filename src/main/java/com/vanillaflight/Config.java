package com.vanillaflight;

import com.vanillaflight.item.CharmTier;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.ModConfigSpec;

/** Settings in config/vanillaflight-synced.toml. On a server, the server's file counts. */
public final class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final Map<CharmTier, ModConfigSpec.IntValue> SPEED = new EnumMap<>(CharmTier.class);

    static {
        for (CharmTier tier : CharmTier.values()) {
            SPEED.put(tier, BUILDER
                    .comment("Flight speed of the " + tier.id() + " charm, in percent of creative mode.")
                    .defineInRange(tier.id() + "Speed", tier.defaultPercent(), 5, 500));
        }
    }

    public static final ModConfigSpec.BooleanValue FLY_IN_NETHER = BUILDER
            .comment("Whether charms work in the Nether.")
            .define("flyInNether", true);

    public static final ModConfigSpec.BooleanValue FLY_IN_END = BUILDER
            .comment("Whether charms work in the End.")
            .define("flyInEnd", true);

    static final ModConfigSpec SPEC = BUILDER.build();

    private Config() {}

    /** Also works in the main menu, where the settings are not loaded. */
    public static int percent(CharmTier tier) {
        return SPEC.isLoaded() ? SPEED.get(tier).get() : tier.defaultPercent();
    }

    public static boolean canFlyIn(ResourceKey<Level> dimension) {
        if (dimension == Level.NETHER) {
            return FLY_IN_NETHER.get();
        }
        return dimension != Level.END || FLY_IN_END.get();
    }
}
