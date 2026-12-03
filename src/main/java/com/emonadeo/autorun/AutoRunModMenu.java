package com.emonadeo.autorun;

import io.github.prospector.modmenu.api.ModMenuApi;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.resource.language.I18n;

import java.util.function.Function;

public class AutoRunModMenu implements ModMenuApi {
    @Override
    public String getModId() {
        return AutoRun.MODID;
    }

    @Override
    public Function<Screen, ? extends Screen> getConfigScreenFactory() {
        return this::create;
    }

    public Screen create(Screen screen) {
        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(screen)
                .setTitle("title." + AutoRun.MODID + ".config");

        ConfigEntryBuilder entryBuilder = builder.entryBuilder();
        ConfigCategory general = builder.getOrCreateCategory("config." + AutoRun.MODID + ".general");
        general.addEntry(entryBuilder
                .startBooleanToggle("config.autorun.alwaysSprint", AutoRun.configSprint)
                .setDefaultValue(false)
                .setTooltip(I18n.translate("config.autorun.alwaysSprint.description"))
                .setSaveConsumer(value -> AutoRun.configSprint = value)
                .build());

        general.addEntry(entryBuilder
                .startBooleanToggle("config.autorun.persistAutoRun", AutoRun.configPersistAutoRun)
                .setDefaultValue(false)
                .setTooltip(I18n.translate("config.autorun.persistAutoRun.description"))
                .setSaveConsumer(value -> AutoRun.configPersistAutoRun = value)
                .build());

        general.addEntry(entryBuilder
                .startBooleanToggle("config.autorun.showMessage", AutoRun.configShowMessage)
                .setDefaultValue(true)
                .setTooltip(I18n.translate("config.autorun.showMessage.description"))
                .setSaveConsumer(value -> AutoRun.configShowMessage = value)
                .build());

        general.addEntry(entryBuilder
                .startBooleanToggle("options.autoJump", AutoRun.configAutoJump)
                .setDefaultValue(true)
                .setTooltip(I18n.translate("config.autorun.autoJump.description"))
                .setSaveConsumer(value -> AutoRun.configAutoJump = value)
                .build());

        return builder.setSavingRunnable(() -> {
            AutoRun.saveConfig(AutoRun.CFG_FILE);
            AutoRun.loadConfig(AutoRun.CFG_FILE);
        }).build();
    }
}
