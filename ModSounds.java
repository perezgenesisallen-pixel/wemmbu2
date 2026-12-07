package com.wemmbudweller.registry;

import com.wemmbudweller.WemmbuDwellerMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(Registries.SOUND_EVENT, WemmbuDwellerMod.MODID);

    public static final RegistryObject<SoundEvent> AMBIENT = reg("entity.dweller.ambient");
    public static final RegistryObject<SoundEvent> ECHO = reg("entity.dweller.echo");
    public static final RegistryObject<SoundEvent> HURT = reg("entity.dweller.hurt");
    public static final RegistryObject<SoundEvent> DEATH = reg("entity.dweller.death");
    public static final RegistryObject<SoundEvent> STEP = reg("entity.dweller.step");
    public static final RegistryObject<SoundEvent> FLAIL_RATTLE = reg("entity.dweller.flail_rattle");
    public static final RegistryObject<SoundEvent> FLAIL_SWING = reg("entity.dweller.flail_swing");
    public static final RegistryObject<SoundEvent> FLAIL_SLAM = reg("entity.dweller.flail_slam");
    public static final RegistryObject<SoundEvent> TELEPORT = reg("entity.dweller.teleport");
    public static final RegistryObject<SoundEvent> HUNT_START = reg("entity.dweller.hunt_start");
    public static final RegistryObject<SoundEvent> VANISH = reg("entity.dweller.vanish");

    private static RegistryObject<SoundEvent> reg(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(WemmbuDwellerMod.MODID, name)));
    }

    private ModSounds() {}
}
