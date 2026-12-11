package com.example.crimsonsorcery.ability;

public enum Ability {
    HEX_BOLT(30, 1.5F),
    TELEKINETIC_WAVE(100, 3.0F),
    FLIGHT(10, 0F),
    CHAOS_BARRIER(400, 4.0F),
    REALITY_WARP(900, 8.0F);

    /** Перезарядка в тиках (20 тиков = 1 секунда). */
    public final int cooldown;
    /** Расход сытости. */
    public final float exhaustion;

    Ability(int cooldown, float exhaustion) {
        this.cooldown = cooldown;
        this.exhaustion = exhaustion;
    }
}
