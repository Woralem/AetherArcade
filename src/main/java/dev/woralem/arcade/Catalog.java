package dev.woralem.arcade;

import java.util.List;

/** Indices refer to the original, already filtered order. */
final class Catalog {
    static final int PAGE = 9;
    private final int count;
    private int index;

    Catalog(List<String> visible, String recent) {
        count = visible.size();
        int found = visible.indexOf(recent);
        index = found >= 0 ? found : count == 0 ? -1 : count / 2;
    }

    int selected() { return index; }
    int first() { return Math.max(0, index / PAGE * PAGE); }
    int shown() { return Math.min(PAGE, count - first()); }
    boolean paged() { return count > PAGE; }
    boolean select(int next) {
        if (next < 0 || next >= count) return false;
        index = next;
        return true;
    }
    int step(int delta) {
        if (count != 0) index = Math.floorMod(index + delta, count);
        return index;
    }
    int page(int delta) {
        if (paged()) {
            int pages = (count + PAGE - 1) / PAGE;
            index = Math.min(count - 1, Math.floorMod(index / PAGE + delta, pages) * PAGE + index % PAGE);
        }
        return index;
    }
}
