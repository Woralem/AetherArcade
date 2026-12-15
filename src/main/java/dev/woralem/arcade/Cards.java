package dev.woralem.arcade;

import dev.aetherui.client.render.GpuCanvas;
import static com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT;
import net.minecraft.client.gui.screens.Screen;
import org.trivait.minigamesmod.minigame.solitaire.SolitaireGame;
import org.trivait.minigamesmod.minigame.solitaire.SolitaireGame.Card;
import org.trivait.minigamesmod.minigame.solitaire.SolitaireGame.Suit;
import java.lang.reflect.Method;

import static dev.woralem.arcade.ArcadeScreen.*;

final class Cards extends Board {
    private final Method cardY;
    private static final String[] RANKS={"","A","2","3","4","5","6","7","8","9","10","J","Q","K"};
    Cards(Screen g,boolean ru){super(g,ru);cardY=GameAccess.method(g,"cardY",int.class,int.class);}
    SolitaireGame model(){return get("game");}
    boolean finished(){return won();}
    boolean won(){return model().won;}
    float nativeX(){return (mx-62)/1.7f+154;}
    float nativeY(){return (my-100)/1.7f+80;}
    void press(int b,boolean twice){if(mx<594) click(nativeX(),nativeY(),b,twice);}
    void drag(){game.mouseDragged(event(nativeX(),nativeY(),MOUSE_BUTTON_LEFT),0,0);}
    void release(int b){game.mouseReleased(event(nativeX(),nativeY(),b));}
    void slot(GpuCanvas c,float x,float y){c.outline(x,y,63,83,7,1.4f,0x4486e1bb);}
    void back(GpuCanvas c,float x,float y) {
        c.rect(x,y,63,83,7,0xff436f68);
        c.outline(x,y,63,83,7,1.2f,0xff8cc4ad);
        c.outline(x+5,y+5,53,73,4,1,0x667ecfa7);
        c.circle(x+31,y+42,9,TEAL);
        c.circle(x+31,y+42,5,0xff436f68);
    }
    void face(GpuCanvas c,float x,float y,int rank,Suit suit) {
        c.rect(x,y,63,83,7,PAPER);
        c.outline(x,y,63,83,7,1.2f,0xffbfab91);
        int color=suit.red?0xffce493f:0xff183630;
        c.text(RANKS[rank],x+6,y+12,16,true,color);
        symbol(c,x+49,y+12,4,color,suit);
        symbol(c,x+31,y+46,9,color,suit);
    }
    void symbol(GpuCanvas c,float x,float y,float r,int ink,Suit suit){
        if(suit==Suit.CLUBS){
            c.circle(x,y-r*.65f,r*.76f,ink);
            c.circle(x-r*.73f,y+r*.2f,r*.72f,ink);
            c.circle(x+r*.73f,y+r*.2f,r*.72f,ink);
        }else if(suit==Suit.DIAMONDS){
            for(int i=-7;i<=7;i++){
                float w=(7-Math.abs(i))*r*.15f;
                c.line(x-w,y+i*r*.18f,x+w,y+i*r*.18f,r*.34f,ink);
            }
        }else{
            int sign=suit==Suit.HEARTS?1:-1;
            c.circle(x-r*.62f,y-sign*r*.45f,r*.8f,ink);
            c.circle(x+r*.62f,y-sign*r*.45f,r*.8f,ink);
            for(int i=0;i<9;i++){
                float w=(8-i)*r*.14f;
                c.line(x-w,y+sign*i*r*.14f,x+w,y+sign*i*r*.14f,r*.35f,ink);
            }
        }
        if(suit==Suit.CLUBS || suit==Suit.SPADES) c.line(x,y,x,y+1.25f*r,.56f*r,ink);
    }
    void card(GpuCanvas c,float x,float y,Card a) {
        if(a.faceUp) face(c,x,y,a.rank,a.suit);else back(c,x,y);
    }
    void paint(GpuCanvas c) {
        var m=model();
        c.rect(24,82,570,446,15,0xff103c35);
        boolean drag=flag("dragging"),waste=flag("selectedWaste");
        int source=num("selectedColumn"),start=num("selectedIndex"),foundation=num("selectedFoundation");
        float dx=mx-31,dy=my-41;
        slot(c,62,100);
        if(m.stock.isEmpty()) c.center(t("Ещё","Deal"),93,142,16,true,TEAL);
        else back(c,62,100);
        slot(c,133.4f,100);
        int top=m.waste.size()-1;
        if(top>=0) {
            Card a=m.waste.get(top);
            if(drag && waste && top>0)a=m.waste.get(top-1);
            if(!drag || !waste || top>0)face(c,133.4f,100,a.rank,a.suit);
        }
        int count=0;
        for(int j=0;j<4;j++) {
            float x=62+(3+j)*71.4f;
            slot(c,x,100);
            count+=m.foundations[j];
            int rank=m.foundations[j]-(drag && j==foundation?1:0);
            if(rank>0)face(c,x,100,rank,Suit.values()[m.foundationSuits[j]]);
        }
        for(int j=0;j<7;j++) {
            float x=62+j*71.4f;
            slot(c,x,197);
            var pile=m.tableau.get(j);
            for(int i=0;i<pile.size();i++){
                float y=100+((int)GameAccess.call(cardY,game,j,i)-80)*1.7f;
                if(drag && source==j && i>=start)continue;
                card(c,x,y,pile.get(i));
                if(source==j && start==i)c.outline(x,y,63,83,7,2,LIME);
            }
        }
        stats(c,t("Собрано","Collected"),count+" / 52",t("В колоде","In stock"),m.stock.size(),
            t("ПКМ","Right click"),t("Отправить в дом","Move to foundation"),"Ctrl + Z",t("Отменить ход","Undo"));
        if(drag) {
            if(waste && top>=0) {
                Card a=m.waste.get(top);
                face(c,dx,dy,a.rank,a.suit);
            } else if(foundation>=0 && m.foundations[foundation]>0) {
                face(c,dx,dy,m.foundations[foundation],Suit.values()[m.foundationSuits[foundation]]);
            } else if(source>=0 && start>=0) {
                var pile=m.tableau.get(source);
                for(int i=start;i<pile.size();i++)card(c,dx,dy+24*(i-start),pile.get(i));
            }
        }
    }
}
