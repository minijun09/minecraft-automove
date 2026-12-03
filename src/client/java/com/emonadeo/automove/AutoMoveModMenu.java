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
                .setTitle(Text.translatable("title." + AutoMoveMod.MODID + ".config"));

        ConfigEntryBuilder entryBuilder = builder.entryBuilder();
        ConfigCategory general = builder.getOrCreateCategory(Text.translatable("config." + AutoMoveMod.MODID + ".general"));

        general.addEntry(entryBuilder
                .startBooleanToggle(Text.translatable("config.automove.alwaysSprint"), AutoMoveMod.configSprint)
                .setDefaultValue(false)
                .setTooltip(Text.translatable("config.automove.alwaysSprint.description"))
                .setSaveConsumer(value -> AutoMoveMod.configSprint = value)
                .build());

        general.addEntry(entryBuilder
                .startBooleanToggle(Text.translatable("config.automove.persistAutoMove"), AutoMoveMod.configPersistAutoMove)
                .setDefaultValue(false)
                .setTooltip(Text.translatable("config.automove.persistAutoMove.description"))
                .setSaveConsumer(value -> AutoMoveMod.configPersistAutoMove = value)
                .build());

        general.addEntry(entryBuilder
                .startBooleanToggle(Text.translatable("config.automove.showMessage"), AutoMoveMod.configShowMessage)
                .setDefaultValue(true)
                .setTooltip(Text.translatable("config.automove.showMessage.description"))
                .setSaveConsumer(value -> AutoMoveMod.configShowMessage = value)
                .build());

        general.addEntry(entryBuilder
                .startBooleanToggle(Text.translatable("options.autoJump"), AutoMoveMod.configAutoJump)
                .setDefaultValue(true)
                .setTooltip(Text.translatable("config.automove.autoJump.description"))
                .setSaveConsumer(value -> AutoMoveMod.configAutoJump = value)
                .build());

        return builder.setSavingRunnable(() -> {
            AutoMoveMod.saveConfig(AutoMoveMod.CFG_FILE);
            AutoMoveMod.loadConfig(AutoMoveMod.CFG_FILE);
        }).build();
    }
}
