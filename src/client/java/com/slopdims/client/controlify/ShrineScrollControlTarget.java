package com.slopdims.client.controlify;

/**
 * Implemented by the Shrine Scroll ability-selection screen. Keeping this
 * interface separate lets the optional Controlify integration drive the same
 * screen as keyboard and mouse without making the screen depend on Controlify.
 */
public interface ShrineScrollControlTarget {
    void slopdims$previousAbility();

    void slopdims$nextAbility();

    void slopdims$confirmAbility();

    void slopdims$cancelAbility();
}
