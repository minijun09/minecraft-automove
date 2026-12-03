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
                .setTitle(Text.translatable("title." + AutoRun.MODID + ".config"));

        ConfigEntryBuilder entryBuilder = builder.entryBuilder();
        ConfigCategory general = builder.getOrCreateCategory(Text.translatable("config." + AutoRun.MODID + ".general"));

        general.addEntry(entryBuilder
                .startBooleanToggle(Text.translatable("config.autorun.alwaysSprint"), AutoRun.configSprint)
                .setDefaultValue(false)
                .setTooltip(Text.translatable("config.autorun.alwaysSprint.description"))
                .setSaveConsumer(value -> AutoRun.configSprint = value)
                .build());

        general.addEntry(entryBuilder
                .startBooleanToggle(Text.translatable("config.autorun.persistAutoRun"), AutoRun.configPersistAutoRun)
                .setDefaultValue(false)
                .setTooltip(Text.translatable("config.autorun.persistAutoRun.description"))
                .setSaveConsumer(value -> AutoRun.configPersistAutoRun = value)
                .build());

        general.addEntry(entryBuilder
                .startBooleanToggle(Text.translatable("config.autorun.showMessage"), AutoRun.configShowMessage)
                .setDefaultValue(true)
                .setTooltip(Text.translatable("config.autorun.showMessage.description"))
                .setSaveConsumer(value -> AutoRun.configShowMessage = value)
                .build());

        general.addEntry(entryBuilder
                .startBooleanToggle(Text.translatable("options.autoJump"), AutoRun.configAutoJump)
                .setDefaultValue(true)
                .setTooltip(Text.translatable("config.autorun.autoJump.description"))
                .setSaveConsumer(value -> AutoRun.configAutoJump = value)
                .build());

        return builder.setSavingRunnable(() -> {
            AutoRun.saveConfig(AutoRun.CFG_FILE);
            AutoRun.loadConfig(AutoRun.CFG_FILE);
        }).build();
    }
}
