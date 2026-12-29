package com.srtking11.jujutsu.sound;

import com.srtking11.jujutsu.JujutsuMod;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

public final class JujutsuSounds {
    public static final Identifier SUKUNA_DOMAIN_JP_ID = Identifier.of(JujutsuMod.MOD_ID, "domain_sukuna_jp");
    public static final SoundEvent SUKUNA_DOMAIN_JP = Registry.register(
            Registries.SOUND_EVENT,
            SUKUNA_DOMAIN_JP_ID,
            SoundEvent.of(SUKUNA_DOMAIN_JP_ID)
    );

    public static final Identifier GOJO_DOMAIN_JP_ID = Identifier.of(JujutsuMod.MOD_ID, "domain_gojo_jp");
    public static final SoundEvent GOJO_DOMAIN_JP = Registry.register(
            Registries.SOUND_EVENT,
            GOJO_DOMAIN_JP_ID,
            SoundEvent.of(GOJO_DOMAIN_JP_ID)
    );

    private JujutsuSounds() {}

    public static void register() {
        // Static registration ensures SoundEvents are registered before items/domains initialize.
    }
}
