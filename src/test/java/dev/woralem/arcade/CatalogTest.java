package dev.woralem.arcade;

import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CatalogTest {
    @Test void emptyHasNoSelection() {
        var menu=new Catalog(List.of(),"any");
        assertEquals(-1,menu.selected());
        assertEquals(-1,menu.step(1));
        assertEquals(0,menu.shown());
        assertFalse(menu.select(0));
    }
    @Test void filteredRecentFallsBackToCenter() {
        var menu=new Catalog(List.of("b","c","d"),"a");
        assertEquals(1,menu.selected());
        assertFalse(menu.select(3));
        assertEquals(1,menu.selected());
    }
    @Test void recentFollowsIdAndArrowsWrap() {
        var menu=new Catalog(List.of("c","b","a"),"c");
        assertEquals(0,menu.selected());
        assertEquals(2,menu.step(-1));
        assertEquals(0,menu.step(1));
    }
    @Test void unknownGamesAndPartialLastPage() {
        var menu=new Catalog(IntStream.range(0,14).mapToObj(Integer::toString).toList(),"8");
        assertTrue(menu.paged());
        assertEquals(13,menu.page(1));
        assertEquals(9,menu.first());
        assertEquals(5,menu.shown());
        assertEquals(0,menu.step(1));
        assertEquals(9,menu.shown());
    }
}
