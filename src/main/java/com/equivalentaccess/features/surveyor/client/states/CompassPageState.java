package com.equivalentaccess.features.surveyor.client.states;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.surveyor.domain.entities.CompassRowEntity;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

/** What the player chose on the compass page, kept while the game runs. */
public final class CompassPageState {
    /** The dimension whose ribbon is lit, empty for every one. */
    private Optional<String> dimension = Optional.empty();

    /** The mod whose ribbon is lit, empty for every one. */
    private Optional<String> mod = Optional.empty();

    /** Whether only the player's compasses show. */
    private boolean yours;

    /** The categories folded away. */
    private final Set<String> folded = new HashSet<>();

    /** The words searched for. */
    private String query = "";

    /** The first line shown. */
    private int scroll;

    /** The place whose price was clicked once. */
    private Optional<String> asking = Optional.empty();

    /** The place whose page is open. */
    private Optional<String> opened = Optional.empty();

    /** The place whose page is open, empty on the list. */
    public Optional<String> opened() {
        return opened;
    }

    /** Opens a place's page. */
    public void open(String id) {
        opened = Optional.of(id);
        asking = Optional.empty();
    }

    /** Goes back to the list. */
    public void back() {
        opened = Optional.empty();
        asking = Optional.empty();
    }

    /** The lit dimension. */
    public Optional<String> dimension() {
        return dimension;
    }

    /** The lit mod. */
    public Optional<String> mod() {
        return mod;
    }

    /** Whether only owned compasses show. */
    public boolean yours() {
        return yours;
    }

    /** The folded categories. */
    public Set<String> folded() {
        return Set.copyOf(folded);
    }

    /** The search words. */
    public String query() {
        return query;
    }

    /** The first line shown. */
    public int scroll() {
        return scroll;
    }

    /** Whether this place waits for a second click to be bought. */
    public boolean asking(String id) {
        return asking.map(id::equals).orElse(false);
    }

    /** Lights a dimension, or puts it out when it was lit; leaves the player's own list. */
    public void pickDimension(String id) {
        dimension = dimension.map(id::equals).orElse(false) ? Optional.empty() : Optional.of(id);
        yours = false;
        restart();
    }

    /** Lights a mod, or puts it out when it was lit; leaves the player's own list. */
    public void pickMod(String id) {
        mod = mod.map(id::equals).orElse(false) ? Optional.empty() : Optional.of(id);
        yours = false;
        restart();
    }

    /** Shows the player's compasses of every dimension and mod, or leaves that list. */
    public void pickYours() {
        yours = !yours;
        dimension = Optional.empty();
        mod = Optional.empty();
        restart();
    }

    /** Takes new search words. */
    public void search(String words) {
        if (words.equals(query)) return;
        query = words;
        restart();
    }

    /** Folds a category away, or opens it. */
    public void fold(String category) {
        if (!folded.remove(category)) folded.add(category);
        asking = Optional.empty();
    }

    /** Moves the list, staying between its first line and {@code last}. */
    public void scrollBy(int lines, int last) {
        scroll = Math.max(0, Math.min(last, scroll + lines));
    }

    /**
     * What a click on a sign asks of the server. The first click on a price only asks the player to
     * click again.
     */
    public Optional<Enums.CompassAction> click(CompassRowEntity row) {
        boolean agreed = asking(row.id());
        asking = Optional.empty();
        return switch (row.standing()) {
            case STORED -> Optional.of(Enums.CompassAction.TAKE);
            case CARRIED -> Optional.of(Enums.CompassAction.RETURN);
            case FOR_SALE -> {
                if (agreed) yield Optional.of(Enums.CompassAction.BUY);
                asking = Optional.of(row.id());
                yield Optional.empty();
            }
        };
    }

    /** Goes back to the top and forgets a pending purchase. */
    private void restart() {
        opened = Optional.empty();
        scroll = 0;
        asking = Optional.empty();
    }
}
