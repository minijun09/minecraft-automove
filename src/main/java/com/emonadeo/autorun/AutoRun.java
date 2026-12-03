package com.emonadeo.autorun;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.EnumSet;
import java.util.Properties;
import java.util.Set;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import net.minecraft.client.options.KeyBinding;
import net.fabricmc.fabric.api.client.keybinding.FabricKeyBinding;
import net.fabricmc.fabric.api.client.keybinding.KeyBindingRegistry;
import net.fabricmc.fabric.api.event.client.ClientTickCallback;
import net.minecraft.util.Identifier;
import net.minecraft.text.TranslatableText;

public class AutoRun implements ClientModInitializer {
    public static final String MODID = "autorun";
    public static final File CFG_FILE = new File(FabricLoader.getInstance().getConfigDirectory(), "autorun.properties");

    public static boolean configSprint = false;
    public static boolean configPersistAutoRun = false;
    public static boolean configShowMessage = true;
    public static boolean configAutoJump = true;

    private static FabricKeyBinding keyBinding;
    private static final Set<MovementDirection> toggled = EnumSet.noneOf(MovementDirection.class);
    private static boolean activating;
    private static boolean sprintAtActivation;
    private static boolean originalAutoJumpSetting;
    private static boolean autoJumpOverridden;
    private static Object previousWorld;
    private static Object previousPlayer;

    @Override
    public void onInitializeClient() {
        loadConfig(CFG_FILE);
        saveConfig(CFG_FILE);
        AutoRun.keyBinding = FabricKeyBinding.Builder.create(
                new Identifier(AutoRun.MODID, "toggle"),
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_V, // Default to 'v'
                "key.categories.movement" // Append movement category
        ).build();
        KeyBindingRegistry.INSTANCE.register(keyBinding);
        ClientTickCallback.EVENT.register(AutoRun::tick);
    }

    private static void tick(MinecraftClient client) {
        // Works on legacy Fabric versions that predate entity-unload callbacks.
        if (previousWorld != client.world || previousPlayer != client.player) {
            if (!configPersistAutoRun && !toggled.isEmpty()) {
                deactivateAutoRun(client);
            }
            previousWorld = client.world;
            previousPlayer = client.player;
            activating = false;
        }

        while (keyBinding.wasPressed()) {
            if (client.world == null || client.player == null) {
                continue;
            }
            if (toggled.isEmpty()) {
                activateAutoRun(client);
            } else {
                deactivateAutoRun(client);
            }
        }
        if (client.world == null || client.player == null || toggled.isEmpty()) {
            return;
        }

        // Wait for the activation inputs to be released, rather than an arbitrary delay.
        if (activating) {
            activating = toggled.stream().anyMatch(dir -> dir.getKeyBinding(client).isPressed());
            return;
        }
        for (MovementDirection dir : toggled) {
            if (dir.getTerminators(client).stream().anyMatch(KeyBinding::isPressed)) {
                deactivateAutoRun(client);
                return;
            }
        }
    }

    private static void activateAutoRun(MinecraftClient client) {
        for (MovementDirection dir : MovementDirection.values()) {
            if (dir.getKeyBinding(client).isPressed()) {
                toggled.add(dir);
            }
        }
        if (toggled.isEmpty()) {
            toggled.add(MovementDirection.FORWARD);
        }
        activating = true;
        sprintAtActivation = client.player.isSprinting();
        if (configAutoJump) {
            originalAutoJumpSetting = client.options.autoJump;
            autoJumpOverridden = true;
            client.options.autoJump = true;
        }
        showMessage(client, "commands.autorun.enable");
    }

    private static void deactivateAutoRun(MinecraftClient client) {
        boolean wasActive = !toggled.isEmpty();
        toggled.clear();
        activating = false;
        sprintAtActivation = false;
        if (autoJumpOverridden) {
            client.options.autoJump = originalAutoJumpSetting;
            autoJumpOverridden = false;
        }
        if (wasActive) {
            showMessage(client, "commands.autorun.disable");
        }
    }

    private static void showMessage(MinecraftClient client, String key) {
        if (configShowMessage && client.player != null) {
            client.inGameHud.setOverlayMessage(new TranslatableText(key), false);
        }
    }

    public static boolean shouldSprint() {
        return !toggled.isEmpty() && (configSprint || sprintAtActivation);
    }

    public static Set<MovementDirection> getToggled() {
        return toggled;
    }

    public static void loadConfig(File file) {
        Properties cfg = new Properties();
        if (file.exists()) {
            try (FileInputStream input = new FileInputStream(file)) {
                cfg.load(input);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        configSprint = Boolean.parseBoolean(cfg.getProperty("alwaysSprint", "false"));
        configPersistAutoRun = Boolean.parseBoolean(cfg.getProperty("persistAutoRun",
                cfg.getProperty("togglePersistAutoRun", "false")));
        configShowMessage = Boolean.parseBoolean(cfg.getProperty("showMessage", "true"));
        configAutoJump = Boolean.parseBoolean(cfg.getProperty("autoJump",
                cfg.getProperty("toggleAutoJump", "true")));
    }

    public static void saveConfig(File file) {
        Properties cfg = new Properties();
        cfg.setProperty("alwaysSprint", Boolean.toString(configSprint));
        cfg.setProperty("persistAutoRun", Boolean.toString(configPersistAutoRun));
        cfg.setProperty("showMessage", Boolean.toString(configShowMessage));
        cfg.setProperty("autoJump", Boolean.toString(configAutoJump));
        try (FileOutputStream output = new FileOutputStream(file)) {
            cfg.store(output, "Auto-Run configuration");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
