package dev.woralem.arcade;

import dev.aetherui.client.render.GpuCanvas;
import dev.aetherui.client.ui.Ui.Bounds;
import static dev.woralem.arcade.ArcadeScreen.LIME;

/** Original spot illustrations drawn from SDF primitives, with no textures from other games. */
final class Posters {
    private static final int PAPER=0xfffff0ce, RED=0xffff745b, TEAL=0xff50cdb1, BLUE=0xff86bbff;
    private final GpuCanvas c;
    private final float x,y,s;

    private Posters(GpuCanvas c,Bounds b) {
        this.c=c;
        s=Math.min(b.w()/448f,b.h()/256f);
        x=b.midX()-s*224; y=b.midY()-s*128;
    }

    static String description(String id,boolean ru) {
        return switch(id) {
            case "snake" -> ru ? "Собирайте еду и берегитесь хвоста" : "Collect food and dodge your tail";
            case "minesweeper" -> ru ? "Отметьте мины и откройте безопасные клетки" : "Mark mines and uncover safe squares";
            case "2048" -> ru ? "Объединяйте одинаковые числа" : "Slide matching numbers together";
            case "google_dino" -> ru ? "Перепрыгивайте через кактусы" : "Jump over the cacti";
            case "cookie_clicker" -> ru ? "Пеките печенье и покупайте улучшения" : "Bake cookies and buy upgrades";
            case "tetris" -> ru ? "Собирайте сплошные ряды из фигур" : "Complete a row to clear it";
            case "sudoku" -> ru ? "Расставьте цифры от 1 до 9 без повторов" : "Fill the grid without repeating digits";
            case "bubbleshooter" -> ru ? "Собирайте группы одного цвета" : "Match bubbles of the same color";
            case "solitaire" -> ru ? "Разложите карты по мастям" : "Sort the cards by suit";
            default -> "MinigamesMod";
        };
    }

    static void controller(GpuCanvas c,float x,float y) {
        c.outline(x-17,y-11,34,22,9,2.4f,LIME);
        c.line(x-11,y,x-3,y,2.4f,LIME);
        c.line(x-7,y-4,x-7,y+4,2.4f,LIME);
        c.circle(x+5,y+2,2,LIME);
        c.circle(x+10,y-2,2,LIME);
    }

    static void paint(GpuCanvas c,Bounds b,String id) {
        int paper=switch(id) {
            case "snake","solitaire" -> 0xff123e38;
            case "google_dino","cookie_clicker","2048" -> 0xff4d2e28;
            case "sudoku","minesweeper" -> 0xff213b55;
            default -> 0xff322d52;
        };
        c.rect(b.x(),b.y(),b.w(),b.h(),16,paper);
        c.roundedClip(b.x(),b.y(),b.w(),b.h(),16,g -> {
            var p=new Posters(g,b);
            for(int i=-12;i<=12;i++) for(int j=-8;j<=8;j++)
                p.dot(224+i*24,128+j*24,1.2f,0x27ffffff);
            switch(id) {
                case "snake" -> p.snake();
                case "google_dino" -> p.desert();
                case "2048" -> p.tiles();
                case "cookie_clicker" -> p.cookie(paper);
                case "tetris" -> p.blocks();
                case "solitaire" -> p.cards();
                case "minesweeper" -> p.grid(true);
                case "sudoku" -> p.grid(false);
                case "bubbleshooter" -> p.bubbles();
                default -> controller(g,b.midX(),b.midY());
            }
        });
    }

    private void dot(float a,float b,float r,int ink) { c.circle(x+a*s,y+b*s,r*s,ink); }
    private void bar(float a,float b,float u,float v,float w,int ink) {
        c.line(x+a*s,y+b*s,x+u*s,y+v*s,w*s,ink);
    }
    private void box(float a,float b,float w,float h,float r,int ink) {
        c.rect(x+a*s,y+b*s,w*s,h*s,r*s,ink);
    }
    private void label(String t,float a,float b,float font,int ink) {
        c.center(t,x+a*s,y+b*s,font*s,true,ink);
    }
    private void star(float a,float b,float size,int ink) {
        bar(a-size,b,a+size,b,3,ink);
        bar(a,b-size,a,b+size,3,ink);
    }

    private void snake() {
        // A single continuous ribbon with two round bends.
        int shadow=0xff092e2c;
        for(int i=0;i<2;i++) {
            int ink=i==0?shadow:LIME;
            int dy=i==0?9:0;
            box(-160,178+dy,411,40,0,ink);
            c.clip(x+249*s,y+(109+dy)*s,56*s,110*s,
                p -> p.arc(x+250*s,y+(164+dy)*s,54*s,40*s,1,ink));
            box(145,110+dy,106,40,0,ink);
            c.clip(x+91*s,y+(41+dy)*s,56*s,110*s,
                p -> p.arc(x+146*s,y+(96+dy)*s,54*s,40*s,1,ink));
            box(145,42+dy,123,40,0,ink);
            box(230,36+dy,79,52,24,ink);
        }
        for(int i=-3;i<6;i++) {
            int a=26+i*40;
            dot(a,198,6,0xff82ce74);
            dot(a+10,191,2.5f,0xff82ce74);
        }
        for(int i=0;i<3;i++) dot(162+i*36,130,6,0xff82ce74);
        dot(163,62,6,0xff82ce74); dot(197,62,6,0xff82ce74);
        dot(277,53,8,0xff123e38); dot(280,50,2.4f,PAPER);
        dot(296,64,2,shadow);
        bar(292,74,307,74,3,shadow);
        bar(306,74,326,74,3,RED);bar(326,74,333,69,3,RED);bar(326,74,333,79,3,RED);
        bar(376,69,385,48,5,0xffddb682);
        bar(376,60,364,52,9,TEAL);
        dot(368,84,19,RED);dot(386,84,19,RED);
        dot(372,91,17,RED);dot(382,91,17,RED);
        bar(357,82,361,76,4,0xffffd7b9);
        star(50,61,6,TEAL);star(344,185,8,PAPER);star(412,155,4,TEAL);
    }

    private void desert() {
        dot(250,119,84,0xffffb663);
        for(int i=0;i<5;i++) box(160,132+15*i,180,3+i*2,1,0xff4d2e28);
        for(int i=0;i<2;i++) {
            int a=i==0?112:330, b=i==0?66:114;
            int ink=i==0?LIME:TEAL;
            bar(a,b,a,199,22,ink);
            bar(a-36,b+27,a-36,b+61,16,ink);
            bar(a-36,b+61,a,b+61,16,ink);
            bar(a+30,b+14,a+30,b+43,15,ink);
            bar(a+30,b+43,a,b+43,15,ink);
        }
        bar(-160,204,608,204,9,PAPER);
        bar(143,223,200,223,4,RED);bar(256,230,283,230,4,RED);
        star(369,58,6,PAPER);star(57,88,4,PAPER);
    }

    private void tiles() {
        for(int i=0;i<3;i++) {
            int a=52+120*i,b=i==1?54:96;
            box(a,b+8,104,104,14,0xff321918);
            box(a,b,104,104,14,i==1?0xffffae4b:PAPER);
            label(i==1?"16":"8",a+52,b+52,51,0xff452822);
        }
        star(104,52,7,LIME);star(354,66,4,RED);
    }

    private void cookie(int paper) {
        dot(220,134,92,0xffa35633);dot(220,125,92,0xfff5b75f);
        dot(220,124,81,0xffffcf84);
        int[][] chips={{166,120},{195,72},{239,82},{212,125},{181,164},{227,183},{263,150},{284,118}};
        for(var spot:chips) {
            dot(spot[0],spot[1]+3,10,0xffcc8344);dot(spot[0],spot[1],9,0xff603426);
        }
        dot(297,70,32,paper);dot(264,45,23,paper);
        dot(325,68,6,0xffffcf84);dot(299,26,9,0xffffcf84);
        star(88,105,8,PAPER);star(334,179,5,RED);
    }

    private void cards() {
        for(int i=0;i<3;i++) {
            int a=76+92*i,b=74-i*20;
            box(a,b+6,112,148,10,0xff082f2c);
            box(a,b,112,148,10,PAPER);
            c.outline(x+a*s,y+b*s,112*s,148*s,10*s,1.5f*s,0xffd6bc91);
            label("A",a+18,b+22,23,i==1?0xff18332f:0xffd85043);
        }
        int red=0xffe75047;
        dot(303,102,15,red);dot(329,102,15,red);
        for(int i=0;i<25;i++)bar(292+i,109+i,340-i,109+i,5,red);
        star(56,48,6,LIME);star(400,174,5,LIME);
    }

    private void bubbles() {
        int[] colors={BLUE,RED,LIME,TEAL,0xffffcd68};
        for(int j=0;j<4;j++) for(int i=0;i<7-j;i++) {
            int a=80+i*48+24*j,b=26+j*42;
            dot(a,b+3,22,0xff1e1c3b);
            dot(a,b,22,colors[(i+2*j)%5]);
            bar(a-12,b-6,a-7,b-11,4,0x99ffffff);
        }
        dot(224,222,22,RED);
        bar(212,216,217,211,4,0x99ffffff);
        star(94,158,5,PAPER);star(367,132,7,LIME);
    }

    private void blocks() {
        int[] colors={TEAL,BLUE,RED,0xffffca77,LIME};
        int[] heights={1,2,1,3,2,1,2,4,3};
        for(int i=0;i<heights.length;i++) for(int j=0;j<heights[i];j++)
            box(64+36*i,184-36*j,32,32,6,colors[(i+j*2)%5]);
        for(int i=0;i<3;i++)box(132+i*36,36,32,32,6,PAPER);
        bar(246,48,246,88,3,0x88ffffff);bar(258,32,258,66,3,0x55ffffff);
    }

    private void grid(boolean flag) {
        int[] digits={2,8,1,7,4,6,3,9,5};
        for(int i=0;i<9;i++) {
            int a=123+i%3*70,b=27+i/3*70;
            box(a,b,62,62,8,i==4?LIME:flag?0xff416080:PAPER);
            if(!flag || (i!=4 && i%2!=0))
                label(""+(flag ? 1+i%3 : digits[i]),a+31,b+31,32,flag?PAPER:0xff213b55);
        }
        if(flag) {
            bar(218,111,218,146,4,0xff193447);
            bar(208,146,236,146,4,0xff193447);
            box(219,109,24,18,3,0xffeb594f);
        }
        star(78,90,8,BLUE);star(371,160,5,PAPER);
    }
}
