package com.equivalentaccess.features.skills.client.states;

import com.equivalentaccess.features.skills.domain.entities.SchoolViewEntity;
import java.util.List;
import java.util.Optional;

/** Which school, rank and card the Skills page shows; kept while the window is closed. */
public final class SkillsPageState {
    /** The school shown, empty on the wheel. */
    private Optional<String> school = Optional.empty();

    /** The school the wheel's middle tells of. */
    private String pointed = "";

    /** The rank shown. */
    private int rank;

    /** The skill or seal whose card is open. */
    private Optional<String> card = Optional.empty();

    /** Where the list of what an open seal unlocks starts in the panel. */
    private int listTop;

    /** How many rows of that list fit. */
    private int listRows;

    /** Where the list of what an open seal unlocks starts. */
    public int listTop() {
        return listTop;
    }

    /** How many rows of that list fit. */
    public int listRows() {
        return listRows;
    }

    /** Takes where the list starts and how many rows fit, which depends on how the text wraps. */
    public void list(int top, int rows) {
        listTop = top;
        listRows = rows;
    }

    /** The skill or seal whose purchase waits for a second press, empty when none. */
    private String confirming = "";

    /** The first line shown of what the panel says. */
    private int textScroll;

    /** The news to show, such as a rank that opened, and until when. */
    private String banner = "";

    /** When the news goes away, in milliseconds. */
    private long bannerEnds;

    /** Whether the purchase of this skill or seal waits for a second press. */
    public boolean confirming(String target) {
        return confirming.equals(target);
    }

    /** Asks for a second press before this purchase; empty takes the question back. */
    public void confirm(String target) {
        confirming = target;
    }

    /**
     * The first line shown of the panel's text, of {@code count} lines of which {@code shown} fit.
     */
    public int textScroll(int count, int shown) {
        textScroll = Math.max(0, Math.min(textScroll, count - shown));
        return textScroll;
    }

    /** Scrolls the panel's text. */
    public void scrollText(int rows) {
        textScroll = Math.max(0, textScroll + rows);
    }

    /** Opens another skill or seal, or none, from the top and with nothing waiting. */
    private void turnTo(Optional<String> next) {
        card = next;
        confirming = "";
        textScroll = 0;
    }

    /** Shows that the rank of this number opened, closing its seal's card. */
    public void announce(int opened, long until) {
        banner = Integer.toString(opened);
        bannerEnds = until;
        if (card.equals(Optional.of("#" + opened))) turnTo(Optional.empty());
    }

    /** The number of the rank that just opened, while the news is shown. */
    public Optional<Integer> opened(long now) {
        return banner.isEmpty() || now >= bannerEnds
                ? Optional.empty()
                : Optional.of(Integer.parseInt(banner));
    }

    /** What is being searched for, empty while the search is closed. */
    private Optional<String> query = Optional.empty();

    /** The first result shown. */
    private int scroll;

    /** What is being searched for. */
    public Optional<String> query() {
        return query;
    }

    /** The first result shown, within {@code count} results of which {@code shown} fit. */
    public int scroll(int count, int shown) {
        scroll = Math.max(0, Math.min(scroll, count - shown));
        return scroll;
    }

    /** Scrolls the results. */
    public void scrollBy(int rows) {
        scroll = Math.max(0, scroll + rows);
    }

    /** Opens the search or changes what it looks for. */
    public void search(String words) {
        query = Optional.of(words);
        turnTo(Optional.empty());
        scroll = 0;
    }

    /** Closes the search. */
    public void closeSearch() {
        query = Optional.empty();
    }

    /** Turns to a found skill and opens its card. */
    public void show(SchoolViewEntity found, int foundRank, String skill) {
        open(found);
        rank = foundRank;
        turnTo(Optional.of(skill));
        query = Optional.empty();
    }

    /** What the keyboard is on, as "kind:key"; empty while the mouse is in use. */
    private Optional<String> focus = Optional.empty();

    /** What the keyboard is on. */
    public Optional<String> focus() {
        return focus;
    }

    /** Puts the keyboard on something, or takes it off the page. */
    public void focus(Optional<String> next) {
        focus = next;
    }

    /** The school shown, when it is still offered. */
    public Optional<SchoolViewEntity> school(List<SchoolViewEntity> schools) {
        return school.flatMap(id -> schools.stream().filter(s -> s.id().equals(id)).findFirst());
    }

    /** The rank shown, within what the school has. */
    public int rank(SchoolViewEntity shown) {
        return Math.max(0, Math.min(rank, shown.ranks().size() - 1));
    }

    /** The skill or seal whose card is open. */
    public Optional<String> card() {
        return card;
    }

    /** The school the wheel's middle tells of: the last pointed at, or the first. */
    public Optional<SchoolViewEntity> pointed(List<SchoolViewEntity> schools) {
        return schools.stream()
                .filter(s -> s.id().equals(pointed))
                .findFirst()
                .or(() -> schools.stream().findFirst());
    }

    /** Tells of this school in the wheel's middle. */
    public void point(String id) {
        pointed = id;
    }

    /** Turns to a school, at the highest rank open to the player. */
    public void open(SchoolViewEntity next) {
        banner = "";
        query = Optional.empty();
        school = Optional.of(next.id());
        pointed = next.id();
        int open = 0;
        for (int i = 0; i < next.ranks().size() && next.ranks().get(i).open(); i++) open = i;
        rank = open;
        turnTo(Optional.empty());
    }

    /** Turns to a rank of the school shown. */
    public void show(int next) {
        rank = next;
        turnTo(Optional.empty());
    }

    /** Opens the card of a skill or seal, or closes it when it is open. */
    public void toggle(String target) {
        turnTo(card.equals(Optional.of(target)) ? Optional.empty() : Optional.of(target));
    }

    /** Closes the card, leaving the rank shown. */
    public void closeCard() {
        turnTo(Optional.empty());
    }

    /** Returns to the wheel of every school, closing whatever is open. */
    public void home() {
        school = Optional.empty();
        turnTo(Optional.empty());
        query = Optional.empty();
    }

    /** Back one step: the card closes, or the wheel returns. */
    public boolean back() {
        if (query.isPresent()) {
            query = Optional.empty();
            return true;
        }
        if (card.isPresent()) {
            turnTo(Optional.empty());
            return true;
        }
        if (school.isEmpty()) return false;
        school = Optional.empty();
        return true;
    }
}
