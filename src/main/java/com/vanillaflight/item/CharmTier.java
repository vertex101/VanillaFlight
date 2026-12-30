package com.vanillaflight.item;

/** The charms, slowest first. */
public enum CharmTier {
    COPPER("copper", 40),
    GOLD("gold", 60),
    DIAMOND("diamond", 80),
    NETHERITE("netherite", 100);

    /** How fast players fly in creative mode. */
    public static final float CREATIVE_SPEED = 0.05F;

    private final String id;
    private final int percent;

    CharmTier(String id, int percent) {
        this.id = id;
        this.percent = percent;
    }

    public String id() {
        return id;
    }

    /** Flight speed compared to creative mode. */
    public int percent() {
        return percent;
    }

    public float speed() {
        return CREATIVE_SPEED * percent / 100;
    }
}
