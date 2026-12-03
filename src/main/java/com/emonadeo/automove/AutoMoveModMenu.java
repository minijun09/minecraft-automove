package com.emonadeo.automove;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class AutoMoveModMenu implements ModMenuApi, ConfigScreenFactory<Screen> {
    @Override
    public ConfigScreenFactory<Screen> getModConfigScreenFactory() {
        return this;
    }

    @Override
    public Screen create(Screen screen) {
        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(screen)
                .setTitle(Text.translatable("title." + AutoMove.MODID + ".config"));

        ConfigEntryBuilder entryBuilder = builder.entryBuilder();
        ConfigCategory general = builder.getOrCreateCategory(Text.translatable("config." + AutoMove.MODID + ".general"));

        general.addEntry(entryBuilder
                .startBooleanToggle(Text.translatable("config.automove.alwaysSprint"), AutoMove.configSprint)
                .setDefaultValue(false)
                .setTooltip(Text.translatable("config.automove.alwaysSprint.description"))
                .setSaveConsumer(value -> AutoMove.configSprint = value)
                .build());

        general.addEntry(entryBuilder
                .startBooleanToggle(Text.translatable("config.automove.persistAutoMove"), AutoMove.configPersistAutoMove)
                .setDefaultValue(false)
                .setTooltip(Text.translatable("config.automove.persistAutoMove.description"))
                .setSaveConsumer(value -> AutoMove.configPersistAutoMove = value)
                .build());

        general.addEntry(entryBuilder
                .startBooleanToggle(Text.translatable("config.automove.showMessage"), AutoMove.configShowMessage)
                .setDefaultValue(true)
                .setTooltip(Text.translatable("config.automove.showMessage.description"))
                .setSaveConsumer(value -> AutoMove.configShowMessage = value)
                .build());

        general.addEntry(entryBuilder
                .startBooleanToggle(Text.translatable("options.autoJump"), AutoMove.configAutoJump)
                .setDefaultValue(true)
                .setTooltip(Text.translatable("config.automove.autoJump.description"))
                .setSaveConsumer(value -> AutoMove.configAutoJump = value)
                .build());

        return builder.setSavingRunnable(() -> {
            AutoMove.saveConfig(AutoMove.CFG_FILE);
            AutoMove.loadConfig(AutoMove.CFG_FILE);
        }).build();
    }
}
