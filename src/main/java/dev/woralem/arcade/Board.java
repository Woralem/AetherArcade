package dev.woralem.arcade;

import dev.aetherui.client.render.GpuCanvas;
import static com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.client.gui.components.AbstractWidget;
import org.trivait.minigamesmod.minigame.bubbleshooter.BubbleShooterScreen;
import org.trivait.minigamesmod.minigame.cookieclicker.CookieClickerScreen;
import org.trivait.minigamesmod.minigame.dino.GoogleDinoScreen;
import org.trivait.minigamesmod.minigame.game2048.Game2048Screen;
import org.trivait.minigamesmod.minigame.minesweeper.MinesweeperScreen;
import org.trivait.minigamesmod.minigame.snake.SnakeScreen;
import org.trivait.minigamesmod.minigame.solitaire.SolitaireScreen;
import org.trivait.minigamesmod.minigame.sudoku.SudokuScreen;
import org.trivait.minigamesmod.minigame.tetris.TetrisScreen;

import static dev.woralem.arcade.ArcadeScreen.*;

/** A presentation and input mapping, never a second copy of the game. */
abstract class Board {
    static final int TEAL = 0xff67d9bd, RED = 0xffff876e, GOLD = 0xffffca71;
    static final int SKY = 0xff92c3ff, PAPER = 0xfffff1d6, PANEL = 0xff22282a;
    static final int W = 600, H = 400; // Stable coordinates for native widgets across window resizes.
    final Screen game;
    final boolean ru;
    float mx, my;
    Board(Screen game, boolean ru) {
        this.game = game;
        this.ru = ru;
    }
    static Board forGame(Screen game, boolean ru) {
        return switch (game) {
            case SnakeScreen g -> new Puzzles.Snake(g,ru);
            case MinesweeperScreen g -> new Puzzles.Mines(g,ru);
            case SudokuScreen g -> new Puzzles.Sudoku(g,ru);
            case Game2048Screen g -> new Puzzles.Tiles(g,ru);
            case GoogleDinoScreen g -> new Motion.Runner(g,ru);
            case BubbleShooterScreen g -> new Motion.Bubbles(g,ru);
            case TetrisScreen g -> new Motion.Blocks(g,ru);
            case SolitaireScreen g -> new Cards(g,ru);
            case CookieClickerScreen g -> new Bakery(g,ru);
            default -> null;
        };
    }
    <T> T get(String key) { return GameAccess.read(game,key); }
    int num(String key) { return get(key); }
    boolean flag(String key) { return get(key); }
    float value(String key) { return get(key); }
    String t(String ruText, String enText) { return ru ? ruText : enText; }
    boolean over(float x,float y,float w,float h) { return mx>=x && my>=y && mx<x+w && my<y+h; }

    abstract void paint(GpuCanvas c);
    void tick() { game.tick(); }
    void advance(float dt) {}
    boolean live() { return false; }
    boolean changesOnTick() { return false; }
    boolean finished() { return false; }
    boolean won() { return false; }
    boolean pausable() { return false; }
    boolean paused() { return false; }
    void pause() {}
    boolean ready() { return false; }
    void restart() { widget(45,20); }
    void press(int button, boolean twice) {}
    void drag() {}
    void release(int button) {}
    void click(double x,double y,int button,boolean twice) {
        game.mouseClicked(event(x,y,button),twice);
    }
    static MouseButtonEvent event(double x,double y,int button) {
        return new MouseButtonEvent(x,y,new MouseButtonInfo(button,0));
    }
    void widget(int x,int y) {
        // Bypass playfield clicks (e.g. jump, shoot) when triggering the mod's existing buttons.
        for (var child : game.children()) {
            if (child instanceof AbstractWidget w && w.getX() <= x && w.getY() <= y && w.getX()+w.getWidth() > x && w.getY()+w.getHeight()>y) {
                w.onClick(event(x,y,MOUSE_BUTTON_LEFT),false);
                return;
            }
        }
    }
    static void fit(GpuCanvas c, String s, float x,float y,float w,float font,boolean bold,int ink) {
        float measured = GpuCanvas.measure(s,font,bold);
        c.text(s,x,y,measured>w ? font*w/measured : font,bold,ink);
    }
    void stats(GpuCanvas c,String key,Object score,String key2,Object extra,String... hints) {
        c.rect(618,82,214,446,15,PANEL);
        c.text(key,638,112,15,false,MUTED);
        fit(c,String.valueOf(score),638,151,176,37,true,LIME);
        c.rect(638,187,174,1,0,0x24ffffff);
        c.text(key2,638,216,15,false,MUTED);
        fit(c,String.valueOf(extra),638,251,176,26,true,TEXT);
        for(int i=0;i<hints.length;i++) {
            float y=500-(hints.length-1-i)*26;
            fit(c,hints[i],638,y,174,i%2==0 ? 16 : 15,i%2==0,i%2==0 ? TEXT : MUTED);
        }
    }
    String score() { return t("Счёт","Score"); }
    void dots(GpuCanvas c,int bg) {
        c.rect(24,82,570,446,15,bg);
        for(int i=0;i<20;i++) for(int j=0;j<15;j++) c.circle(43+i*28,109+j*28,1.5f,0x30ffffff);
    }
}
