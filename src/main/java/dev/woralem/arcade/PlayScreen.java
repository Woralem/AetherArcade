package dev.woralem.arcade;

import dev.aetherui.client.render.*;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.trivait.minigamesmod.minigame.tetris.TetrisScreen;

import static com.mojang.blaze3d.platform.InputConstants.*;
import static dev.woralem.arcade.ArcadeScreen.*;

/** The original screen owns state and input. The visible window and its graphics belong to Aether. */
public final class PlayScreen extends OverlayScreen {
    private final UiBatch batch = new UiBatch(856,552);
    private final Board board;
    private final String title;
    private long revision, lastTime;
    private int hover, focus, pressed;
    private boolean initialized, tracking, stopped, animating;
    private Runnable confirmation;

    static Screen present(Screen parent, Screen game, String name, boolean ru) {
        Board view = Board.forGame(game,ru);
        return view == null ? game : new PlayScreen(parent,view,name);
    }

    private PlayScreen(Screen parent, Board board, String title) {
        super(Component.literal(title),856,552,parent);
        this.title = title;
        this.board = board;
        movable(72,14);
    }
    @Override protected void init() {
        if (!initialized) {
            board.game.init(Board.W,Board.H);
            initialized=true;
        }
        lastTime=System.nanoTime();
        revision++;
    }
    @Override public boolean isPauseScreen() { return board.game.isPauseScreen(); }
    @Override public void tick() {
        if (initialized && confirmation==null) {
            boolean moving=board.changesOnTick();
            board.tick();
            if (moving || board.changesOnTick()) revision++;
        }
    }
    @Override public void onClose() {
        if (stopped) return;
        stopped=true;
        if (board.game instanceof TetrisScreen) super.onClose();
        else board.game.onClose();
    }
    @Override public void removed() {
        if (initialized) board.game.removed();
        batch.close();
        super.removed();
    }
    private void point(double x,double y) {
        float u=(float)localX(x), v=(float)localY(y);
        if (u!=board.mx || v!=board.my) {
            board.mx=u;
            board.my=v;
            revision++;
        }
    }
    private void button(GpuCanvas c,int id,String text,int x,int y,int w,boolean primary) {
        int bg=primary ? LIME : BUTTON;
        if(hover==id) bg=GpuCanvas.mix(bg,0xffffffff,.12f);
        if(pressed==id) bg=GpuCanvas.mix(bg,INK,.15f);
        c.rect(x,y,w,40,10,bg);
        if(focus==id) c.outline(x-3,y-3,w+6,46,13,2,LIME);
        c.center(text,x+w/2f,y+20,16,primary,primary ? INK : TEXT);
    }
    private boolean message() { return board.finished() || board.paused() || board.ready(); }
    private int hit() {
        if(confirmation!=null) return board.over(271,291,148,40) ? 5 : board.over(437,291,148,40) ? 6 : 0;
        if(board.over(24,21,142,40)) return 1;
        if(board.over(700,21,132,40)) return 2;
        if(board.pausable() && !board.finished() && !board.ready() && board.over(544,21,144,40)) return 3;
        if(message() && board.over(218,305,182,40)) return 4;
        return 0;
    }
    private void action(int id) {
        focus=0;
        revision++;
        switch (id) {
            case 1 -> onClose();
            case 2 -> {
                if (board.ready() || board.finished()) board.restart();
                else confirmation=board::restart;
            }
            case 3 -> board.pause();
            case 4 -> { if (board.paused() && !board.finished() && !board.ready()) board.pause(); else board.restart(); }
            case 5 -> confirmation=null;
            case 6 -> {
                var yes=confirmation;
                confirmation=null;
                if(yes!=null) yes.run();
            }
        }
    }
    private String t(String a,String b) { return board.t(a,b); }
    private void paintPanel(GpuCanvas c) {
        c.rect(0,0,856,552,20,INK);
        c.outline(0,0,856,552,20,1,0x26ffffff);
        button(c,1,t("    Игротека","    Arcade"),24,21,142,false);
        c.line(52,36,47,41,2,TEXT);
        c.line(47,41,52,46,2,TEXT);
        Board.fit(c,title,190,41,342,24,true,TEXT);
        if(board.pausable() && !board.finished() && !board.ready())
            button(c,3,board.paused() ? t("Продолжить","Resume") : t("Пауза","Pause"),544,21,144,false);
        button(c,2,board instanceof Bakery ? t("Сбросить","Reset") : t("Заново","Restart"),700,21,132,false);
        board.paint(c);
        if(message()) {
            c.rect(24,82,570,446,15,0x97060d11);
            c.rect(157,234,304,138,16,INK);
            String text=board.ready()?t("Готовы?","Ready?"):board.finished() ?
                board.won()?t("Победа!","You won!"):t("Игра окончена","Game over"):t("Пауза","Paused");
            c.center(text,309,273,24,true,TEXT);
            button(c,4,board.ready()?t("Начать","Start"):board.finished()?t("Ещё раз","Play again"):
                t("Продолжить","Resume"),218,305,182,true);
        }
        for(int i=0;i<3;i++) for(int j=0;j<3-i;j++) c.circle(844-i*4,540-j*4,1,0x70ffffff);
        if(confirmation!=null) {
            c.rect(0,0,856,552,20,0xa2060d11);
            c.rect(203,192,450,168,16,Board.PANEL);
            c.center(board instanceof Bakery ? t("Сбросить весь прогресс?","Reset all progress?") :
                t("Начать партию заново?","Restart this game?"),428,230,23,true,TEXT);
            c.center(t("Текущий прогресс будет потерян","Current progress will be lost"),428,260,16,false,MUTED);
            button(c,5,t("Отмена","Cancel"),271,291,148,false);
            button(c,6,t("Подтвердить","Confirm"),437,291,148,true);
        }
    }

    @Override protected void compose(GuiGraphicsExtractor gui) {
        var host=minecraft.getWindow();
        point(minecraft.mouseHandler.getScaledXPos(host),minecraft.mouseHandler.getScaledYPos(host));
        long now=System.nanoTime();
        float dt=Math.clamp((now-lastTime)/1e9f,0,.033f);
        lastTime=now;
        if(confirmation==null) board.advance(dt);
        int hot=hit();
        if(hot!=hover) { hover=hot;revision++; }
        boolean active=confirmation==null && board.live();
        if(active || animating) revision++;
        animating=active;
        batch.draw(gui,(float)frame().w()*scale()/856,revision,this::paintPanel);
    }
    @Override public boolean keyPressed(KeyEvent e) {
        revision++;
        int k=e.key();
        if(k==KEY_ESCAPE) {
            if(confirmation!=null) action(5);
            else onClose();
            return true;
        }
        if(k==KEY_TAB) {
            int first=confirmation!=null?5:1;
            int last=confirmation!=null?6:board.pausable() && !board.finished() && !board.ready()?3:2;
            focus=focus<first || focus>last ? first : first+Math.floorMod(focus-first+(e.hasShiftDown()?-1:1),last-first+1);
            return true;
        }
        if(k==KEY_RETURN && focus!=0) { action(focus);return true; }
        if(confirmation!=null) return true;
        focus=0;
        if(k==KEY_HOME || k==KEY_MINUS || k==KEY_EQUALS) return super.keyPressed(e);
        if(message() && (k==KEY_RETURN || k==KEY_SPACE)) { action(4);return true; }
        if(k==KEY_P && board.pausable() && !board.finished() && !board.ready()) { action(3);return true; }
        if(!message()) board.game.keyPressed(e);
        return true;
    }
    @Override public boolean keyReleased(KeyEvent e) { return board.game.keyReleased(e); }
    @Override public boolean mouseClicked(MouseButtonEvent e,boolean twice) {
        point(e.x(),e.y());
        focus=0;
        revision++;
        if(e.button()==MOUSE_BUTTON_LEFT && (pressed=hit())!=0) return true;
        if(confirmation!=null) return true;
        if(board.my<72 || board.over(842,538,14,14)) return super.mouseClicked(e,twice);
        if(!message() && board.over(24,82,808,446)) {
            board.press(e.button(),twice);
            if(board instanceof Bakery shop && shop.purchase!=null) {
                confirmation=shop.purchase;
                shop.purchase=null;
            }
            tracking=e.button()==MOUSE_BUTTON_LEFT;
        }
        return true;
    }
    @Override public boolean mouseDragged(MouseButtonEvent e,double dx,double dy) {
        if(pressed!=0 || confirmation!=null) return true;
        if(!tracking) return super.mouseDragged(e,dx,dy);
        point(e.x(),e.y());
        board.drag();
        revision++;
        return true;
    }
    @Override public boolean mouseReleased(MouseButtonEvent e) {
        point(e.x(),e.y());
        if(e.button()==MOUSE_BUTTON_LEFT && pressed!=0) {
            int old=pressed;
            pressed=0;
            revision++;
            if(old==hit()) action(old);
            return true;
        }
        if(tracking && e.button()==MOUSE_BUTTON_LEFT) {
            tracking=false;
            board.release(e.button());
            revision++;
            return true;
        }
        return super.mouseReleased(e);
    }
}
