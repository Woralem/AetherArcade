package dev.woralem.arcade;

import dev.aetherui.client.render.GpuCanvas;
import static com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT;
import net.minecraft.client.gui.screens.Screen;
import org.trivait.minigamesmod.api.MinigameRegistry;
import org.trivait.minigamesmod.minigame.game2048.Game2048Config;
import org.trivait.minigamesmod.minigame.minesweeper.game.GameBoard;
import java.util.List;
import static dev.woralem.arcade.ArcadeScreen.*;

final class Puzzles {
    static final class Snake extends Board {
        Snake(Screen g, boolean ru) { super(g,ru); }
        boolean pausable(){return true;}
        boolean paused(){return flag("gamePaused");}
        boolean finished(){return flag("gameOver");}
        void pause(){game.keyPressed(NativeFrame.space());}
        boolean changesOnTick(){return !paused() && !finished() && num("updateCounter")==5;}
        void paint(GpuCanvas c) {
            dots(c,0xff103c35);
            List<int[]> body=get("snake");
            int[] food=get("food"),dir=get("direction"),head=body.getFirst();
            for(int i=body.size()-1;i>0;i--) {
                int[] a=body.get(i),b=body.get(i-1);
                float x=43+28*a[0],y=109+28*a[1];
                c.line(x,y,43+28*b[0],109+28*b[1],22,LIME);
            }
            for(int i=1;i<body.size();i++) {
                int[] a=body.get(i);
                c.circle(43+28*a[0],109+28*a[1],3.4f,0xff82ce74);
            }
            float x=43+28*head[0],y=109+28*head[1];
            c.circle(x,y,13,LIME);
            for(int i=-1;i<=1;i+=2) c.circle(x+dir[0]*5+dir[1]*i*5,y+dir[1]*5+dir[0]*i*5,2.6f,INK);
            float a=43+28*food[0],b=109+28*food[1];
            c.line(a,b-6,a+4,b-12,3,TEAL);
            c.circle(a-3,b,7.5f,RED);c.circle(a+3,b,7.5f,RED);c.circle(a,b+3,7,RED);
            c.line(a-6,b-2,a-4,b-4,2,PAPER);
            stats(c,score(),num("score"),t("Длина","Length"),body.size(),
                "W A S D",t("Поворот","Turn"),t("Пробел","Space"),t("Пауза","Pause"));
        }
    }

    static final class Sudoku extends Board {
        Sudoku(Screen g,boolean ru) { super(g,ru); }
        boolean finished(){return flag("savedGameOver") || won();}
        boolean won(){return flag("savedWon");}
        void press(int button,boolean twice) {
            if(over(115,84,387,387)) click(W/2-72+(mx-115)*16/43,H/2-80+(my-84)*16/43,button,twice);
            else if(over(115,484,387,42) && button==MOUSE_BUTTON_LEFT) click(W/2-72+(mx-115)*16/43,H/2+80,MOUSE_BUTTON_LEFT,twice);
        }
        void paint(GpuCanvas c) {
            c.rect(24,82,570,446,15,0xff172332);
            int[][] grid=get("savedGrid"), answer=get("savedSolution");
            boolean[][] initial=get("savedInitial");
            int r=num("selectedRow"),col=num("selectedCol"),highlight=num("highlightedNumber");
            int[] counts=new int[10];
            int remaining=81;
            for(int j=0;j<9;j++) for(int i=0;i<9;i++) {
                int x=115+43*i,y=84+43*j,n=grid[j][i];
                boolean active=r==j && col==i, same=n!=0 && highlight==n;
                boolean correct=n==answer[j][i];
                if(correct) { counts[n]++;remaining--; }
                int color=active ? LIME : same ? 0xff456983 : over(x,y,43,43) ? 0xff385873 :
                    r==j || col==i ? 0xff2c4964 : 0xff20354a;
                int padX=i%3==0?3:1,padY=j%3==0?3:1;
                c.rect(x+padX,y+padY,42-padX-(i%3==2?2:0),42-padY-(j%3==2?2:0),6,color);
                if(n!=0) c.center(""+n,x+21.5f,y+21.5f,22,initial[j][i],
                    !correct ? active?0xff9c221d:RED : active?INK:initial[j][i]?TEXT:TEAL);
            }
            for(int i=0;i<9;i++) {
                int x=115+i*43;
                c.rect(x+2,484,39,41,8,highlight==i+1 ? LIME:over(x,484,43,42)?0xff456983:0xff304b66);
                c.center(""+(i+1),x+21.5f,504,19,true,highlight==i+1?INK:counts[i+1]==9?0xff8293a3:PAPER);
            }
            stats(c,t("Ошибки","Mistakes"),num("savedMistakes")+" / 3",t("Осталось клеток","Cells left"),remaining,
                "1 – 9",t("Ввести число","Enter digit"),t("ПКМ","Right click"),t("Стереть ошибку","Erase mistake"));
        }
    }

    static final class Mines extends Board {
        private static final int[] NUMBERS={0,SKY,TEAL,RED,0xffb99cff,GOLD,0xffec94df,TEXT,MUTED};
        Mines(Screen g,boolean ru){super(g,ru);}
        GameBoard model(){return get("board");}
        boolean finished(){return !model().alive || won();}
        boolean won(){return model().won;}
        boolean changesOnTick(){return model().timerRunning;}
        float step(){return Math.min(48f,Math.min(552f/model().w,430f/model().h));}
        void press(int button,boolean twice) {
            var m=model();
            float i=(mx-309)/step()+m.w*.5f,j=(my-305)/step()+m.h*.5f;
            if(i>=0 && j>=0 && i<m.w && j<m.h)
                click(num("gridX")+i*num("cellSize"),num("gridY")+j*num("cellSize"),button,twice);
        }
        void paint(GpuCanvas c) {
            c.rect(24,82,570,446,15,0xff162330);
            var m=model();
            float s=step();
            for(int j=0;j<m.h;j++) for(int i=0;i<m.w;i++) {
                var v=m.grid[j][i];
                float x=309+(i-m.w*.5f)*s,y=305+(j-m.h*.5f)*s;
                float a=x+s/2,b=y+s/2,gap=Math.min(2,s*.055f);
                int color=v.revealed?0xff23384c:v.flagged?LIME:over(x,y,s,s)?0xff638db7:0xff3e5e7e;
                if(v.revealed && v.revealProgress>=0 && v.revealProgress<1)
                    color=GpuCanvas.mix(0xff3e5e7e,color,v.revealProgress);
                c.rect(x+gap,y+gap,s-gap*2,s-gap*2,s*.15f,color);
                if(v.flagged && !v.revealed) {
                    c.line(a-s*.1f,b-s*.24f,a-s*.1f,b+s*.24f,s*.06f,INK);
                    c.line(a-s*.2f,b+s*.24f,a+s*.12f,b+s*.24f,s*.06f,INK);
                    c.rect(a-s*.08f,b-s*.27f,s*.3f,s*.24f,s*.04f,0xffea594c);
                } else if(v.revealed && v.mine) {
                    c.circle(a,b,s*.24f,RED);c.circle(a-s*.08f,b-s*.08f,s*.05f,PAPER);
                } else if(v.revealed && v.adjacent>0) c.center(""+v.adjacent,a,b,s*.5f,true,NUMBERS[v.adjacent]);
            }
            int sec=m.elapsedSeconds;
            stats(c,t("Осталось мин","Mines left"),m.mines-m.flaggedCount,t("Время","Time"),
                (sec/60)+":"+(sec%60<10?"0":"")+sec%60,t("ЛКМ","Left click"),t("Открыть клетку","Reveal"),
                t("ПКМ","Right click"),t("Поставить флаг","Toggle flag"));
        }
    }

    static final class Tiles extends Board {
        private static final int[] COLORS={PAPER,0xffffd584,0xffffaf5d,RED,TEAL,SKY,LIME,0xffc3aaff,0xffff99ab};
        Tiles(Screen g,boolean ru){super(g,ru);}
        boolean finished(){return flag("gameOver") || won();}
        boolean won(){return flag("won");}
        long elapsed(){return System.currentTimeMillis()-this.<Long>get("animStartTime");}
        boolean live(){return elapsed()<175;}
        void paint(GpuCanvas c) {
            int[][] grid=get("grid");
            int n=grid.length;
            c.rect(24,82,570,446,15,0xff392824);
            float step=428f/n;
            for(int j=0;j<n;j++) for(int i=0;i<n;i++)
                c.rect(99+i*step,95+j*step,step-8,step-8,11,0xff533831);
            List<?> moves=get("animations");
            if(elapsed()<120 && !moves.isEmpty()) {
                int[][] old=get("animFromGrid");
                int cell=Math.min(48,(H-102)/n-6),side=n*(cell+6)+6;
                float left=(W-side)/2+6+cell*.5f,top=52+(H-88-side)/2+6+cell*.5f;
                float t=Math.clamp(elapsed()/120f,0,1);
                t=1-(1-t)*(1-t);
                boolean[][] moving=new boolean[n][n];
                for(Object move:moves) {
                    float a=GameAccess.read(move,"fromX"), b=GameAccess.read(move,"fromY");
                    float u=GameAccess.read(move,"toX"), v=GameAccess.read(move,"toY");
                    moving[Math.round((b-top)/(cell+6))][Math.round((a-left)/(cell+6))]=true;
                    tile(c,step,(a-left+(u-a)*t)/(cell+6),(b-top+(v-b)*t)/(cell+6),GameAccess.read(move,"value"));
                }
                for(int j=0;j<n;j++) for(int i=0;i<n;i++) if(!moving[j][i]) tile(c,step,i,j,old[j][i]);
            } else {
                for(int j=0;j<n;j++) for(int i=0;i<n;i++) tile(c,step,i,j,grid[j][i]);
            }
            stats(c,score(),this.<Long>get("score"),t("Рекорд","Best"),
                Math.max(this.<Long>get("score"),MinigameRegistry.getConfig(Game2048Config.class).bestScore),
                "W A S D",t("Сдвинуть плитки","Slide tiles"));
        }
        void tile(GpuCanvas c,float s,float i,float j,int n) {
            if(n==0)return;
            float x=95+i*s,y=91+j*s;
            int k=Math.max(0,Integer.numberOfTrailingZeros(n)-1);
            c.rect(x+4,y+4,s-8,s-8,11,COLORS[k%COLORS.length]);
            c.center(""+n,x+s/2,y+s/2,Math.min(s*.43f,s*1.2f/Integer.toString(n).length()),true,0xff332525);
        }
    }
}
