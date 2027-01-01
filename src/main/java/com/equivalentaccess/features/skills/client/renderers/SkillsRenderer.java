package com.equivalentaccess.features.skills.client.renderers;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.codex.client.screens.CodexHostScreen;
import com.equivalentaccess.features.codex.data.parsers.ItemStackParser;
import com.equivalentaccess.features.codex.domain.entities.CodexThemeEntity;
import com.equivalentaccess.features.economy.domain.parsers.KilledStatParser;
import com.equivalentaccess.features.economy.domain.parsers.MinedStatParser;
import com.equivalentaccess.features.economy.game.formatters.CoinLabelsFormatter;
import com.equivalentaccess.features.skills.client.calculators.ChipFlowCalculator;
import com.equivalentaccess.features.skills.client.calculators.NeedCalculator;
import com.equivalentaccess.features.skills.client.calculators.PanelScrollCalculator;
import com.equivalentaccess.features.skills.client.calculators.SkillsLayoutCalculator;
import com.equivalentaccess.features.skills.client.entities.ChipSpotEntity;
import com.equivalentaccess.features.skills.client.entities.SearchResultEntity;
import com.equivalentaccess.features.skills.client.entities.SkillCardEntity;
import com.equivalentaccess.features.skills.client.entities.SkillTargetEntity;
import com.equivalentaccess.features.skills.client.states.SkillsPageState;
import com.equivalentaccess.features.skills.domain.entities.NeedEntity;
import com.equivalentaccess.features.skills.domain.entities.RankViewEntity;
import com.equivalentaccess.features.skills.domain.entities.SchoolViewEntity;
import com.equivalentaccess.features.skills.domain.entities.SkillEffectEntity;
import com.equivalentaccess.features.skills.domain.entities.SkillViewEntity;
import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import com.equivalentaccess.shared.text.formatters.NumberFormatter;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Draws the wheel, a rank's ring, the rank tabs, the arrows and the card. */
public final class SkillsRenderer {
    /** Turns a pack's icons into stacks. */
    private final ItemStackParser stacks = new ItemStackParser();

    /** The wheel: a spoke a school showing its ranks reached, and the pointed one named below. */
    public void wheel(
            CodexHostScreen host,
            GuiGraphics g,
            List<SchoolViewEntity> schools,
            SchoolViewEntity pointed,
            List<SkillTargetEntity> targets) {
        CodexThemeEntity theme = host.theme();
        sprite(host, g, "window", 0, 0, 180, 216);
        text(host, g, words("title"), 12, 10, theme.title());
        money(host, g);
        Component reached = fit(host, reachedRank(pointed), 160);
        int cx = SkillsLayoutCalculator.WHEEL_X;
        int cy = SkillsLayoutCalculator.WHEEL_Y;
        centred(host, g, fit(host, pointed.name(), 160), cx, 25, theme.title());
        centred(host, g, reached, cx, 36, theme.muted());
        circle(host, g, cx, cy, SkillsLayoutCalculator.WHEEL_RADIUS, theme.title());
        for (int i = 0; i < schools.size(); i++) spoke(host, g, schools, i);
        for (SkillTargetEntity target : targets) {
            if (target.kind() == Enums.SkillTarget.SEARCH) {
                magnifier(host, g, target);
                continue;
            }
            SchoolViewEntity school =
                    schools.stream()
                            .filter(s -> s.id().equals(target.key()))
                            .findFirst()
                            .orElseThrow();
            boolean on = school.id().equals(pointed.id());
            sprite(host, g, on ? "node_owned" : "node_open", target);
            icon(host, g, school.iconJson(), target);
            school.tierShare().ifPresent(share -> sides(host, g, school.color(), share, target));
            if (school.hasSomethingToBuy(host.balance())) {
                dot(host, g, target.x() + target.width(), target.y());
            }
        }
        hub(host, g, pointed);
    }

    /**
     * Both sides of a school's box, lit from the foot by the share of ranks reached. A light edge
     * on top keeps a dark colour visible.
     */
    private void sides(
            CodexHostScreen host, GuiGraphics g, int color, double share, SkillTargetEntity at) {
        int height = (int) Math.round((at.height() - 4) * share);
        if (height <= 0) return;
        int top = at.y() + at.height() - 2 - height;
        for (int x : new int[] {at.x() + 1, at.x() + at.width() - 3}) {
            g.setColor(
                    (color >> 16 & 255) / 255f, (color >> 8 & 255) / 255f, (color & 255) / 255f, 1);
            sprite(host, g, "tier", x, top, 2, height);
            g.setColor(1, 1, 1, 1);
            fill(host, g, x, top, 2, 1, host.theme().text());
        }
    }

    /** A school's line from the middle, filled with its colour by the share of skills owned. */
    private void spoke(
            CodexHostScreen host, GuiGraphics g, List<SchoolViewEntity> schools, int index) {
        SchoolViewEntity school = schools.get(index);
        double angle = 2 * Math.PI * index / schools.size() - Math.PI / 2;
        int from = 23;
        int to = SkillsLayoutCalculator.WHEEL_RADIUS - 12;
        double owned = from + (to - from) * school.share();
        for (int at = from; at < to; at++) {
            int x = (int) Math.round(SkillsLayoutCalculator.WHEEL_X + at * Math.cos(angle));
            int y = (int) Math.round(SkillsLayoutCalculator.WHEEL_Y + at * Math.sin(angle));
            fill(host, g, x - 1, y - 1, 3, 3, at < owned ? school.color() : host.theme().line());
        }
    }

    /** The pointed school's icon and owned count, in the middle of the wheel. */
    private void hub(CodexHostScreen host, GuiGraphics g, SchoolViewEntity pointed) {
        int cx = SkillsLayoutCalculator.WHEEL_X;
        int y = SkillsLayoutCalculator.WHEEL_Y - 20;
        sprite(host, g, "node_open", cx - 20, y, 40, 40);
        icon(host, g, pointed.iconJson(), cx - 8, y + 6);
        centred(host, g, owned(pointed), cx, y + 26, host.theme().text());
    }

    /** The name of the highest rank reached in order, or that the school is not begun. */
    private static String reachedRank(SchoolViewEntity school) {
        int reached = school.reached();
        return reached == 0
                ? words("not_begun").getString()
                : school.ranks().get(reached - 1).name();
    }

    /** One rank: its ring with a line to each skill, the rank tabs and the arrows. */
    public void ring(
            CodexHostScreen host,
            GuiGraphics g,
            SchoolViewEntity school,
            int index,
            List<SchoolViewEntity> schools,
            List<SkillTargetEntity> targets) {
        CodexThemeEntity theme = host.theme();
        RankViewEntity rank = school.ranks().get(index);
        sprite(host, g, "window", 0, 0, 180, 216);
        text(host, g, fit(host, school.name(), 66), 31, 10, theme.title());
        money(host, g);
        int cx = SkillsLayoutCalculator.RING_X;
        int cy = SkillsLayoutCalculator.RING_Y;
        int radius = SkillsLayoutCalculator.RADIUS;
        centred(host, g, fit(host, rank.name(), 160), cx, 40, theme.muted());
        circle(host, g, cx, cy, radius, rank.open() ? rank.color() : theme.line());
        spokes(host, g, school, rank, targets);
        for (SkillTargetEntity target : targets) {
            switch (target.kind()) {
                case SEAL -> seal(host, g, rank, target);
                case SKILL ->
                        rank.skills().stream()
                                .filter(s -> s.id().equals(target.key()))
                                .findFirst()
                                .ifPresent(s -> skill(host, g, s, target));
                case BACK -> {
                    sprite(host, g, "node_open", target);
                    icon(host, g, school.iconJson(), target.centreX() - 8, target.y() + 6);
                    centred(host, g, owned(rank), cx, target.y() + 24, theme.text());
                }
                case RANK -> tab(host, g, school, Integer.parseInt(target.key()), index, target);
                case PREVIOUS, NEXT ->
                        schools.stream()
                                .filter(s -> s.id().equals(target.key()))
                                .findFirst()
                                .ifPresent(s -> arrow(host, g, s, target));
                case HOME -> home(host, g, target);
                case SEARCH -> magnifier(host, g, target);
                case SCHOOL, BUTTON, RESULT, OTHER_SCHOOL, EXTRA, CLOSE -> {}
                case UNLOCK -> {}
            }
        }
    }

    /** An arrow to another school: its icon, on the side of the arrow that points to it. */
    private void arrow(
            CodexHostScreen host, GuiGraphics g, SchoolViewEntity school, SkillTargetEntity at) {
        boolean before = at.kind() == Enums.SkillTarget.PREVIOUS;
        sprite(host, g, "button", at);
        icon(host, g, school.iconJson(), before ? at.x() + 11 : at.x() + 3, at.y() + 3);
        int tip = before ? at.x() + 4 : at.x() + at.width() - 8;
        text(
                host,
                g,
                Component.literal(before ? "<" : ">"),
                tip,
                at.y() + 7,
                host.theme().tabText());
    }

    /** The button back to every school, drawn as a small wheel. */
    private void home(CodexHostScreen host, GuiGraphics g, SkillTargetEntity at) {
        sprite(host, g, "button", at);
        int color = host.theme().tabText();
        circle(host, g, at.centreX(), at.centreY(), 4, color);
        for (int i = 0; i < 6; i++) {
            double angle = Math.PI / 3 * i;
            for (int reach = 0; reach < 4; reach++) {
                int x = (int) Math.round(at.centreX() + reach * Math.sin(angle));
                int y = (int) Math.round(at.centreY() + reach * Math.cos(angle));
                fill(host, g, x, y, 1, 1, color);
            }
        }
    }

    /** A line from the middle to each skill, in the school's colour once it is the player's. */
    private void spokes(
            CodexHostScreen host,
            GuiGraphics g,
            SchoolViewEntity school,
            RankViewEntity rank,
            List<SkillTargetEntity> targets) {
        for (SkillTargetEntity target : targets) {
            if (target.kind() != Enums.SkillTarget.SKILL) continue;
            boolean mine =
                    rank.skills().stream()
                            .anyMatch(s ->
                                    s.id().equals(target.key())
                                            && s.state() == Enums.SkillState.OWNED);
            double dx = target.centreX() - SkillsLayoutCalculator.RING_X;
            double dy = target.centreY() - SkillsLayoutCalculator.RING_Y;
            double length = Math.hypot(dx, dy);
            int width = mine ? 2 : 1;
            for (int at = SkillsLayoutCalculator.HUB; at < length; at++) {
                int x = (int) Math.round(SkillsLayoutCalculator.RING_X + dx * at / length);
                int y = (int) Math.round(SkillsLayoutCalculator.RING_Y + dy * at / length);
                fill(host, g, x, y, width, width, mine ? school.color() : host.theme().line());
            }
        }
    }

    /** How many skills of one rank are the player's, as "4/11". */
    private static Component owned(RankViewEntity rank) {
        long mine = rank.skills().stream().filter(s -> s.state() == Enums.SkillState.OWNED).count();
        return Component.literal(mine + "/" + rank.skills().size());
    }

    /** How many skills of the school are the player's, as "1/6". */
    private static Component owned(SchoolViewEntity school) {
        return Component.literal(school.owned() + "/" + school.total());
    }

    /** A frame around the skill or seal the panel tells of. */
    public void selected(
            CodexHostScreen host, GuiGraphics g, String open, List<SkillTargetEntity> targets) {
        targets.stream()
                .filter(t -> t.key().equals(open))
                .filter(t ->
                        t.kind() == Enums.SkillTarget.SKILL || t.kind() == Enums.SkillTarget.SEAL)
                .findFirst()
                .ifPresent(t -> frame(host, g, t, host.theme().good()));
    }

    /** The panel beside the window: its header, badges, text, needs and button. */
    public void panel(
            CodexHostScreen host,
            GuiGraphics g,
            SkillCardEntity card,
            String other,
            SkillsPageState state) {
        int x = SkillsLayoutCalculator.PANEL_X;
        int foot = SkillsLayoutCalculator.BUTTON_Y;
        g.pose().pushPose();
        g.pose().translate(0, 0, 300);
        sprite(host, g, "window", x, 0, Constants.Skills.PANEL_WIDTH, 216);
        header(host, g, card, other);
        badges(host, g, card);
        int below = card.extra().isEmpty() ? foot : foot - 17;
        int needs = below - 4 - needsHeight(host, card);
        if (card.seal()) {
            unlocks(host, g, card, state);
        } else {
            body(host, g, card, state, needs - 5);
        }
        needs(host, g, card, needs);
        buttons(host, g, card);
        g.pose().popPose();
    }

    /** The picture in a frame, the name, where it belongs and the school's colour under them. */
    private void header(CodexHostScreen host, GuiGraphics g, SkillCardEntity card, String other) {
        CodexThemeEntity theme = host.theme();
        int x = SkillsLayoutCalculator.PANEL_X;
        sprite(host, g, "node_owned", x + 6, 7, 26, 26);
        String picture =
                card.iconJson().equals(Constants.Skills.SEAL_ICON)
                        ? stackJson(theme.icon("seal", Constants.Skills.SEAL_ICON))
                        : card.iconJson();
        scaledIcon(host, g, picture, x + 9, 10, 20);
        Component title = fit(host, card.title(), 80).copy().withStyle(ChatFormatting.BOLD);
        text(host, g, title, x + 36, 11, theme.title());
        text(host, g, Component.literal("\u00d7"), x + 122, 8, theme.muted());
        String where = card.seal() ? card.schoolName() : card.rankName();
        if (card.seal() && card.button() == Enums.CardButton.OWNED) {
            where = words("open_rank").getString();
        }
        if (!card.other().isEmpty()) where = "+ " + other;
        text(host, g, fit(host, where, 86), x + 36, 23, theme.muted());
        fill(host, g, x + 6, 36, 124, 2, card.color());
        fill(host, g, x + 6, 38, 124, 1, theme.line());
    }

    /**
     * The price while it is still to pay, and the note with its picture: beside the price, or on
     * lines of its own under it when it is too long for that, so that it is never cut.
     */
    private void badges(CodexHostScreen host, GuiGraphics g, SkillCardEntity card) {
        int x = SkillsLayoutCalculator.PANEL_X + 6;
        int end = x + 124;
        int y = 43;
        if (priced(card)) {
            Component price = price(card);
            int width = host.font().width(price) + 10;
            sprite(host, g, "node_open", x, y, width, 15);
            int color =
                    card.button() == Enums.CardButton.NEED
                            ? host.theme().bad()
                            : host.theme().balance();
            text(host, g, price, x + 5, 47, color);
            x += width + 4;
        }
        if (card.note().isEmpty()) return;
        String picture = card.text().noteIconJson();
        int words = host.font().width(card.note());
        boolean beside = x + words + 10 <= end;
        if (!beside && priced(card)) y = 60;
        if (!beside) x = SkillsLayoutCalculator.PANEL_X + 6;
        boolean pictured = !picture.isEmpty() && x + words + 22 <= end;
        if (!beside) pictured = !picture.isEmpty();
        int indent = pictured ? 17 : 5;
        List<FormattedCharSequence> lines =
                host.font().split(Component.literal(card.note()), end - x - indent - 5);
        int width = beside ? Math.min(end - x, words + indent + 5) : end - x;
        sprite(host, g, "node_open", x, y, width, 6 + 9 * lines.size());
        if (pictured) scaledIcon(host, g, picture, x + 3, y + 2, 11);
        for (int i = 0; i < lines.size(); i++) {
            g.drawString(
                    host.font(),
                    lines.get(i),
                    host.left() + x + indent,
                    host.top() + y + 4 + 9 * i,
                    host.theme().text(),
                    false);
        }
    }

    /** Whether the price is still to pay, and so shown. */
    private static boolean priced(SkillCardEntity card) {
        return card.button() != Enums.CardButton.OWNED && card.button() != Enums.CardButton.EARN;
    }

    /** The price as the panel says it. */
    private Component price(SkillCardEntity card) {
        return card.price() == 0 ? words("free") : CoinLabelsFormatter.component(card.price());
    }

    /** Where the panel's text starts: lower when the note took lines of its own. */
    private int bodyTop(CodexHostScreen host, SkillCardEntity card) {
        int top = SkillsLayoutCalculator.BODY_TOP;
        if (card.note().isEmpty()) return top;
        int x = 6 + (priced(card) ? host.font().width(price(card)) + 14 : 0);
        if (x + host.font().width(card.note()) + 10 <= 130) return top;
        int indent = card.text().noteIconJson().isEmpty() ? 5 : 17;
        int lines = host.font().split(Component.literal(card.note()), 124 - indent - 5).size();
        // under the price the whole row is added, and without one only what is over one line
        return top + (priced(card) ? 8 + 9 * lines : 9 * (lines - 1));
    }

    /**
     * One row of the panel's text.
     *
     * @param icon the stack drawn before it, empty for none
     * @param indent how far from the panel's edge its words start
     * @param boxed whether it lies in the chant's box
     */
    private record Row(
            FormattedCharSequence words,
            int color,
            int indent,
            int height,
            String icon,
            boolean boxed) {}

    /** A gap, inside the box or outside it. */
    private static Row gap(int height, boolean boxed) {
        return new Row(FormattedCharSequence.EMPTY, 0, 0, height, "", boxed);
    }

    /** The effect lines, or the description when there are none, and the chant in its box. */
    private static List<Row> written(CodexHostScreen host, SkillCardEntity card) {
        CodexThemeEntity theme = host.theme();
        List<Row> rows = new ArrayList<>();
        for (SkillEffectEntity effect : card.text().effects()) {
            String icon = effect.iconJson();
            for (var words : host.font().split(written(effect.text()), 108)) {
                rows.add(new Row(words, theme.text(), 22, 9, icon, false));
                icon = "";
            }
            rows.add(gap(4, false));
        }
        if (card.text().effects().isEmpty() && !card.text().description().isEmpty()) {
            for (var words : host.font().split(written(card.text().description()), 120)) {
                rows.add(new Row(words, theme.text(), 6, 9, "", false));
            }
            rows.add(gap(4, false));
        }
        if (card.text().chant().isEmpty()) return rows;
        Component chant =
                Component.literal("\"")
                        .append(written(card.text().chant()))
                        .append("\"")
                        .withStyle(ChatFormatting.ITALIC);
        rows.add(gap(3, true));
        for (var words : host.font().split(chant, 112)) {
            rows.add(new Row(words, theme.muted(), 12, 9, "", true));
        }
        rows.add(gap(3, true));
        return rows;
    }

    /** The rows that fit between the badges and {@code bottom}, from where they are scrolled. */
    private void body(
            CodexHostScreen host,
            GuiGraphics g,
            SkillCardEntity card,
            SkillsPageState state,
            int bottom) {
        CodexThemeEntity theme = host.theme();
        int x = SkillsLayoutCalculator.PANEL_X;
        List<Row> rows = written(host, card);
        int top = bodyTop(host, card);
        int last =
                PanelScrollCalculator.lastFitting(
                        rows.stream().map(Row::height).toList(), bottom - top);
        int first = state.textScroll(rows.size(), last);
        int end = first;
        int boxTop = -1;
        int boxBottom = -1;
        for (int y = top; end < rows.size() && y + rows.get(end).height() <= bottom; end++) {
            if (rows.get(end).boxed()) {
                if (boxTop < 0) boxTop = y;
                boxBottom = y + rows.get(end).height();
            }
            y += rows.get(end).height();
        }
        if (boxTop >= 0) {
            g.blitSprite(
                    ModIdFormatter.id("codex/paper"),
                    host.left() + x + 6,
                    host.top() + boxTop,
                    124,
                    boxBottom - boxTop);
            fill(host, g, x + 6, boxTop, 2, boxBottom - boxTop, card.color());
        }
        int y = top;
        for (int i = first; i < end; i++) {
            Row row = rows.get(i);
            if (!row.icon().isEmpty()) scaledIcon(host, g, row.icon(), x + 6, y - 2, 12);
            g.drawString(
                    host.font(),
                    row.words(),
                    host.left() + x + row.indent(),
                    host.top() + y,
                    row.color(),
                    false);
            y += row.height();
        }
        if (first > 0) {
            text(host, g, Component.literal("\u25b2"), x + 127, top - 2, theme.muted());
        }
        if (end < rows.size()) {
            text(host, g, Component.literal("\u25bc"), x + 127, bottom - 7, theme.muted());
        }
    }

    /** An item drawn {@code size} pixels wide and high. */
    private void scaledIcon(
            CodexHostScreen host, GuiGraphics g, String json, int x, int y, int size) {
        g.pose().pushPose();
        g.pose().translate(host.left() + x, host.top() + y, 0);
        g.pose().scale(size / 16f, size / 16f, 1);
        Optional.ofNullable(host.minecraft().level)
                .flatMap(level -> stacks.resolve(level.registryAccess(), json))
                .ifPresent((ItemStack stack) -> g.renderItem(stack, 0, 0));
        g.pose().popPose();
    }

    /** A pack's text: translated when it is a language key, else as written. */
    private static Component written(String text) {
        return Language.getInstance().has(text)
                ? Component.translatable(text)
                : Component.literal(text);
    }

    /** Where a seal's list starts: under what the pack says of the rank. */
    public int listTop(CodexHostScreen host, SkillCardEntity card) {
        String words = card.text().description();
        int lines = words.isEmpty() ? 0 : host.font().split(written(words), 120).size();
        return bodyTop(host, card) + 9 * lines + (lines == 0 ? 0 : 4);
    }

    /** How many rows of a seal's list fit above its requirements. */
    public int rows(CodexHostScreen host, SkillCardEntity card) {
        int bottom = SkillsLayoutCalculator.BUTTON_Y - 8 - needsHeight(host, card);
        return Math.max(0, (bottom - listTop(host, card)) / SkillsLayoutCalculator.ROW);
    }

    /** What the pack says of a rank, then a row for each skill it opens. */
    private void unlocks(
            CodexHostScreen host, GuiGraphics g, SkillCardEntity card, SkillsPageState state) {
        CodexThemeEntity theme = host.theme();
        int x = SkillsLayoutCalculator.PANEL_X + 6;
        String words = card.text().description();
        if (!words.isEmpty()) {
            int y = bodyTop(host, card);
            for (FormattedCharSequence line : host.font().split(written(words), 120)) {
                g.drawString(
                        host.font(), line, host.left() + x, host.top() + y, theme.text(), false);
                y += 9;
            }
        }
        int top = state.listTop();
        int shown = state.listRows();
        int first = state.textScroll(card.unlocks().size(), shown);
        for (int i = first; i < Math.min(card.unlocks().size(), first + shown); i++) {
            SkillViewEntity skill = card.unlocks().get(i);
            boolean mine = skill.state() == Enums.SkillState.OWNED;
            int y = top + SkillsLayoutCalculator.ROW * (i - first);
            sprite(host, g, mine ? "node_owned" : "node_open", x, y, 124, 11);
            smallIcon(host, g, skill.iconJson(), x + 2, y + 2);
            text(host, g, fit(host, skill.name(), 98), x + 13, y + 2, theme.text());
            if (mine) text(host, g, Component.literal("\u2714"), x + 114, y + 2, theme.good());
        }
        if (first > 0) {
            text(host, g, Component.literal("\u25b2"), x + 121, top - 8, theme.muted());
        }
        if (first + shown < card.unlocks().size()) {
            int y = top + SkillsLayoutCalculator.ROW * shown - 2;
            text(host, g, Component.literal("\u25bc"), x + 121, y, theme.muted());
        }
    }

    /** The button's words: when something is missing, what, if one thing and its name fits. */
    private Component label(CodexHostScreen host, SkillCardEntity card) {
        return switch (card.button()) {
            case BUY -> words("buy");
            case OWNED -> words("owned");
            case EARN -> words("earn");
            case GO_SEAL -> words("go_seal");
            case NEED ->
                    words(
                            "need_coins",
                            CoinLabelsFormatter.component(card.price() - host.balance()));
            case LOCKED -> missing(host, card.lines());
        };
    }

    /** "Need proficiency", or how many things are missing. */
    private Component missing(CodexHostScreen host, List<NeedEntity> lines) {
        List<NeedEntity> unmet = lines.stream().filter(need -> !need.met()).toList();
        if (unmet.isEmpty()) return words("locked");
        if (unmet.size() == 1) {
            NeedEntity need = unmet.get(0);
            String name = name(need);
            // "Water proficiency" is said as "proficiency": the school is the page's
            if (need.subject().equals("fact")) {
                name = name.substring(name.lastIndexOf(' ') + 1).toLowerCase(Locale.ROOT);
            }
            Component one = words("need_one", name);
            if (host.font().width(one) <= 118) return one;
        }
        return words("missing", unmet.size());
    }

    /** The pack's button and the panel's. */
    private void buttons(CodexHostScreen host, GuiGraphics g, SkillCardEntity card) {
        CodexThemeEntity theme = host.theme();
        int x = SkillsLayoutCalculator.PANEL_X;
        int foot = SkillsLayoutCalculator.BUTTON_Y;
        if (!card.extra().isEmpty()) {
            sprite(host, g, "button", x + 6, foot - 17, 124, 14);
            centred(host, g, fit(host, card.extra(), 118), x + 68, foot - 14, theme.tabText());
        }
        boolean press =
                card.button() == Enums.CardButton.BUY || card.button() == Enums.CardButton.GO_SEAL;
        sprite(host, g, press ? "button" : "button_off", x + 6, foot, 124, 14);
        centred(
                host,
                g,
                label(host, card),
                x + 68,
                foot + 3,
                press ? theme.tabText() : theme.muted());
    }

    /** The news of a rank that just opened, under the middle of the ring. */
    public void banner(CodexHostScreen host, GuiGraphics g, int rank) {
        Component news = words("opened", Constants.Skills.NUMERALS.get(rank));
        int width = host.font().width(news) + 10;
        int x = SkillsLayoutCalculator.RING_X - width / 2;
        int y = SkillsLayoutCalculator.RING_Y + SkillsLayoutCalculator.HUB + 4;
        g.pose().pushPose();
        g.pose().translate(0, 0, 250);
        sprite(host, g, "middle", x, y, width, 16);
        text(host, g, news, x + 5, y + 4, host.theme().ink());
        g.pose().popPose();
    }

    /** The words before a met requirement's chip ends: its icon, its name and a check. */
    private static int chipWidth(CodexHostScreen host, NeedEntity need) {
        return Math.min(124, host.font().width(name(need)) + 25);
    }

    /** The name of an unmet requirement, wrapped beside its numbers. */
    private static List<FormattedCharSequence> tileName(CodexHostScreen host, NeedEntity need) {
        int numbers = need.need() > 1 ? host.font().width(value(need)) + 4 : 0;
        return host.font().split(Component.literal(name(need)), Math.max(40, 101 - numbers));
    }

    /** The height of an unmet requirement's tile, with a bar when there is something to count. */
    private static int tileHeight(CodexHostScreen host, NeedEntity need) {
        return 9 * Math.max(1, tileName(host, need).size()) + (need.need() > 1 ? 8 : 4);
    }

    /** Where the chips of the met requirements lie. */
    private static List<ChipSpotEntity> chips(CodexHostScreen host, List<NeedEntity> met) {
        return ChipFlowCalculator.spots(
                met.stream().map(need -> chipWidth(host, need)).toList(), 124, 2);
    }

    /** The height the panel's requirements take. */
    private int needsHeight(CodexHostScreen host, SkillCardEntity card) {
        List<NeedEntity> unmet = card.lines().stream().filter(need -> !need.met()).toList();
        List<ChipSpotEntity> spots =
                chips(host, card.lines().stream().filter(NeedEntity::met).toList());
        int height =
                unmet.stream().mapToInt(need -> tileHeight(host, need) + 1).sum()
                        + (spots.isEmpty() ? 0 : 14 * (spots.get(spots.size() - 1).row() + 1));
        return unmet.isEmpty() ? height : height + 10;
    }

    /** A tile for each requirement still missing, then a small chip for each one met. */
    private void needs(CodexHostScreen host, GuiGraphics g, SkillCardEntity card, int top) {
        CodexThemeEntity theme = host.theme();
        int x = SkillsLayoutCalculator.PANEL_X + 6;
        List<NeedEntity> unmet = card.lines().stream().filter(need -> !need.met()).toList();
        List<NeedEntity> met = card.lines().stream().filter(NeedEntity::met).toList();
        int y = top;
        if (!unmet.isEmpty()) {
            text(host, g, words("still_needed"), x, y, theme.muted());
            y += 10;
        }
        for (NeedEntity need : unmet) {
            tile(host, g, need, card.color(), y);
            y += tileHeight(host, need) + 1;
        }
        List<ChipSpotEntity> spots = chips(host, met);
        for (int i = 0; i < met.size(); i++) {
            int left = x + spots.get(i).x();
            int line = y + 14 * spots.get(i).row();
            int width = chipWidth(host, met.get(i));
            sprite(host, g, "node_open", left, line, width, 13);
            needIcon(host, g, met.get(i), left + 3, line + 2);
            text(host, g, fit(host, name(met.get(i)), 99), left + 14, line + 3, theme.good());
            text(host, g, Component.literal("\u2714"), left + width - 9, line + 3, theme.good());
        }
    }

    /** One missing requirement: its icon, name and numbers, and how far along it is. */
    private void tile(CodexHostScreen host, GuiGraphics g, NeedEntity need, int color, int y) {
        CodexThemeEntity theme = host.theme();
        int x = SkillsLayoutCalculator.PANEL_X + 6;
        sprite(host, g, "node_open", x, y, 124, tileHeight(host, need));
        needIcon(host, g, need, x + 3, y + 3);
        int line = y + 3;
        for (FormattedCharSequence part : tileName(host, need)) {
            g.drawString(
                    host.font(),
                    part,
                    host.left() + x + 18,
                    host.top() + line,
                    theme.text(),
                    false);
            line += 9;
        }
        if (need.need() <= 1) return;
        Component value = value(need);
        text(host, g, value, x + 121 - host.font().width(value), y + 3, theme.bad());
        int bar = y + tileHeight(host, need) - 5;
        fill(host, g, x + 18, bar, 102, 2, theme.line());
        int done = (int) (102 * NeedCalculator.have(need) / need.need());
        fill(host, g, x + 18, bar, done, 2, color);
    }

    /** A requirement's small picture; a lock for a rank that is closed. */
    private void needIcon(CodexHostScreen host, GuiGraphics g, NeedEntity need, int x, int y) {
        if (need.subject().equals("rank")) {
            sprite(host, g, "lock", x + 1, y, 6, 8);
        } else {
            smallIcon(host, g, NeedCalculator.icon(need, host.theme()), x, y);
        }
    }

    /** "24 / 9,000", with coins written as coins. */
    private static Component value(NeedEntity need) {
        if (NeedCalculator.isCoins(need)) {
            return CoinLabelsFormatter.component(NeedCalculator.have(need))
                    .copy()
                    .append(" / ")
                    .append(CoinLabelsFormatter.component(need.need()));
        }
        return Component.literal(
                NumberFormatter.full(NeedCalculator.have(need))
                        + " / "
                        + NumberFormatter.full(need.need()));
    }

    /** What a requirement is called, in this client's language. */
    private static String name(NeedEntity need) {
        String key = NeedCalculator.key(need);
        if (!key.isEmpty()) return words(key, need.label()).getString();
        Optional<String> killed = KilledStatParser.entity(need.subject());
        if (killed.isPresent()) {
            return Optional.ofNullable(ResourceLocation.tryParse(killed.get()))
                    .flatMap(BuiltInRegistries.ENTITY_TYPE::getOptional)
                    .map(type -> type.getDescription().getString())
                    .orElseGet(() -> KilledStatParser.name(killed.get()));
        }
        Optional<String> mined = MinedStatParser.target(need.subject());
        if (mined.isPresent()) {
            return Optional.of(mined.get())
                    .filter(target -> !target.startsWith("#"))
                    .flatMap(target -> Optional.ofNullable(ResourceLocation.tryParse(target)))
                    .flatMap(BuiltInRegistries.BLOCK::getOptional)
                    .map(block -> block.getName().getString())
                    .orElseGet(() -> MinedStatParser.name(mined.get()));
        }
        return need.label();
    }

    /** An item at half size; a book when the game does not know it, such as a missing egg. */
    private void smallIcon(CodexHostScreen host, GuiGraphics g, String icon, int x, int y) {
        ItemStack stack =
                Optional.ofNullable(host.minecraft().level)
                        .flatMap(level -> stacks.resolve(level.registryAccess(), stackJson(icon)))
                        .orElseGet(() -> new ItemStack(Items.BOOK));
        g.pose().pushPose();
        g.pose().translate(host.left() + x, host.top() + y - 1, 0);
        g.pose().scale(0.5625f, 0.5625f, 1);
        g.renderItem(stack, 0, 0);
        g.pose().popPose();
    }

    /** The JSON of a stack for an item id, or the JSON as it is. */
    private static String stackJson(String icon) {
        if (icon.startsWith("{")) return icon;
        JsonObject stack = new JsonObject();
        stack.addProperty("id", icon);
        stack.addProperty("count", 1);
        return stack.toString();
    }

    /** The frame around what the keyboard is on. */
    public void focus(CodexHostScreen host, GuiGraphics g, SkillTargetEntity at) {
        frame(host, g, at, host.theme().focus());
    }

    /** A double line around a place. */
    private static void frame(
            CodexHostScreen host, GuiGraphics g, SkillTargetEntity at, int color) {
        g.pose().pushPose();
        // over the icons, which the game draws raised
        g.pose().translate(0, 0, 600);
        for (int out = 1; out <= 2; out++) {
            g.renderOutline(
                    host.left() + at.x() - out,
                    host.top() + at.y() - out,
                    at.width() + 2 * out,
                    at.height() + 2 * out,
                    color);
        }
        g.pose().popPose();
    }

    /** The search: the box's board, the results and how many there are. */
    public void search(
            CodexHostScreen host,
            GuiGraphics g,
            List<SearchResultEntity> found,
            List<SkillTargetEntity> targets) {
        CodexThemeEntity theme = host.theme();
        sprite(host, g, "window", 0, 0, 180, 216);
        sprite(host, g, "middle", 9, 8, 142, 17);
        for (SkillTargetEntity target : targets) {
            if (target.kind() == Enums.SkillTarget.SEARCH) {
                sprite(host, g, "button", target);
                centred(host, g, Component.literal("x"), target.centreX(), 13, theme.tabText());
                continue;
            }
            found.stream()
                    .filter(r -> r.key().equals(target.key()))
                    .findFirst()
                    .ifPresent(r -> result(host, g, r, target));
        }
        text(host, g, words("found", found.size()), 12, 201, theme.muted());
    }

    /** One found skill: its icon, name, school and rank. */
    private void result(
            CodexHostScreen host, GuiGraphics g, SearchResultEntity r, SkillTargetEntity at) {
        CodexThemeEntity theme = host.theme();
        sprite(host, g, "node_open", at);
        fill(host, g, at.x() + 2, at.y() + 2, 2, at.height() - 4, r.school().color());
        icon(host, g, r.skill().iconJson(), at.x() + 8, at.y() + 5);
        text(host, g, fit(host, r.skill().name(), 132), at.x() + 28, at.y() + 4, theme.text());
        String where = r.school().name() + " " + Constants.Skills.NUMERALS.get(r.rank());
        text(host, g, fit(host, where, 132), at.x() + 28, at.y() + 15, theme.muted());
    }

    /** The mark of something that can be bought now. */
    private void dot(CodexHostScreen host, GuiGraphics g, int x, int y) {
        g.pose().pushPose();
        g.pose().translate(0, 0, 200);
        fill(host, g, x - 3, y - 2, 5, 3, host.theme().good());
        fill(host, g, x - 2, y - 3, 3, 5, host.theme().good());
        g.pose().popPose();
    }

    /** The button that opens the search. */
    private void magnifier(CodexHostScreen host, GuiGraphics g, SkillTargetEntity at) {
        sprite(host, g, "button", at);
        int color = host.theme().tabText();
        circle(host, g, at.x() + 6, at.y() + 6, 3, color);
        for (int i = 0; i < 4; i++) fill(host, g, at.x() + 9 + i, at.y() + 8 + i, 2, 1, color);
    }

    /** A wording of the page. */
    public static Component words(String key, Object... args) {
        return Component.translatable("skills.equivalent_access." + key, args);
    }

    /** The seal before a rank: open, ready or closed. */
    private void seal(
            CodexHostScreen host, GuiGraphics g, RankViewEntity rank, SkillTargetEntity at) {
        sprite(
                host,
                g,
                rank.open()
                        ? "seal_open"
                        : rank.buyable(host.balance()) ? "seal_ready" : "seal_closed",
                at);
        if (!rank.open()) sprite(host, g, "lock", at.x() + at.width() - 3, at.centreY() - 1, 6, 8);
    }

    /** One skill on the ring. */
    private void skill(
            CodexHostScreen host, GuiGraphics g, SkillViewEntity s, SkillTargetEntity at) {
        String node =
                switch (s.state()) {
                    case OWNED -> "node_owned";
                    case OPEN -> "node_open";
                    case LOCKED -> "node_locked";
                };
        sprite(host, g, node, at);
        icon(host, g, s.iconJson(), at);
        if (s.state() == Enums.SkillState.LOCKED) {
            g.pose().pushPose();
            g.pose().translate(0, 0, 200);
            fill(host, g, at.centreX() - 8, at.centreY() - 8, 16, 16, host.theme().lockedVeil());
            g.pose().popPose();
        }
    }

    /** The tab of one rank, underlined with its colour. */
    private void tab(
            CodexHostScreen host,
            GuiGraphics g,
            SchoolViewEntity school,
            int index,
            int shown,
            SkillTargetEntity at) {
        RankViewEntity rank = school.ranks().get(index);
        String sprite = index == shown ? "rank_shown" : rank.open() ? "rank" : "rank_closed";
        sprite(host, g, sprite, at);
        if (rank.hasSomethingToBuy(host.balance())) dot(host, g, at.x() + at.width(), at.y() + 2);
        fill(host, g, at.x() + 2, at.y() + at.height() - 3, at.width() - 4, 2, rank.color());
        int color =
                index == shown
                        ? host.theme().selectedTabText()
                        : rank.open() ? host.theme().text() : host.theme().disabled();
        Component numeral = Component.literal(Constants.Skills.NUMERALS.get(index));
        centred(host, g, numeral, at.centreX(), at.y() + 3, color);
    }

    /** The balance, at the top right. */
    private void money(CodexHostScreen host, GuiGraphics g) {
        Component balance = CoinLabelsFormatter.component(host.balance());
        host.balanceAt(host.balance(), host.left() + 152, host.top() + 10);
        text(host, g, balance, 152 - host.font().width(balance), 10, host.theme().balance());
    }

    /** A dotted circle. */
    private void circle(
            CodexHostScreen host, GuiGraphics g, int cx, int cy, int radius, int color) {
        int steps = radius * 6;
        for (int i = 0; i < steps; i++) {
            double angle = 2 * Math.PI * i / steps;
            int x = (int) Math.round(cx + radius * Math.cos(angle));
            int y = (int) Math.round(cy + radius * Math.sin(angle));
            fill(host, g, x, y, 1, 1, color);
        }
    }

    /** A sprite of the page over a target. */
    private void sprite(CodexHostScreen host, GuiGraphics g, String name, SkillTargetEntity at) {
        sprite(host, g, name, at.x(), at.y(), at.width(), at.height());
    }

    /** A sprite of the page, from the window's corner. */
    private void sprite(
            CodexHostScreen host, GuiGraphics g, String name, int x, int y, int width, int height) {
        g.blitSprite(
                ModIdFormatter.id("skills/" + name),
                host.left() + x,
                host.top() + y,
                width,
                height);
    }

    /** A colour over a rectangle. */
    private void fill(
            CodexHostScreen host, GuiGraphics g, int x, int y, int width, int height, int color) {
        g.fill(
                host.left() + x,
                host.top() + y,
                host.left() + x + width,
                host.top() + y + height,
                color);
    }

    /** A pack's icon in the middle of a target. */
    private void icon(CodexHostScreen host, GuiGraphics g, String json, SkillTargetEntity at) {
        icon(host, g, json, at.centreX() - 8, at.centreY() - 8);
    }

    /** A pack's icon; nothing when the game does not know the item. */
    private void icon(CodexHostScreen host, GuiGraphics g, String json, int x, int y) {
        Optional.ofNullable(host.minecraft().level)
                .flatMap(level -> stacks.resolve(level.registryAccess(), json))
                .ifPresent(
                        (ItemStack stack) -> g.renderItem(stack, host.left() + x, host.top() + y));
    }

    /** Words from the window's corner. */
    private void text(
            CodexHostScreen host, GuiGraphics g, Component words, int x, int y, int color) {
        g.drawString(host.font(), words, host.left() + x, host.top() + y, color, false);
    }

    /** Words centred on a spot. */
    private void centred(
            CodexHostScreen host, GuiGraphics g, Component words, int x, int y, int color) {
        text(host, g, words, x - host.font().width(words) / 2, y, color);
    }

    /** A name cut to the room there is. */
    private static Component fit(CodexHostScreen host, String name, int width) {
        return Component.literal(host.font().plainSubstrByWidth(name, width));
    }
}
