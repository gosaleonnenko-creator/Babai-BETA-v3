package ru.babayka.registry;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import ru.babayka.BabaykaMod;

public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, BabaykaMod.MOD_ID);

    public static final RegistryObject<SoundEvent> AMBIENT = register("ambient");
    public static final RegistryObject<SoundEvent> WHISPER = register("whisper");
    public static final RegistryObject<SoundEvent> RUSTLE = register("rustle");
    public static final RegistryObject<SoundEvent> CHASE_SCREAM = register("chase_scream");
    public static final RegistryObject<SoundEvent> HOVER = register("ui_hover");
    public static final RegistryObject<SoundEvent> CLICK = register("ui_click");

    private static RegistryObject<SoundEvent> register(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(
                new ResourceLocation(BabaykaMod.MOD_ID, name)));
    }

    private ModSounds() {}
}
