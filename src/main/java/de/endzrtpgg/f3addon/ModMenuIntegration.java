package de.endzrtpgg.f3addon;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

public final class ModMenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return ConfigScreen::new;
    }

    private static final class ConfigScreen extends Screen {
        private final Screen parent;

        private ConfigScreen(Screen parent) {
            super(Component.literal("F3 Addon"));
            this.parent = parent;
        }

        @Override
        protected void init() {
            int buttonWidth = 220;
            int x = (this.width - buttonWidth) / 2;
            int y = this.height / 2 - 34;

            this.addRenderableWidget(Button.builder(
                    enabledLabel(),
                    button -> {
                        F3AddonClient.enabled = !F3AddonClient.enabled;
                        button.setMessage(enabledLabel());
                    }
            ).bounds(x, y, buttonWidth, 20).build());

            this.addRenderableWidget(Button.builder(
                    fpsLabel(),
                    button -> {
                        F3AddonClient.showFps = !F3AddonClient.showFps;
                        button.setMessage(fpsLabel());
                    }
            ).bounds(x, y + 28, buttonWidth, 20).build());

            this.addRenderableWidget(Button.builder(
                    Component.literal("Done"),
                    button -> this.minecraft.setScreen(this.parent)
            ).bounds(x, y + 56, buttonWidth, 20).build());
        }

        private static Component enabledLabel() {
            return Component.literal("Minimal F3: " + (F3AddonClient.enabled ? "ON" : "OFF"));
        }

        private static Component fpsLabel() {
            return Component.literal("Show FPS: " + (F3AddonClient.showFps ? "ON" : "OFF"));
        }
    }
}
