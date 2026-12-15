package dev.woralem.arcade;

import dev.aetherui.client.render.UiWindow;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import org.trivait.minigamesmod.gui.MinigameListScreen;

import static com.mojang.blaze3d.platform.InputConstants.KEY_J;

public final class ArcadeClient implements ClientModInitializer {
    private final UiWindow window = new UiWindow(856, 552);
    private String recent = "";

    @Override public void onInitializeClient() {
        ScreenEvents.AFTER_INIT.register((mc, screen, width, height) -> {
            boolean carousel = screen instanceof MinigameListScreen;
            if (!(carousel || screen instanceof TitleScreen || screen instanceof PauseScreen)) return;
            Runnable show = () -> mc.gui.setScreen(new ArcadeScreen(screen, window, recent, id -> recent = id));
            if (carousel && width >= 360 && height >= 200) {
                Screens.getWidgets(screen).add(Button.builder(Component.literal("Aether Arcade  [J]"),
                    b -> show.run()).bounds(6, 5, 108, 20).build());
            }
            ScreenKeyboardEvents.allowKeyPress(screen).register((current, key) -> {
                if (key.key() != KEY_J || key.modifiers() != 0 || mc.gui.overlay() != null ||
                    mc.gui.screen() != current) return true;
                show.run();
                return false;
            });
        });
    }
}
