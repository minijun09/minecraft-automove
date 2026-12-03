package com.emonadeo.automove;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Optional;
import java.util.Properties;

import org.lwjgl.glfw.GLFW;

import com.mojang.blaze3d.platform.InputConstants;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientEntityEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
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

	public static boolean configAlwaysSprint = false;
	public static boolean configPersistAutoMove = false;
	public static boolean configShowMessage = true;
	public static boolean configToggleAutoJump = true;

	public static boolean overrideForward = false;
	public static boolean overrideBackward = false;
	public static boolean overrideLeft = false;
	public static boolean overrideRight = false;
	public static boolean overrideSprint = false;

	private static boolean originalAutoJumpSetting = false;

	/**
	 * To avoid immediate deactivation after activation, discard the initial
	 * direction inputs until they are released.
	 * 
	 * When true, ignore directional deactivation inputs
	 */
	private static boolean activating = false;

	private static KeyMapping toggleAutoMoveKey;

	@Override
	public void onInitializeClient() {
		loadConfig(CFG_FILE);
		// Re-save so that new properties will appear in old config files
		saveConfig(CFG_FILE);

		toggleAutoMoveKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.automove.toggle",
				InputConstants.Type.KEYSYM,
				GLFW.GLFW_KEY_V, // Default to 'v'
				KeyMapping.Category.MOVEMENT));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (toggleAutoMoveKey.consumeClick()) {
				if (client.level == null) {
					continue;
				}
				if (isAutoMoveActive()) {
					deactivateAutoMove(client);
				} else {
					activateAutoMove(client);
					activating = true;
				}
			}
		});

		// Deactivate when pressing the same or opposite direction of automatic movement
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (activating) {
				if ((overrideForward && !client.options.keyUp.isDown())
						|| (overrideBackward && !client.options.keyDown.isDown())
						|| (overrideLeft && !client.options.keyLeft.isDown())
						|| (overrideRight && !client.options.keyRight.isDown())) {
					activating = false;
				}
				return;
			}

			if ((overrideForward || overrideBackward)
					&& (client.options.keyUp.isDown() || client.options.keyDown.isDown())) {
				deactivateAutoMove(client);
			}
			if ((overrideLeft || overrideRight)
					&& (client.options.keyLeft.isDown() || client.options.keyRight.isDown())) {
				deactivateAutoMove(client);
			}
		});

		ClientEntityEvents.ENTITY_UNLOAD.register((entity, clientWorld) -> {
			if (!configPersistAutoMove && isAutoMoveActive() && entity instanceof LocalPlayer) {
				deactivateAutoMove(Minecraft.getInstance());
			}
		});
	}

	private static boolean isAutoMoveActive() {
		return overrideForward || overrideBackward || overrideLeft || overrideRight;
	}

	private static void activateAutoMove(Minecraft client) {
		if (configShowMessage) {
			client.player.sendOverlayMessage(Component.translatable("commands.automove.enable"));
		}

		if (configToggleAutoJump) {
			originalAutoJumpSetting = client.options.autoJump().get();
			client.options.autoJump().set(true);
			client.options.broadcastOptions();
		}

		if (client.player.isSprinting() || configAlwaysSprint) {
			overrideSprint = true;
		}
		Input input = client.player.input.keyPresses;
		if (!input.forward() && !input.backward() && !input.left() && !input.right()) {
			// AutoMove forward if no movement key is pressed
			overrideForward = true;
			return;
		}
		// At least 1 movement key is pressed
		if (input.forward()) {
			overrideForward = true;
		}
		if (input.backward()) {
			overrideBackward = true;
		}
		if (input.left()) {
			overrideLeft = true;
		}
		if (input.right()) {
			overrideRight = true;
		}
	}

	private static void deactivateAutoMove(Minecraft client) {
		if (configShowMessage) {
			client.player.sendOverlayMessage(Component.translatable("commands.automove.disable"));
		}

		overrideForward = false;
		overrideBackward = false;
		overrideLeft = false;
		overrideRight = false;
		overrideSprint = false;

		// Restore Auto-Jump
		if (configToggleAutoJump) {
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
        configAlwaysSprint = Boolean.parseBoolean(cfg.getProperty("alwaysSprint", "false"));
        configPersistAutoMove = Boolean.parseBoolean(cfg.getProperty("persistAutoMove",
                cfg.getProperty("persistAutoRun", cfg.getProperty("togglePersistAutoRun", "false"))));
        configShowMessage = Boolean.parseBoolean(cfg.getProperty("showMessage", "true"));
        configToggleAutoJump = Boolean.parseBoolean(cfg.getProperty("autoJump", cfg.getProperty("toggleAutoJump", "true")));
    }

	public static void saveConfig(File file) {
        Properties cfg = new Properties();
        cfg.setProperty("alwaysSprint", Boolean.toString(configAlwaysSprint));
        cfg.setProperty("persistAutoMove", Boolean.toString(configPersistAutoMove));
        cfg.setProperty("showMessage", Boolean.toString(configShowMessage));
        cfg.setProperty("autoJump", Boolean.toString(configToggleAutoJump));
        try (FileOutputStream output = new FileOutputStream(file)) {
            cfg.store(output, "AutoMove configuration");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
