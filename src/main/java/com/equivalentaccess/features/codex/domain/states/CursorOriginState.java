package com.equivalentaccess.features.codex.domain.states;

/** Whether what the mouse holds was just bought, which keeps it from selling on the grid. */
public final class CursorOriginState {
    /** True from a purchase until the mouse is empty or holds something else. */
    private boolean bought;

    /** A purchase put items on the mouse. */
    public void purchased() {
        bought = true;
    }

    /**
     * A click in the menu is over. {@code empty} says the mouse holds nothing now, {@code sameItem}
     * that it holds the kind it held before the click, such as the rest of a stack partly put down.
     */
    public void clicked(boolean empty, boolean sameItem) {
        if (empty || !sameItem) bought = false;
    }

    /** True while the mouse holds what was bought. */
    public boolean bought() {
        return bought;
    }
}
