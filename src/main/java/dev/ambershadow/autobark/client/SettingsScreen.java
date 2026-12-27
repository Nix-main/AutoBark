package dev.ambershadow.autobark.client;

import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class SettingsScreen extends Screen {
    private static final int BUTTON_WIDTH = 150;
    private static final int BUTTON_HEIGHT = 20;

    protected SettingsScreen() {
        super(Component.literal("Autobark Settings"));
    }

    @Override
    protected void init() {
        Config config = AutoBarkClient.config;
        int x = (width - BUTTON_WIDTH) / 2;
        int y = height / 8;

        CycleButton<Boolean> mode = CycleButton
                .booleanBuilder(Component.literal("Bark"), Component.literal("Meow"), config.bark)
                .create(x, y + 40, BUTTON_WIDTH, BUTTON_HEIGHT, Component.literal("Mode"), (button, bark) -> {
                    config.bark = bark;
                    config.save();
                });
        mode.visible = config.enabled;

        addRenderableWidget(CycleButton
                .booleanBuilder(Component.literal("True"), Component.literal("False"), config.enabled)
                .create(x, y, BUTTON_WIDTH, BUTTON_HEIGHT, Component.literal("Enabled"), (button, enabled) -> {
                    config.enabled = enabled;
                    mode.visible = enabled;
                    config.save();
                }));
        addRenderableWidget(mode);
    }
}
