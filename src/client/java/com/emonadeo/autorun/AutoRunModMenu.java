package com.emonadeo.autorun;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class AutoRunModMenu implements ModMenuApi, ConfigScreenFactory<Screen> {
    @Override
    public ConfigScreenFactory<Screen> getModConfigScreenFactory() {
        return this;
    }

    @Override
    public Screen create(Screen screen) {
        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(screen)
                .setTitle(Text.translatable("title." + AutoRunMod.MODID + ".config"));

        ConfigEntryBuilder entryBuilder = builder.entryBuilder();
        ConfigCategory general = builder.getOrCreateCategory(Text.translatable("config." + AutoRunMod.MODID + ".general"));

        general.addEntry(entryBuilder
                .startBooleanToggle(Text.translatable("config.autorun.alwaysSprint"), AutoRunMod.configSprint)
                .setDefaultValue(false)
                .setTooltip(Text.translatable("config.autorun.alwaysSprint.description"))
                .setSaveConsumer(value -> AutoRunMod.configSprint = value)
                .build());

        general.addEntry(entryBuilder
                .startBooleanToggle(Text.translatable("config.autorun.persistAutoRun"), AutoRunMod.configPersistAutoRun)
                .setDefaultValue(false)
                .setTooltip(Text.translatable("config.autorun.persistAutoRun.description"))
                .setSaveConsumer(value -> AutoRunMod.configPersistAutoRun = value)
                .build());

        general.addEntry(entryBuilder
                .startBooleanToggle(Text.translatable("config.autorun.showMessage"), AutoRunMod.configShowMessage)
                .setDefaultValue(true)
                .setTooltip(Text.translatable("config.autorun.showMessage.description"))
                .setSaveConsumer(value -> AutoRunMod.configShowMessage = value)
                .build());

        general.addEntry(entryBuilder
                .startBooleanToggle(Text.translatable("options.autoJump"), AutoRunMod.configAutoJump)
                .setDefaultValue(true)
                .setTooltip(Text.translatable("config.autorun.autoJump.description"))
                .setSaveConsumer(value -> AutoRunMod.configAutoJump = value)
                .build());

        return builder.setSavingRunnable(() -> {
            AutoRunMod.saveConfig(AutoRunMod.CFG_FILE);
            AutoRunMod.loadConfig(AutoRunMod.CFG_FILE);
        }).build();
    }
}
