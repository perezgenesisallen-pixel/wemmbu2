package com.wemmbudweller.entity;

/** Everything the shared client model needs to animate either entity type. */
public interface DwellerAnimatable {
    DwellerState getDwellerState();

    /** Flail attack tick, or -1 when not attacking. */
    int getAttackTick();

    int getTwitchTicks();

    int getGlitchTicks();

    boolean isHuntingMode();
}
