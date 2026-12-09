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
            super(Component.literal("F3 Addon Configuration"));
            this.parent = parent;
        }

        @Override
        protected void init() {
            int buttonWidth = 240;
            int x = (this.width - buttonWidth) / 2;
            int y = Math.max(12, this.height / 2 - 70);
            int step = 25;

            addToggle(x, y, buttonWidth, "Addon enabled", () -> F3AddonClient.enabled,
                    value -> F3AddonClient.enabled = value);
            addToggle(x, y + step, buttonWidth, "FPS display", () -> F3AddonClient.showFps,
                    value -> F3AddonClient.showFps = value);
            addToggle(x, y + step * 2, buttonWidth, "Entity info", () -> F3AddonClient.showEntities,
                    value -> F3AddonClient.showEntities = value);
            addToggle(x, y + step * 3, buttonWidth, "Looking at block", () -> F3AddonClient.showLookingAtBlock,
                    value -> F3AddonClient.showLookingAtBlock = value);
            addToggle(x, y + step * 4, buttonWidth, "Pie chart (F3 + 1)", () -> F3AddonClient.showPieChart,
                    value -> F3AddonClient.showPieChart = value);

            this.addRenderableWidget(Button.builder(
                    Component.literal("Done"),
                    button -> this.minecraft.setScreen(this.parent)
            ).bounds(x, y + step * 5, buttonWidth, 20).build());
        }

        private void addToggle(int x, int y, int width, String label,
                               java.util.function.BooleanSupplier getter,
                               java.util.function.Consumer<Boolean> setter) {
            this.addRenderableWidget(Button.builder(toggleLabel(label, getter.getAsBoolean()), button -> {
                boolean next = !getter.getAsBoolean();
                setter.accept(next);
                F3AddonClient.saveConfig();
                button.setMessage(toggleLabel(label, next));
            }).bounds(x, y, width, 20).build());
        }

        private static Component toggleLabel(String label, boolean enabled) {
            return Component.literal(label + ": " + (enabled ? "ON" : "OFF"));
        }
    }
}
