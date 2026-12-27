package com.equivalentaccess.features.surveyor.client.states;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.surveyor.domain.entities.CompassRowEntity;
import java.util.List;
import java.util.Optional;

/** What the player chose on the compass page, kept while the game runs. */
public final class CompassPageState {
    /** The picked dimension; empty for any. */
    private Optional<String> dimension = Optional.empty();

    /** The picked source; empty for everything. */
    private Optional<String> mod = Optional.empty();

    /** Whether only the player's compasses are listed. */
    private boolean yours;

    /** The one category that is open. */
    private Optional<String> openGroup = Optional.empty();

    /** What was typed in the search box. */
    private String query = "";

    /** The first line of the list that is shown. */
    private int scroll;

    /** The picker that is open. */
    private Optional<Enums.Picker> picker = Optional.empty();

    /** What was typed in the open picker. */
    private String pickerQuery = "";

    /** The first choice of the open picker that is shown. */
    private int pickerScroll;

    /** The place whose price was clicked once. */
    private Optional<String> asking = Optional.empty();

    /** The place whose page is open. */
    private Optional<String> opened = Optional.empty();

    /** The place whose page is open. */
    public Optional<String> opened() {
        return opened;
    }

    /** Shows the page of a place. */
    public void open(String id) {
        opened = Optional.of(id);
        asking = Optional.empty();
        picker = Optional.empty();
    }

    /** Leaves the page of a place. */
    public void back() {
        opened = Optional.empty();
        asking = Optional.empty();
    }

    /** The picked dimension; empty for any. */
    public Optional<String> dimension() {
        return dimension;
    }

    /** The picked source; empty for everything. */
    public Optional<String> mod() {
        return mod;
    }

    /** Whether only the player's compasses are listed. */
    public boolean yours() {
        return yours;
    }

    /** The one category that is open. */
    public Optional<String> openGroup() {
        return openGroup;
    }

    /** What was typed in the search box. */
    public String query() {
        return query;
    }

    /** The first line of the list that is shown. */
    public int scroll() {
        return scroll;
    }

    /** The picker that is open. */
    public Optional<Enums.Picker> picker() {
        return picker;
    }

    /** What was typed in the open picker. */
    public String pickerQuery() {
        return pickerQuery;
    }

    /** The first choice of the open picker that is shown. */
    public int pickerScroll() {
        return pickerScroll;
    }

    /** Whether this place's price was clicked once. */
    public boolean asking(String id) {
        return asking.map(id::equals).orElse(false);
    }

    /** Opens a picker, or closes it when it is the open one. */
    public void togglePicker(Enums.Picker which) {
        picker = picker.equals(Optional.of(which)) ? Optional.empty() : Optional.of(which);
        pickerQuery = "";
        pickerScroll = 0;
        asking = Optional.empty();
    }

    /** Closes the open picker. */
    public void closePicker() {
        picker = Optional.empty();
    }

    /** Narrows the open picker to these words. */
    public void findChoice(String words) {
        if (words.equals(pickerQuery)) return;
        pickerQuery = words;
        pickerScroll = 0;
    }

    /** Moves the open picker's choices. */
    public void scrollPickerBy(int lines, int last) {
        pickerScroll = Math.max(0, Math.min(last, pickerScroll + lines));
    }

    /** Picks a source, dropping a dimension that is not among {@code offered}. */
    public void pickMod(Optional<String> id, List<String> offered) {
        mod = id;
        dimension = dimension.filter(offered::contains);
        picker = Optional.empty();
        restart();
    }

    /** Picks a dimension, or any. */
    public void pickDimension(Optional<String> id) {
        dimension = id;
        picker = Optional.empty();
        restart();
    }

    /** Lists only the player's compasses, or all again. */
    public void toggleYours() {
        yours = !yours;
        picker = Optional.empty();
        restart();
    }

    /** Searches for these words. */
    public void search(String words) {
        if (words.equals(query)) return;
        query = words;
        restart();
    }

    /** Opens a category and closes the one that was open. */
    public void toggleGroup(String category) {
        openGroup =
                openGroup.equals(Optional.of(category)) ? Optional.empty() : Optional.of(category);
        asking = Optional.empty();
    }

    /** Moves the list. */
    public void scrollBy(int lines, int last) {
        scroll = Math.max(0, Math.min(last, scroll + lines));
    }

    /**
     * What a click on a sign asks of the server. The first click on a price only asks the player to
     * click again, and a stored compass is not asked for without {@code room} for it.
     */
    public Optional<Enums.CompassAction> click(CompassRowEntity row, boolean room) {
        boolean agreed = asking(row.id());
        asking = Optional.empty();
        return switch (row.standing()) {
            case STORED -> Optional.of(Enums.CompassAction.TAKE).filter(take -> room);
            case CARRIED -> Optional.of(Enums.CompassAction.RETURN);
            case FOR_SALE -> {
                if (agreed) yield Optional.of(Enums.CompassAction.BUY);
                asking = Optional.of(row.id());
                yield Optional.empty();
            }
        };
    }

    /** Goes back to the top of the list. */
    private void restart() {
        opened = Optional.empty();
        scroll = 0;
        asking = Optional.empty();
    }
}
