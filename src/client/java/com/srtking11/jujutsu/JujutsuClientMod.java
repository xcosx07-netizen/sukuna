package com.srtking11.jujutsu;

import com.srtking11.jujutsu.network.JujutsuPackets;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class JujutsuClientMod implements ClientModInitializer {
    public static KeyBinding TOGGLE_SUKUNA_KEY;
    public static KeyBinding DOMAIN_KEY;

    @Override
    public void onInitializeClient() {
        TOGGLE_SUKUNA_KEY = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.jujutsu.toggle_sukuna",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_R,
                "category.jujutsu.main"
        ));

        DOMAIN_KEY = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.jujutsu.domain",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_X,
                "category.jujutsu.main"
        ));

        JujutsuPackets.registerClientReceivers();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;
            while (TOGGLE_SUKUNA_KEY.wasPressed()) {
                JujutsuPackets.sendToggleForm();
            }
            while (DOMAIN_KEY.wasPressed()) {
                JujutsuPackets.sendDomain();
            }
        });
    }
}
