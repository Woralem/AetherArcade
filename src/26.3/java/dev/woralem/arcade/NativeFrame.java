package dev.woralem.arcade;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.state.gui.GuiRenderState;

/** Two games advance simulation in their extract hook. Never submit their old graphics to the screen. */
final class NativeFrame {
    private final GuiRenderState scratch = new GuiRenderState();

    static net.minecraft.client.input.KeyEvent space() {
        return new net.minecraft.client.input.KeyEvent(com.mojang.blaze3d.platform.InputConstants.KEY_SPACE,0,0);
    }

    void advance(Screen game) {
        var mc = Minecraft.getInstance();
        var graphics = new GuiGraphicsExtractor(mc, scratch, -1, -1);
        try {
            game.extractRenderState(graphics, -1, -1, mc.getDeltaTracker().getGameTimeDeltaTicks());
        } finally {
            scratch.reset();
        }
    }
}
