package dev.woralem.arcade;

import dev.aetherui.client.render.GpuCanvas;
import static com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT;
import net.minecraft.client.gui.screens.Screen;
import org.trivait.minigamesmod.minigame.dino.*;
import org.trivait.minigamesmod.minigame.bubbleshooter.Effect;
import org.trivait.minigamesmod.minigame.tetris.TetrisScreen;
import org.trivait.minigamesmod.minigame.tetris.mino.Block;
import org.trivait.minigamesmod.minigame.tetris.mino.Mino;
import java.lang.reflect.Method;
import java.util.List;
import static dev.woralem.arcade.ArcadeScreen.*;
import static org.trivait.minigamesmod.minigame.tetris.TetrisScreen.*;

final class Motion {
    static final class Runner extends Board {
        private final NativeFrame frame=new NativeFrame();
        Runner(Screen game,boolean ru){super(game,ru);}
        boolean finished(){return !flag("gameRunning");}
        boolean live(){return !finished();}
        void advance(float dt){if(!finished())frame.advance(game);}
        void press(int b,boolean twice){if(b==MOUSE_BUTTON_LEFT && mx<594)click(W/2,H/2,b,twice);}
        void paint(GpuCanvas c) {
            c.gradient(24,82,570,446,15,0xff493143,0xffb55b44);
            c.clip(359,173,158,93,g -> g.circle(438,252,78,GOLD));
            for(int i=0;i<4;i++) c.clip(359,269+i*16,158,13-i*2,g -> g.circle(438,252,78,GOLD));
            c.roundedClip(24,82,570,446,15,g->{
                for(int i=0;i<9;i++) g.circle(20+i*78,440+(i%3)*18,94,0xff78423b);
                g.rect(24,438,570,90,0,0xff472d31);
                g.rect(24,437,570,4,0,PAPER);
                float road=value("road1X");
                for(int i=-1;i<12;i++)g.rect(30+i*56+road*1.7f%56,460+(i%3)*11,22,3,1,0xffbd7760);
                List<GameObject> objects=get("objects");
                for(var o:objects) {
                    var box=o.getBox();
                    float x=px(box.x),y=py(box.y),w=px(box.z)-x,h=py(box.w)-y;
                    if(!o.isCollidable()) {
                        g.rect(x,y,w,h,8,0x55fff5cc);
                    } else if(o instanceof Pterodactyl) {
                        g.rect(x,y,w,h,9,RED);
                        g.circle(x+6,y+6,2.5f,INK);
                        g.line(x+w*.32f,y+h*.4f,x+w*.8f,y-7,6,PAPER);
                    } else {
                        g.rect(x+w*.3f,y,w*.4f,h,5,TEAL);
                        g.line(x+3,y+h*.43f,x+w-3,y+h*.43f,6,TEAL);
                        g.line(x+3,y+h*.43f,x+3,y+h*.2f,6,TEAL);
                        g.line(x+w-3,y+h*.43f,x+w-3,y+h*.26f,6,TEAL);
                    }
                }
                // A tiny original runner aligned to the collision bounds of the host.
                Dino hero=get("dino");
                var box=hero.getBox((W-350)/2+10);
                float x=px(box.x+15),y=py(box.y),w=px(box.z+10)-x,h=py(box.w)-y;
                g.rect(x,y,w,h-3,7,LIME);
                g.rect(x+w*.28f,y+5,w*.72f,h*.36f,4,INK);
                g.circle(x+w*.74f,y+5+h*.18f,2.4f,TEAL);
                g.line(x+1,y+h*.6f,x-10,y+h*.52f,5,RED);
                for(int i=0;i<2;i++)g.rect(x+w*(.18f+i*.46f),y+h-6,w*.24f,hero.tickCounter%2==i?8:5,2,LIME);
            });
            stats(c,score(),num("score"),t("Скорость","Speed"),Math.round(value("speed")),
                t("Пробел","Space"),t("Прыжок","Jump"),"S",t("Пригнуться","Duck"));
        }
        float px(double x){return 24+(float)(x-133)*570/334;}
        float py(double y){return 438+(float)(y-277)*570/334;}
    }

    static final class Bubbles extends Board {
        private final Method update,aim;
        static final float SCALE=1.85f, LEFT=161, TOP=89;
        Bubbles(Screen game,boolean ru){
            super(game,ru);
            update=GameAccess.method(game,"update",float.class);
            aim=GameAccess.method(game,"updateAim",int.class,int.class);
        }
        boolean live(){return true;}
        boolean finished(){return flag("gameOver");}
        void point(){GameAccess.call(aim,game,(int)((mx-LEFT)/SCALE+220),(int)((my-TOP)/SCALE+83));}
        void advance(float dt){GameAccess.call(update,game,dt);point();}
        void press(int button,boolean twice){
            if(button==MOUSE_BUTTON_LEFT && mx<594){point();click(W/2,H/2,button,twice);}
        }
        void bubble(GpuCanvas c,float x,float y,float r,int ink) {
            if(r<=.5f || ink==0)return;
            c.circle(x,y,r,ink);
            c.line(x-r*.58f,y-r*.21f,x-r*.29f,y-r*.53f,r*.19f,0xafffffff);
        }
        void paint(GpuCanvas c){
            dots(c,0xff25203e);
            c.rect(LEFT,TOP,296,433,9,0xff332c52);
            float offset=value("boardOffset");
            int[][] grid=get("board");
            c.clip(LEFT,TOP,296,433,g->{
                for(int i=0;i<grid.length;i++) for(int j=0;j<grid[i].length;j++)
                    bubble(g,LEFT+(8+16*i)*SCALE,TOP+(12+16*j+offset)*SCALE,13,grid[i][j]);
                List<Effect> effects=get("effects");
                for(Effect fx:effects) if(fx.delay<=0)
                    bubble(g,LEFT+(fx.x-220)*SCALE,TOP+(fx.y-83)*SCALE,13*(1-fx.progress),fx.color);
                for(int i=0;i<25;i++)g.rect(LEFT+3+12*i,TOP+178*SCALE,6,2,1,0xaaff9371);
                if(flag("projectileActive")) {
                    bubble(g,LEFT+(value("projectileX")-220)*SCALE,TOP+(value("projectileY")-83)*SCALE,13,num("currentColor"));
                } else {
                    float ax=309,ay=TOP+210*SCALE,angle=value("angle");
                    for(int i=1;i<8;i++) g.circle(ax+18*i*(float)Math.sin(angle),ay-18*i*(float)Math.cos(angle),2,0x97ffffff);
                    bubble(g,ax,ay,13,num("currentColor"));
                }
            });
            stats(c,score(),num("score"),t("Дальше","Next"),"",t("ЛКМ","Left click"),t("Запустить шар","Launch bubble"));
            bubble(c,654,256,15,num("nextColor"));
        }
    }

    static final class Blocks extends Board {
        private final NativeFrame frame=new NativeFrame();
        private final Method offset;
        private static final int[] COLORS={SKY,RED,TEAL,LIME,GOLD,0xffb59aff,0xfffc94cf};
        Blocks(Screen g,boolean ru){
            super(g,ru);
            try {
                offset=Mino.class.getDeclaredMethod("getDropOffset");
                offset.setAccessible(true);
            } catch(ReflectiveOperationException e) {throw new IllegalStateException(e);}
        }
        boolean live(){return active && !paused();}
        boolean ready(){return !active && currentMino==null;}
        boolean finished(){return !active && !ready();}
        boolean pausable(){return true;}
        boolean paused(){return active && TetrisScreen.paused;}
        void pause(){widget(70,20);}
        void restart(){((TetrisScreen)game).reset();}
        void advance(float dt){if(live())frame.advance(game);}
        void block(GpuCanvas c,Block b,float x,float y,float step,boolean guide) {
            int ink=COLORS[Math.floorMod(b.texture.hashCode(),COLORS.length)];
            if(guide)c.outline(x+1,y+1,step-2,step-2,5,1.5f,(ink&0xffffff)|0x88_000000);
            else c.rect(x+1,y+1,step-2,step-2,5,ink);
        }
        void paint(GpuCanvas c) {
            dots(c,0xff232039);
            float s=432f/(TetrisScreen.HEIGHT/Block.SIZE),x=309-s*WIDTH/Block.SIZE/2;
            c.rect(x,89,2*(309-x),432,9,0xff111322);
            c.clip(x,89,2*(309-x),432,g->{
                for(int j=0;j<HEIGHT/Block.SIZE;j++)for(int i=0;i<WIDTH/Block.SIZE;i++)
                    g.circle(x+i*s+s/2,89+j*s+s/2,1.3f,0x38ffffff);
                if(currentMino!=null) {
                    int dy=hardDrop>0?(int)GameAccess.call(offset,currentMino):0;
                    for(Block b:currentMino.b) if(dy>0) block(g,b,x+b.x*s/Block.SIZE,89+(b.y+dy)*s/Block.SIZE,s,true);
                    for(Block b:currentMino.b) block(g,b,x+b.x*s/Block.SIZE,89+b.y*s/Block.SIZE,s,false);
                }
                for(Block b:staticBlocks) block(g,b,x+b.x*s/Block.SIZE,89+b.y*s/Block.SIZE,s,false);
            });
            stats(c,score(),TetrisScreen.score,t("Линии / уровень","Lines / level"),linesCleared+" / "+level,
                "W A S D",t("Управление","Move and rotate"),t("Пробел","Space"),t("Быстрый сброс","Hard drop"));
            if(nextMino!=null){
                c.text(t("Дальше","Next"),638,303,15,false,MUTED);
                for(Block b:nextMino.b) block(c,b,644+(b.x-WIDTH)*1.22f,382+(b.y-HEIGHT)*1.22f,20,false);
            }
        }
    }
}
