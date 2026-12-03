package com.emonadeo.autorun;

import io.github.prospector.modmenu.api.ConfigScreenFactory;
import io.github.prospector.modmenu.api.ModMenuApi;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.TranslatableText;

public class AutoRunModMenu implements ModMenuApi, ConfigScreenFactory {
    @Override
    public String getModId() {
        return AutoRun.MODID;
    }

    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return this;
    }

    @Override
    public Screen create(Screen screen) {
        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(screen)
                .setTitle(new TranslatableText("title." + AutoRun.MODID + ".config"));

        ConfigEntryBuilder entryBuilder = builder.entryBuilder();
        ConfigCategory general = builder.getOrCreateCategory(new TranslatableText("config." + AutoRun.MODID + ".general"));
        general.addEntry(entryBuilder
                .startBooleanToggle(new TranslatableText("config.autorun.alwaysSprint"), AutoRun.configSprint)
                .setDefaultValue(false)
                .setTooltip(new TranslatableText("config.autorun.alwaysSprint.description"))
                .setSaveConsumer(value -> AutoRun.configSprint = value)
                .build());

        general.addEntry(entryBuilder
                .startBooleanToggle(new TranslatableText("config.autorun.persistAutoRun"), AutoRun.configPersistAutoRun)
                .setDefaultValue(false)
                .setTooltip(new TranslatableText("config.autorun.persistAutoRun.description"))
                .setSaveConsumer(value -> AutoRun.configPersistAutoRun = value)
                .build());

        general.addEntry(entryBuilder
                .startBooleanToggle(new TranslatableText("config.autorun.showMessage"), AutoRun.configShowMessage)
                .setDefaultValue(true)
                .setTooltip(new TranslatableText("config.autorun.showMessage.description"))
                .setSaveConsumer(value -> AutoRun.configShowMessage = value)
                .build());

        general.addEntry(entryBuilder
                .startBooleanToggle(new TranslatableText("options.autoJump"), AutoRun.configAutoJump)
                .setDefaultValue(true)
                .setTooltip(new TranslatableText("config.autorun.autoJump.description"))
                .setSaveConsumer(value -> AutoRun.configAutoJump = value)
                .build());

        return builder.setSavingRunnable(() -> {
            AutoRun.saveConfig(AutoRun.CFG_FILE);
            AutoRun.loadConfig(AutoRun.CFG_FILE);
        }).build();
    }
}
