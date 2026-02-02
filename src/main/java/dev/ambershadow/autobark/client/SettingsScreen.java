package dev.ambershadow.autobark.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class SettingsScreen extends Screen {
    protected SettingsScreen() {
        super(Component.literal("Autobark Settings"));
    }

    @Override
    public void init(){

        addRenderableWidget(Button.builder(
                Component.literal(AutoBarkClient.config.enabled ? "Enabled: True" : "Enabled: False"),
                                (bt) -> {
                                    AutoBarkClient.config.enabled = !AutoBarkClient.config.enabled;
                                    bt.setMessage(Component.literal(AutoBarkClient.config.enabled ? "Enabled: True" : "Enabled: False"));
                                    AutoBarkClient.config.save();
                                    Minecraft.getInstance().setScreen(new SettingsScreen());
                                }).bounds(
                        (this.width / 2) - 75, height / 8,150,20
                        )
                        .build());

        if (!AutoBarkClient.config.enabled)
            return;
        addRenderableWidget(Button.builder(
                        Component.literal(AutoBarkClient.config.bark ? "Mode: Bark" : "Mode: Meow"),
                        (bt) -> {
                            AutoBarkClient.config.bark = !AutoBarkClient.config.bark;
                            bt.setMessage(Component.literal(AutoBarkClient.config.bark ? "Mode: Bark" : "Mode: Meow"));
                            AutoBarkClient.config.save();
                            Minecraft.getInstance().setScreen(new SettingsScreen());
                        }).bounds(
                        (this.width / 2) - 75, height / 8 + 40,150,20
                )
                .build());
    }
}