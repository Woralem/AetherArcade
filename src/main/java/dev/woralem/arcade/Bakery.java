package dev.woralem.arcade;

import dev.aetherui.client.render.GpuCanvas;
import static com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT;
import net.minecraft.network.chat.Component;
import org.trivait.minigamesmod.minigame.cookieclicker.CookieClickerScreen;
import org.trivait.minigamesmod.minigame.cookieclicker.gui.*;
import java.util.List;
import java.util.function.IntSupplier;
import static dev.woralem.arcade.ArcadeScreen.*;

final class Bakery extends Board {
    private final CookieClickerScreen model;
    private long lastClick;
    private List<ShopWidget.ShopEntry> items;
    Runnable purchase;

    Bakery(CookieClickerScreen model,boolean ru){super(model,ru);this.model=model;}
    boolean live(){return System.nanoTime()-lastClick<250000000L;}
    boolean changesOnTick(){return model.CPS>0 && num("ticker")==19;}
    void restart(){model.clearGame();}
    void tick(){
        super.tick();
        // The host normally retires these decorative particles in its background pass.
        this.<List<?>>get("cookiesWidgets").clear();
    }
    List<ShopWidget.ShopEntry> shop(){
        if(items==null){
            var shop=game.children().stream().filter(ShopWidget.class::isInstance).findFirst().orElseThrow();
            items=GameAccess.read(shop,"entries");
        }
        return items;
    }
    int read(ShopWidget.ShopEntry entry,String key){
        return GameAccess.<IntSupplier>read(entry,key).getAsInt();
    }
    boolean onCookie(){return (mx-207)*(mx-207)+(my-350)*(my-350)<=120*120;}
    void press(int b,boolean twice) {
        if(b!=MOUSE_BUTTON_LEFT)return;
        if(onCookie()) {
            CookieWidget w=get("cookieWidget");
            w.mouseClicked(event(w.getX()+w.getWidth()*.5,w.getY()+w.getHeight()*.5,MOUSE_BUTTON_LEFT),twice);
            GameAccess.<List<?>>read(w,"clickEffects").clear();
            lastClick=System.nanoTime();
        }
        for(int i=0;i<shop().size();i++) if(over(414,82+45*i,418,41)) {
            var item=items.get(i);
            if(read(item,"price")>model.cookies)return;
            if(i==items.size()-1)purchase=()->item.click(MOUSE_BUTTON_LEFT);
            else item.click(MOUSE_BUTTON_LEFT);
            break;
        }
    }
    String compact(double n){
        String[] suffix={"","k","M","B","T","Q"};
        int i=0;
        while(n>=1000 && i<suffix.length-1){n/=1000;i++;}
        return (n==(long)n?Long.toString((long)n):Double.toString(Math.round(n*10)/10.0))+suffix[i];
    }
    void paint(GpuCanvas c) {
        c.rect(24,82,366,446,15,0xff472d27);
        c.center(t("Печенье","Cookies"),207,116,16,false,PAPER);
        c.center(compact(model.cookies),207,158,38,true,GOLD);
        c.center("+"+compact(model.cookiesPerClick)+t(" за клик"," per click")+"     "+compact(model.CPS)+t(" в сек."," per sec"),207,199,16,false,PAPER);
        float age=Math.min(1,(System.nanoTime()-lastClick)/240000000f);
        float r=onCookie()?120:116;
        r-=10*(float)Math.sin(Math.PI*age);
        c.circle(207,360,r,0xffa15a37);
        c.circle(207,350,r,0xffffb762);
        c.circle(207,350,r*.9f,0xffffd491);
        for(int i=0;i<12;i++){
            float t=i*2.4f,d=r*(.15f+i*.055f);
            float x=207+d*(float)Math.cos(t),y=350+d*(float)Math.sin(t);
            c.circle(x,y+3,r*.095f,0xffce884e);
            c.circle(x,y,r*.09f,0xff643527);
        }
        for(int i=0;i<shop().size();i++) {
            var entry=items.get(i);
            int y=82+45*i,price=read(entry,"price");
            boolean allowed=model.cookies>=price,hot=over(414,y,418,41);
            c.rect(414,y,418,41,9,hot?BUTTON:allowed?0xff29372a:PANEL);
            String name=GameAccess.<Component>read(entry,"name").getString();
            fit(c,name,428,y+20,238,16,false,TEXT);
            c.center("×"+read(entry,"getCount"),695,y+20,14,false,MUTED);
            c.center(compact(price),779,y+20,15,true,allowed?LIME:GOLD);
        }
    }
}
