package com.emonadeo.automove;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

import org.lwjgl.glfw.GLFW;

import com.mojang.blaze3d.platform.InputConstants;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientEntityEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Input;

public class AutoMoveMod implements ClientModInitializer {

	public static final String MODID = "automove";
	public static final File CFG_FILE = new File(FabricLoader.getInstance().getConfigDir().toFile(),
			"automove.properties");

	public static boolean alwaysSprint = false;
	public static boolean persistAutoMove = false;
	public static boolean showMessage = true;
	public static boolean toggleAutoJump = true;

	public static boolean forward = false;
	public static boolean backward = false;
	public static boolean left = false;
	public static boolean right = false;
	public static boolean sprint = false;

	private static boolean activating = false;
	private static boolean originalAutoJumpSetting = false;

	private static KeyMapping keyBinding;

	@Override
	public void onInitializeClient() {
		loadConfig(CFG_FILE);
		// Re-save so that new properties will appear in old config files
		saveConfig(CFG_FILE);

		keyBinding = KeyBindingHelper.registerKeyBinding(new KeyMapping(
				"key.automove.toggle",
				InputConstants.Type.KEYSYM,
				GLFW.GLFW_KEY_V, // Default to 'v'
				"key.categories.movement" // Append movement category
		));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (keyBinding.consumeClick()) {
				if (client.level == null || client.player == null) {
					continue;
				}
				if (forward || backward || left || right) {
					disableAutoMove(client);
				} else {
					enableAutoMove(client);
					activating = true;
				}
			}
		});

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (activating) {
				if ((forward && !client.options.keyUp.isDown())
						|| (backward && !client.options.keyDown.isDown())
						|| (left && !client.options.keyLeft.isDown())
						|| (right && !client.options.keyRight.isDown())) {
					activating = false;
				}
				return;
			}

			if ((forward || backward) && (client.options.keyUp.isDown() || client.options.keyDown.isDown())) {
				disableAutoMove(client);
			}
			if ((left || right) && (client.options.keyLeft.isDown() || client.options.keyRight.isDown())) {
				disableAutoMove(client);
			}
		});

		ClientEntityEvents.ENTITY_UNLOAD.register((entity, clientWorld) -> {
			if (entity instanceof LocalPlayer && !persistAutoMove) {
				disableAutoMove(Minecraft.getInstance());
			}
		});
	}

	private static void enableAutoMove(Minecraft client) {
		if (showMessage) {
			client.player.displayClientMessage(Component.translatable("commands.automove.enable"), true);
		}

		if (toggleAutoJump) {
			originalAutoJumpSetting = client.options.autoJump().get();
			client.options.autoJump().set(true);
			client.options.broadcastOptions();
		}

		if (client.player.isSprinting() || alwaysSprint) {
			sprint = true;
		}
		Input input = client.player.input.keyPresses;
		if (!input.forward() && !input.backward() && !input.left() && !input.right()) {
			// AutoMove forward if no movement key is pressed
			forward = true;
			return;
		}
		// At least 1 movement key is pressed
		if (input.forward()) {
			forward = true;
		}
		if (input.backward()) {
			backward = true;
		}
		if (input.left()) {
			left = true;
		}
		if (input.right()) {
			right = true;
		}
	}

	private static void disableAutoMove(Minecraft client) {
		if (!(forward || backward || left || right)) {
			return;
		}
		activating = false;
		if (showMessage && client.player != null) {
			client.player.displayClientMessage(Component.translatable("commands.automove.disable"), true);
		}

		forward = false;
		backward = false;
		left = false;
		right = false;
		sprint = false;

		// Restore Auto-Jump
		if (toggleAutoJump) {
			client.options.autoJump().set(originalAutoJumpSetting);
			client.options.broadcastOptions();
		}
	}

	public static void loadConfig(File file) {
        Properties cfg = new Properties();
        File source = file;
        if (!source.exists() && file.equals(CFG_FILE)) {
            File legacy = new File(file.getParentFile(), "autorun.properties");
            if (legacy.exists()) {
                source = legacy;
            }
        }
        if (source.exists()) {
            try (FileInputStream input = new FileInputStream(source)) {
                cfg.load(input);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        alwaysSprint = Boolean.parseBoolean(cfg.getProperty("alwaysSprint", "false"));
        persistAutoMove = Boolean.parseBoolean(cfg.getProperty("persistAutoMove",
                cfg.getProperty("persistAutoRun", cfg.getProperty("togglePersistAutoRun", "false"))));
        showMessage = Boolean.parseBoolean(cfg.getProperty("showMessage", "true"));
        toggleAutoJump = Boolean.parseBoolean(cfg.getProperty("autoJump", cfg.getProperty("toggleAutoJump", "true")));
    }

	public static void saveConfig(File file) {
        Properties cfg = new Properties();
        cfg.setProperty("alwaysSprint", Boolean.toString(alwaysSprint));
        cfg.setProperty("persistAutoMove", Boolean.toString(persistAutoMove));
        cfg.setProperty("showMessage", Boolean.toString(showMessage));
        cfg.setProperty("autoJump", Boolean.toString(toggleAutoJump));
        try (FileOutputStream output = new FileOutputStream(file)) {
            cfg.store(output, "AutoMove configuration");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
