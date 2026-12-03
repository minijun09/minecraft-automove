package com.emonadeo.automove;

import io.github.prospector.modmenu.api.ModMenuApi;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.resource.language.I18n;

import java.util.function.Function;

public class AutoMoveModMenu implements ModMenuApi {
    @Override
    public String getModId() {
        return AutoMove.MODID;
    }

    @Override
    public Function<Screen, ? extends Screen> getConfigScreenFactory() {
        return this::create;
    }

    public Screen create(Screen screen) {
        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(screen)
                .setTitle("title." + AutoMove.MODID + ".config");

        ConfigEntryBuilder entryBuilder = builder.entryBuilder();
        ConfigCategory general = builder.getOrCreateCategory("config." + AutoMove.MODID + ".general");
        general.addEntry(entryBuilder
                .startBooleanToggle("config.automove.alwaysSprint", AutoMove.configSprint)
                .setDefaultValue(false)
                .setTooltip(I18n.translate("config.automove.alwaysSprint.description"))
                .setSaveConsumer(value -> AutoMove.configSprint = value)
                .build());

        general.addEntry(entryBuilder
                .startBooleanToggle("config.automove.persistAutoMove", AutoMove.configPersistAutoMove)
                .setDefaultValue(false)
                .setTooltip(I18n.translate("config.automove.persistAutoMove.description"))
                .setSaveConsumer(value -> AutoMove.configPersistAutoMove = value)
                .build());

        general.addEntry(entryBuilder
                .startBooleanToggle("config.automove.showMessage", AutoMove.configShowMessage)
                .setDefaultValue(true)
                .setTooltip(I18n.translate("config.automove.showMessage.description"))
                .setSaveConsumer(value -> AutoMove.configShowMessage = value)
                .build());

        general.addEntry(entryBuilder
                .startBooleanToggle("options.autoJump", AutoMove.configAutoJump)
                .setDefaultValue(true)
                .setTooltip(I18n.translate("config.automove.autoJump.description"))
                .setSaveConsumer(value -> AutoMove.configAutoJump = value)
                .build());

        return builder.setSavingRunnable(() -> {
            AutoMove.saveConfig(AutoMove.CFG_FILE);
            AutoMove.loadConfig(AutoMove.CFG_FILE);
        }).build();
    }
}
