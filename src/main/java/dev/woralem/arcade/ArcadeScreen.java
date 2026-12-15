package dev.woralem.arcade;

import dev.aetherui.client.render.GpuCanvas;
import dev.aetherui.client.render.UiWindow;
import dev.aetherui.client.ui.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import org.trivait.minigamesmod.MinigamesMod;
import org.trivait.minigamesmod.api.MinigameDefinition;
import org.trivait.minigamesmod.api.MinigameRegistry;
import org.trivait.minigamesmod.config.MinigameLayoutConfig;
import org.trivait.minigamesmod.gui.LeaderboardScreen;
import org.trivait.minigamesmod.gui.MinigameListScreen;
import org.trivait.minigamesmod.leaderboard.SheetsApi;
import org.trivait.minigamesmod.minigame.minesweeper.screen.SelectLeaderboardScreen;

import java.util.List;
import java.util.function.Consumer;

import static com.mojang.blaze3d.platform.InputConstants.*;
import static dev.aetherui.client.ui.Ui.*;

public final class ArcadeScreen extends UiScreen {
    static final int INK = 0xff161a1c, TEXT = 0xfff6f7f5, MUTED = 0xffb2b9bc;
    static final int LIME = 0xffc5f582, BUTTON = 0xff303638;
    private static final Theme THEME = new Theme(LIME, 0xff212628, BUTTON, TEXT, MUTED, INK);
    private final boolean ru = Minecraft.getInstance().getLanguageManager().getSelected().startsWith("ru");
    private final List<MinigameDefinition> games = List.copyOf(MinigameLayoutConfig.get().getVisibleList());
    private final Catalog catalog;
    private final State<Integer> selected;
    private final State<Boolean> hasBoard = State.of(false), hasSettings = State.of(false);
    private final Consumer<String> remember;
    private final Screen parent;
    private final Shelf shelf = new Shelf();

    ArcadeScreen(Screen parent, UiWindow window, String recent, Consumer<String> remember) {
        super("Aether Arcade", 856, 552, parent, window);
        this.parent = parent;
        this.remember = remember;
        catalog = new Catalog(games.stream().map(MinigameDefinition::getId).toList(), recent);
        selected = State.of(catalog.selected());
        responsive(624).dragArea(72, 16);
        developerTools(true, ru);
        if (!games.isEmpty()) choose(catalog.selected());
        content(column(header(), games.isEmpty() ? empty() : library())
            .gap(24).padding(24).background(INK, 20).theme(THEME)
            .backdrop((c,b) -> {
                c.outline(b.x(),b.y(),b.w(),b.h(),20,1,0x24ffffff);
                for (int i=0;i<3;i++) for(int k=0;k<3-i;k++)
                    c.circle(b.w()-12-i*4,b.h()-12-k*4,1,0x70ffffff);
            }));
    }

    private String t(String russian, String english) { return ru ? russian : english; }
    private MinigameDefinition current() { return games.get(selected.get()); }
    private Node action(String caption, Runnable run) {
        return button(caption,run).height(40).background(BUTTON,10).font(15,false,TEXT);
    }
    private Node header() {
        return row(canvas((c,b) -> {
                Posters.controller(c,b.x()+20,b.midY());
                c.text(t("Игротека","Arcade"),b.x()+52,b.midY(),26,true,TEXT);
            }).grow(1).height(40),
            action(t("Обычное меню","Classic menu"),this::classic).width(160),
            action("×",this::onClose).font(24,false,TEXT).width(40).tooltip(t("Закрыть","Close")+" (Esc)")
        ).gap(8).height(40);
    }

    private Node empty() {
        return column(spacer(),
            label(t("Все игры скрыты","All games are hidden")).font(24,true,TEXT).height(36),
            label(t("Верните игры через сортировку в обычном меню.","Restore games in the classic menu."))
                .font(16,false,MUTED),spacer()).gap(8).grow(1);
    }

    private Node library() {
        var actions = row(
            action(t("Играть","Play"),this::launch).id("play").grow(1.35f)
                .height(44).background(LIME,10).font(17,true,INK),
            action(t("Рекорды","Scores"),this::scores).id("scores").grow(1).height(44).visibleWhen(hasBoard),
            action(t("Настройки","Settings"),this::settings).id("settings").grow(1).height(44).visibleWhen(hasSettings)
        ).gap(8).height(44);
        var art = canvas((c,b) -> Posters.paint(c,b,current().getId())).grow(1).id("poster");
        var caption = canvas((c,b) -> {
            var game = current();
            textFit(c,game.getDisplayName().getString(),b.x(),b.y()+20,b.w(),32,true,TEXT);
            textFit(c,Posters.description(game.getId(),ru),b.x(),b.y()+56,b.w(),16,false,MUTED);
        }).height(72);
        Node menu = control(shelf).id("games").height(0).grow(1);
        var sidebar = catalog.paged()
            ? column(menu,row(action("<",()->choose(catalog.page(-1))).grow(1),
                    action(">",()->choose(catalog.page(1))).grow(1)).height(36).gap(8)).gap(8)
            : column(menu);
        return row(sidebar.width(224),canvas((c,b) -> c.rect(b.x(),b.y(),1,b.h(),0,0x1affffff)).width(1),
            column(art,caption,actions).gap(20).grow(1)).gap(20).grow(1);
    }

    private static void textFit(GpuCanvas c,String s,float x,float y,float w,float size,boolean bold,int color) {
        float length = GpuCanvas.measure(s,size,bold);
        if (length > w) {
            float scale = Math.max(.8f,w/length);
            size *= scale;
            if (scale * length > w) {
                int end = s.length();
                while (end > 0 && GpuCanvas.measure(s.substring(0,end)+"…",size,bold)>w)
                    end = s.offsetByCodePoints(end,-1);
                s = s.substring(0,end)+"…";
            }
        }
        c.text(s,x,y,size,bold,color);
    }

    private void choose(int index) {
        if (!catalog.select(index)) return;
        selected.set(index);
        var game = games.get(index);
        hasSettings.set(game.getVisibleConfigClass()!=null);
        hasBoard.set(MinigamesMod.CONFIG.leaderboard &&
            (game.getId().equals("minesweeper") || game.getLeaderboard()!=null));
    }
    private void launch() {
        if (games.isEmpty() || minecraft.gui.screen()!=this) return;
        var game = current();
        game.onStart();
        var next = game.createScreen(this);
        remember.accept(game.getId());
        minecraft.gui.setScreen(PlayScreen.present(this,next,game.getDisplayName().getString(),ru));
    }
    private void settings() {
        if (!hasSettings.get()) return;
        Screen next = MinigameRegistry.openVisibleConfig(current(),this);
        if (next!=null) minecraft.gui.setScreen(next);
    }
    private void scores() {
        if (!hasBoard.get() || !MinigamesMod.CONFIG.leaderboard) return;
        if (!SheetsApi.leaderboardsEnabled) {
            toast(t("Рейтинги временно недоступны","Leaderboards unavailable"));
            return;
        }
        var board = current().getLeaderboard();
        if (board!=null) minecraft.gui.setScreen(new LeaderboardScreen(board,this));
        else if (current().getId().equals("minesweeper"))
            minecraft.gui.setScreen(new SelectLeaderboardScreen(this));
    }
    private void classic() {
        minecraft.gui.setScreen(parent instanceof MinigameListScreen ? parent
            : new MinigameListScreen(parent,Math.max(0,catalog.selected()),0));
    }
    @Override public boolean isPauseScreen() { return true; }

    @Override public boolean keyPressed(KeyEvent e) {
        if (!modalOpen() && !games.isEmpty()) {
            int k = e.key();
            if (k==KEY_DOWN || k==KEY_UP || k==KEY_LEFT || k==KEY_RIGHT) {
                choose(catalog.step(k==KEY_UP || k==KEY_LEFT ? -1 : 1));
                focus("games");
                return true;
            }
            if (k>=KEY_1 && k<=KEY_9 && k-KEY_1<catalog.shown()) {
                choose(catalog.first()+k-KEY_1);
                launch();
                return true;
            }
        }
        if (super.keyPressed(e)) return true;
        if (!games.isEmpty() && e.key()==KEY_RETURN) { launch(); return true; }
        return false;
    }

    @Override public boolean mouseClicked(MouseButtonEvent e,boolean doubleClick) {
        shelf.twice = doubleClick;
        return super.mouseClicked(e,doubleClick);
    }

    private final class Shelf implements Control {
        int hovered = -1, down = -1;
        boolean twice;

        float stride(Bounds b) { return Math.min(48,(b.h()+4)/Math.max(1,catalog.shown())); }
        int rowAt(Bounds b,float y) {
            float step = stride(b);
            int row = (int)((y-b.y())/step);
            return row>=0 && row<catalog.shown() && y-b.y()-row*step<step-4 ? row : -1;
        }
        public boolean pointer(Bounds b,float x,float y,boolean inside) {
            int row = inside ? rowAt(b,y) : -1;
            if (hovered==row) return false;
            hovered=row;
            return true;
        }
        public void press(Bounds b,float x,float y) { down=rowAt(b,y); }
        public void click(Bounds b,float x,float y) {
            if (down<0 || rowAt(b,y)!=down) return;
            int i = catalog.first()+down;
            boolean open = twice && selected.get()==i;
            choose(i);
            if (open) launch();
        }
        public void wheel(Bounds b,float x,float y,double delta) {
            if (delta!=0) choose(catalog.step(delta>0 ? -1 : 1));
        }
        public boolean key(int k,boolean shift) {
            if (k!=KEY_RETURN && k!=KEY_SPACE) return false;
            launch();
            return true;
        }
        public void paint(GpuCanvas c,Bounds b,int accent,boolean focused,float hover) {
            for (int i=0;i<catalog.shown();i++) {
                int index=catalog.first()+i;
                boolean active=selected.get()==index;
                float step=stride(b),x=b.x(),y=b.y()+i*step,cy=y+(step-4)/2;
                int ink=active ? LIME : hovered==i ? TEXT : 0xffd5dada;
                if (active || hovered==i)
                    c.rect(x,y,b.w(),step-4,10,active ? 0xff2c382a : BUTTON);
                float k=x+12;
                c.outline(k,cy-11,22,22,5,1,active ? 0x88c5f582 : 0x49ffffff);
                c.center(Integer.toString(i+1),k+11,cy,13,false,active ? LIME : MUTED);
                textFit(c,games.get(index).getDisplayName().getString(),x+48,cy,b.w()-84,17,active,ink);
                if (active) {
                    float r=x+b.w()-20;
                    c.line(r-3,cy-5,r+2,cy,1.8f,LIME);
                    c.line(r+2,cy,r-3,cy+5,1.8f,LIME);
                }
            }
        }
    }
}
