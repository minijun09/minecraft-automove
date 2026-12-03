package com.emonadeo.automove;

import io.github.prospector.modmenu.api.ConfigScreenFactory;
import io.github.prospector.modmenu.api.ModMenuApi;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.TranslatableText;

public class AutoMoveModMenu implements ModMenuApi, ConfigScreenFactory {
    @Override
    public String getModId() {
        return AutoMove.MODID;
    }

    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return this;
    }

    @Override
    public Screen create(Screen screen) {
        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(screen)
                .setTitle(new TranslatableText("title." + AutoMove.MODID + ".config"));

        ConfigEntryBuilder entryBuilder = builder.entryBuilder();
        ConfigCategory general = builder.getOrCreateCategory(new TranslatableText("config." + AutoMove.MODID + ".general"));
        general.addEntry(entryBuilder
                .startBooleanToggle(new TranslatableText("config.automove.alwaysSprint"), AutoMove.configSprint)
                .setDefaultValue(false)
                .setTooltip(new TranslatableText("config.automove.alwaysSprint.description"))
                .setSaveConsumer(value -> AutoMove.configSprint = value)
                .build());

        general.addEntry(entryBuilder
                .startBooleanToggle(new TranslatableText("config.automove.persistAutoMove"), AutoMove.configPersistAutoMove)
                .setDefaultValue(false)
                .setTooltip(new TranslatableText("config.automove.persistAutoMove.description"))
                .setSaveConsumer(value -> AutoMove.configPersistAutoMove = value)
                .build());

        general.addEntry(entryBuilder
                .startBooleanToggle(new TranslatableText("config.automove.showMessage"), AutoMove.configShowMessage)
                .setDefaultValue(true)
                .setTooltip(new TranslatableText("config.automove.showMessage.description"))
                .setSaveConsumer(value -> AutoMove.configShowMessage = value)
                .build());

        general.addEntry(entryBuilder
                .startBooleanToggle(new TranslatableText("options.autoJump"), AutoMove.configAutoJump)
                .setDefaultValue(true)
                .setTooltip(new TranslatableText("config.automove.autoJump.description"))
                .setSaveConsumer(value -> AutoMove.configAutoJump = value)
                .build());

        return builder.setSavingRunnable(() -> {
            AutoMove.saveConfig(AutoMove.CFG_FILE);
            AutoMove.loadConfig(AutoMove.CFG_FILE);
        }).build();
    }
}
