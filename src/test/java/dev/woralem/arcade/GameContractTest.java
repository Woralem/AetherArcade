package dev.woralem.arcade;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

/** Exercise the reflection boundary against the installed mod without booting Minecraft. */
class GameContractTest {
    private Class<?> contract(String path,String fields) throws ReflectiveOperationException {
        Class<?> type=Class.forName("org.trivait.minigamesmod.minigame."+path,false,getClass().getClassLoader());
        for(String name:fields.split(" ")) {
            if(!name.isEmpty()) type.getDeclaredField(name);
        }
        return type;
    }

    @Test void puzzles() throws Exception {
        contract("snake.SnakeScreen","snake food direction gameOver gamePaused score updateCounter");
        contract("sudoku.SudokuScreen","savedGrid savedInitial savedMistakes savedGameOver savedWon savedSolution selectedRow selectedCol highlightedNumber");
        contract("minesweeper.MinesweeperScreen","board cellSize gridX gridY");
        var tiles=contract("game2048.Game2048Screen","grid gameOver won animStartTime score animations animFromGrid");
        assertEquals(long.class,tiles.getDeclaredField("score").getType());
        contract("game2048.Game2048Screen$TileAnim","fromX fromY toX toY value");
    }

    @Test void animatedScreens() throws Exception {
        contract("dino.GoogleDinoScreen","dino objects score speed gameRunning road1X");
        var bubbles=contract("bubbleshooter.BubbleShooterScreen","score board boardOffset projectileActive projectileX projectileY angle currentColor nextColor gameOver effects");
        bubbles.getDeclaredMethod("update",float.class);
        bubbles.getDeclaredMethod("updateAim",int.class,int.class);
        var mino=contract("tetris.mino.Mino","");
        assertEquals(int.class,mino.getDeclaredMethod("getDropOffset").getReturnType());
    }

    @Test void cardsAndStore() throws Exception {
        var cards=contract("solitaire.SolitaireScreen","game selectedColumn selectedIndex selectedFoundation selectedWaste dragging");
        cards.getDeclaredMethod("cardY",int.class,int.class);
        contract("cookieclicker.CookieClickerScreen","cookieWidget cookiesWidgets ticker");
        contract("cookieclicker.gui.CookieWidget","clickEffects");
        contract("cookieclicker.gui.ShopWidget","entries");
        contract("cookieclicker.gui.ShopWidget$ShopEntry","name getCount price");
    }
}
