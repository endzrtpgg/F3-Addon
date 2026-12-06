package de.endzrtpgg.f3addon;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.InputConstants;
import org.lwjgl.glfw.GLFW;

public final class F3AddonClient implements ClientModInitializer {
    public static boolean enabled = true;
    public static KeyMapping toggleKey;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(
                ResourceLocation.fromNamespaceAndPath("f3addon", "general")
        );
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.f3addon.toggle",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_O,
                category
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.consumeClick()) {
                enabled = !enabled;
            }
        });
    }
}
