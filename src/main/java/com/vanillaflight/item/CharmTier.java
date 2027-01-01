package com.vanillaflight.item;

/** The charms, slowest first. */
public enum CharmTier {
    COPPER("copper", 40),
    GOLD("gold", 60),
    DIAMOND("diamond", 80),
    NETHERITE("netherite", 100);

    private final String id;
    private final int defaultPercent;

    CharmTier(String id, int defaultPercent) {
        this.id = id;
        this.defaultPercent = defaultPercent;
    }

    public String id() {
        return id;
    }

    /** Flight speed compared to creative mode, unless changed in the config. */
    public int defaultPercent() {
        return defaultPercent;
    }
}
