package de.endzrtpgg.f3addon;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.glfw.GLFW;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class F3AddonClient implements ClientModInitializer {
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("f3addon.properties");

    // Defaults: the compact overlay and FPS counter are enabled on first launch.
    public static boolean enabled = true;
    public static boolean showFps = true;
    public static boolean showEntities = true;
    public static boolean showLookingAtBlock = true;
    public static boolean showPieChart = true;
    public static KeyMapping toggleKey;

    @Override
    public void onInitializeClient() {
        loadConfig();

        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("f3addon", "general")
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
                saveConfig();
            }
        });
    }

    public static void loadConfig() {
        Properties properties = new Properties();
        if (Files.exists(CONFIG_PATH)) {
            try (InputStream input = Files.newInputStream(CONFIG_PATH)) {
                properties.load(input);
                enabled = Boolean.parseBoolean(properties.getProperty("enabled", "true"));
                showFps = Boolean.parseBoolean(properties.getProperty("showFps", "true"));
                showEntities = Boolean.parseBoolean(properties.getProperty("showEntities", "true"));
                showLookingAtBlock = Boolean.parseBoolean(properties.getProperty("showLookingAtBlock", "true"));
                showPieChart = Boolean.parseBoolean(properties.getProperty("showPieChart", "true"));
            } catch (IOException exception) {
                System.err.println("[F3 Addon] Could not load config: " + exception.getMessage());
            }
        } else {
            saveConfig();
        }
    }

    public static void saveConfig() {
        Properties properties = new Properties();
        properties.setProperty("enabled", Boolean.toString(enabled));
        properties.setProperty("showFps", Boolean.toString(showFps));
        properties.setProperty("showEntities", Boolean.toString(showEntities));
        properties.setProperty("showLookingAtBlock", Boolean.toString(showLookingAtBlock));
        properties.setProperty("showPieChart", Boolean.toString(showPieChart));
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (OutputStream output = Files.newOutputStream(CONFIG_PATH)) {
                properties.store(output, "F3 Addon settings");
            }
        } catch (IOException exception) {
            System.err.println("[F3 Addon] Could not save config: " + exception.getMessage());
        }
    }
}
