package com.emonadeo.automove;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class AutoMoveModMenu implements ModMenuApi, ConfigScreenFactory<Screen> {

	@Override
	public ConfigScreenFactory<Screen> getModConfigScreenFactory() {
		return this;
	}

	@Override
	public Screen create(Screen screen) {
		ConfigBuilder builder = ConfigBuilder.create()
				.setParentScreen(screen)
				.setTitle(Component.translatable("title." + AutoMoveMod.MODID + ".config"));

		ConfigEntryBuilder entryBuilder = builder.entryBuilder();
		ConfigCategory general = builder
				.getOrCreateCategory(Component.translatable("config." + AutoMoveMod.MODID + ".general"));

		// Always Sprint
		general.addEntry(entryBuilder
				.startBooleanToggle(
						Component.translatable("config." + AutoMoveMod.MODID + ".alwaysSprint"),
						AutoMoveMod.alwaysSprint)
				.setDefaultValue(false)
				.setTooltip(Component.translatable("config." + AutoMoveMod.MODID + ".alwaysSprint.description"))
				.setSaveConsumer((value) -> AutoMoveMod.alwaysSprint = value)
				.build());

		// Persist AutoMove
		general.addEntry(entryBuilder
				.startBooleanToggle(
						Component.translatable("config." + AutoMoveMod.MODID + ".persistAutoMove"),
						AutoMoveMod.persistAutoMove)
				.setDefaultValue(false)
				.setTooltip(Component.translatable("config." + AutoMoveMod.MODID + ".persistAutoMove.description"))
				.setSaveConsumer((value) -> AutoMoveMod.persistAutoMove = value)
				.build());

		// Show Message
		general.addEntry(entryBuilder
				.startBooleanToggle(
						Component.translatable("config." + AutoMoveMod.MODID + ".showMessage"),
						AutoMoveMod.showMessage)
				.setDefaultValue(true)
				.setTooltip(Component.translatable("config." + AutoMoveMod.MODID + ".showMessage.description"))
				.setSaveConsumer((value) -> AutoMoveMod.showMessage = value)
				.build());

		// Toggle Auto-Jump
		general.addEntry(entryBuilder
				.startBooleanToggle(Component.translatable("options.autoJump"), AutoMoveMod.toggleAutoJump)
				.setDefaultValue(true)
				.setTooltip(Component.translatable("config." + AutoMoveMod.MODID + ".autoJump.description"))
				.setSaveConsumer((value) -> AutoMoveMod.toggleAutoJump = value)
				.build());

		return builder.setSavingRunnable(() -> {
			AutoMoveMod.saveConfig(AutoMoveMod.CFG_FILE);
			AutoMoveMod.loadConfig(AutoMoveMod.CFG_FILE);
		}).build();
	}
}
