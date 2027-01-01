package dev.vantage.module.combat;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** How many totems each player popped since they last died. No game classes, so that it can be tested; times are passed in. */
public final class PopCounter {
    /** One player's line: the name as it was at the last pop. */
    public record Entry(UUID id, String name, int pops, long last) {}

    private final Map<UUID, Entry> entries = new HashMap<>();

    /** Counts one pop and returns the player's new total. */
    public int pop(UUID id, String name, long now) {
        Entry was = entries.get(id);
        int n = was == null ? 1 : was.pops + 1;
        entries.put(id, new Entry(id, name, n, now));
        return n;
    }

    /** The player died: their next life starts at zero. */
    public void died(UUID id) {
        entries.remove(id);
    }

    public int pops(UUID id) {
        Entry e = entries.get(id);
        return e == null ? 0 : e.pops;
    }

    /** Drops everyone whose last pop is longer ago than {@code keepMs}. */
    public void forget(long now, long keepMs) {
        entries.values().removeIf(e -> now - e.last > keepMs);
    }

    /** The latest pops first, at most {@code max} players. */
    public List<Entry> latest(int max) {
        List<Entry> out = new ArrayList<>(entries.values());
        out.sort(Comparator.comparingLong(Entry::last).reversed());
        return out.size() > max ? new ArrayList<>(out.subList(0, max)) : out;
    }

    public void clear() {
        entries.clear();
    }
}
