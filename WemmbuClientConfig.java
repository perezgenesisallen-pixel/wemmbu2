package com.wemmbudweller.config;

import net.minecraftforge.common.ForgeConfigSpec;

/** Client-only visual/accessibility configuration (config/wemmbu_dweller-client.toml). */
public final class WemmbuClientConfig {
    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.BooleanValue SCREEN_EFFECTS;
    public static final ForgeConfigSpec.DoubleValue EFFECT_INTENSITY;
    public static final ForgeConfigSpec.BooleanValue CAMERA_EFFECTS;
    public static final ForgeConfigSpec.BooleanValue FOG_EFFECTS;
    public static final ForgeConfigSpec.BooleanValue SOUND_DISTORTION;
    public static final ForgeConfigSpec.BooleanValue REDUCE_FLASHING;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        SCREEN_EFFECTS = b.comment("Vignette and glitch bars.").define("screenEffects", true);
        EFFECT_INTENSITY = b.comment("Global multiplier for all client effects.").defineInRange("effectIntensity", 1.0D, 0.0D, 1.5D);
        CAMERA_EFFECTS = b.comment("FOV squeeze and camera drift/roll.").define("cameraEffects", true);
        FOG_EFFECTS = b.comment("Close in the fog near the entity.").define("fogEffects", true);
        SOUND_DISTORTION = b.comment("Pitch/volume distortion of world sounds near the entity.").define("soundDistortion", true);
        REDUCE_FLASHING = b.comment("Accessibility: disables glitch bars and camera jitter pulses.").define("reduceFlashing", false);
        SPEC = b.build();
    }

    private WemmbuClientConfig() {}
}
