package com.equivalentaccess.features.skills.client.renderers;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.codex.client.screens.CodexHostScreen;
import com.equivalentaccess.features.codex.data.parsers.ItemStackParser;
import com.equivalentaccess.features.codex.domain.entities.CodexThemeEntity;
import com.equivalentaccess.features.economy.domain.formatters.CoinTextFormatter;
import com.equivalentaccess.features.economy.game.formatters.CoinLabelsFormatter;
import com.equivalentaccess.features.skills.client.calculators.SkillsLayoutCalculator;
import com.equivalentaccess.features.skills.client.entities.CardLineEntity;
import com.equivalentaccess.features.skills.client.entities.SearchResultEntity;
import com.equivalentaccess.features.skills.client.entities.SkillCardEntity;
import com.equivalentaccess.features.skills.client.entities.SkillTargetEntity;
import com.equivalentaccess.features.skills.domain.entities.RankViewEntity;
import com.equivalentaccess.features.skills.domain.entities.SchoolViewEntity;
import com.equivalentaccess.features.skills.domain.entities.SkillViewEntity;
import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

/** Draws the wheel, a rank's ring, the side rail and the card. */
public final class SkillsRenderer {
    /** Turns a pack's icons into stacks. */
    private final ItemStackParser stacks = new ItemStackParser();

    /** The wheel: each school with its colour, and the pointed one told of in the middle. */
    public void wheel(
            CodexHostScreen host,
            GuiGraphics g,
            List<SchoolViewEntity> schools,
            SchoolViewEntity pointed,
            List<SkillTargetEntity> targets) {
        CodexThemeEntity theme = host.theme();
        sprite(host, g, "window", 0, 0, 180, 216);
        text(host, g, words("title"), 12, 11, theme.title());
        money(host, g);
        int radius = schools.size() > 6 ? 68 : 58;
        circle(
                host,
                g,
                SkillsLayoutCalculator.WHEEL_X,
                SkillsLayoutCalculator.WHEEL_Y,
                radius,
                theme.line());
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
            fill(host, g, target.x() + 2, target.y() + target.height() + 1, 18, 2, school.color());
            if (school.hasSomethingToBuy()) {
                dot(host, g, target.x() + target.width(), target.y());
            }
        }
        sprite(host, g, "middle", 60, 92, 60, 46);
        int cx = SkillsLayoutCalculator.WHEEL_X;
        centred(host, g, Component.literal(pointed.name()), cx, 97, theme.ink());
        int reached = 0;
        while (reached < pointed.ranks().size() && pointed.ranks().get(reached).open()) reached++;
        centred(
                host,
                g,
                reached == 0
                        ? words("not_begun")
                        : Component.literal(pointed.ranks().get(reached - 1).name()),
                cx,
                110,
                theme.ink());
        List<SkillViewEntity> all =
                pointed.ranks().stream().flatMap(r -> r.skills().stream()).toList();
        long owned = all.stream().filter(s -> s.state() == Enums.SkillState.OWNED).count();
        centred(host, g, Component.literal(owned + "/" + all.size()), cx, 123, theme.inkMuted());
    }

    /** One rank: its ring, the rank below inside it, the rail and the arrows. */
    public void ring(
            CodexHostScreen host,
            GuiGraphics g,
            SchoolViewEntity school,
            int index,
            boolean card,
            int lines,
            List<SchoolViewEntity> schools,
            List<SkillTargetEntity> targets) {
        CodexThemeEntity theme = host.theme();
        RankViewEntity rank = school.ranks().get(index);
        sprite(host, g, "window", 0, 0, 180, 216);
        text(host, g, fit(host, school.name(), 64), 12, 11, theme.title());
        text(host, g, Component.literal(rank.name()), 12, 22, theme.text());
        money(host, g);
        int cx = SkillsLayoutCalculator.RING_X;
        if (card && !SkillsLayoutCalculator.ringShown(lines)) return;
        int cy = SkillsLayoutCalculator.ringY(card, lines);
        int radius = SkillsLayoutCalculator.radius(card, lines);
        circle(host, g, cx, cy, radius, rank.open() ? theme.title() : theme.line());
        if (index > 0) below(host, g, school.ranks().get(index - 1), cx, cy, radius * 58 / 100);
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
                    icon(host, g, school.iconJson(), target);
                }
                case RANK ->
                        rankStep(host, g, school, Integer.parseInt(target.key()), index, target);
                case PREVIOUS, NEXT ->
                        schools.stream()
                                .filter(s -> s.id().equals(target.key()))
                                .findFirst()
                                .ifPresent(s -> {
                                    sprite(host, g, "node_open", target);
                                    icon(host, g, s.iconJson(), target);
                                });
                case SEARCH -> magnifier(host, g, target);
                case SCHOOL, BUTTON, RESULT -> {}
            }
        }
        if (targets.stream().anyMatch(t -> t.kind() == Enums.SkillTarget.NEXT)) {
            text(host, g, Component.literal("<"), 37, 193, theme.muted());
            text(host, g, Component.literal(">"), 119, 193, theme.muted());
        }
        if (rank.skills().isEmpty()) {
            centred(host, g, words("no_skill"), cx, cy + 24, theme.muted());
        }
    }

    /** The card under a ring. */
    public void card(CodexHostScreen host, GuiGraphics g, SkillCardEntity card, String school) {
        CodexThemeEntity theme = host.theme();
        int lines = lineCount(host, card);
        int y = SkillsLayoutCalculator.cardY(lines);
        sprite(host, g, "card", 5, y, 170, 211 - y);
        sprite(host, g, "node_locked", 13, y + 8, 20, 20);
        icon(host, g, card.iconJson(), 15, y + 10);
        text(host, g, fit(host, card.title(), 130), 37, y + 9, theme.title());
        Component sub =
                card.seal()
                        ? words("seal")
                        : Component.literal(host.font().plainSubstrByWidth(card.note(), 130));
        text(host, g, sub, 37, y + 19, theme.text());
        int line = y + 31;
        for (CardLineEntity l : card.lines()) {
            for (FormattedCharSequence part : wrapped(host, l)) {
                g.drawString(
                        host.font(),
                        part,
                        host.left() + 13,
                        host.top() + line,
                        l.met() ? theme.good() : theme.bad(),
                        false);
                line += 10;
            }
        }
        int foot = SkillsLayoutCalculator.BUTTON_Y;
        if (card.button() != Enums.CardButton.OWNED) {
            Component price =
                    card.price() == 0 ? words("free") : CoinLabelsFormatter.component(card.price());
            text(host, g, price, 13, foot + 4, theme.balance());
        }
        boolean buy = card.button() == Enums.CardButton.BUY;
        boolean press =
                buy
                        || card.button() == Enums.CardButton.GO_SEAL
                        || card.button() == Enums.CardButton.GO_SCHOOL;
        sprite(host, g, press ? "button" : "button_off", 96, foot, 72, 14);
        Component label =
                switch (card.button()) {
                    case BUY -> words("buy");
                    case LOCKED -> words("locked");
                    case OWNED -> words("owned");
                    case GO_SEAL -> words("go_seal");
                    case GO_SCHOOL -> words("go_school", school);
                };
        centred(
                host,
                g,
                fit(host, label.getString(), 68),
                132,
                foot + 3,
                press ? theme.text() : theme.tabText());
    }

    /** How many lines the card's requirements take once long ones are wrapped. */
    public int lineCount(CodexHostScreen host, SkillCardEntity card) {
        return card.lines().stream().mapToInt(l -> wrapped(host, l).size()).sum();
    }

    /** The news of a rank that just opened, between the arrows. */
    public void banner(CodexHostScreen host, GuiGraphics g, int rank) {
        Component news = words("opened", Constants.Skills.NUMERALS.get(rank));
        int width = host.font().width(news) + 10;
        int x = SkillsLayoutCalculator.RING_X - width / 2;
        g.pose().pushPose();
        g.pose().translate(0, 0, 250);
        sprite(host, g, "middle", x, 189, width, 16);
        text(host, g, news, x + 5, 193, host.theme().ink());
        g.pose().popPose();
    }

    /** One requirement as the lines it takes on the card. */
    private static List<FormattedCharSequence> wrapped(CodexHostScreen host, CardLineEntity l) {
        Component words =
                l.key().isEmpty()
                        // the server leaves coin amounts as marks, for this client's wording
                        ? Component.literal(
                                CoinTextFormatter.expand(l.text(), CoinLabelsFormatter.formats()))
                        : words(l.key(), l.text());
        return host.font().split(words, 154);
    }

    /** The frame around what the keyboard is on. */
    public void focus(CodexHostScreen host, GuiGraphics g, SkillTargetEntity at) {
        g.pose().pushPose();
        // over the icons, which the game draws raised
        g.pose().translate(0, 0, 250);
        for (int out = 1; out <= 2; out++) {
            g.renderOutline(
                    host.left() + at.x() - out,
                    host.top() + at.y() - out,
                    at.width() + 2 * out,
                    at.height() + 2 * out,
                    host.theme().focus());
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
                centred(host, g, Component.literal("x"), target.centreX(), 13, theme.text());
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
        int color = host.theme().text();
        circle(host, g, at.x() + 7, at.y() + 6, 3, color);
        for (int i = 0; i < 4; i++) fill(host, g, at.x() + 9 + i, at.y() + 8 + i, 2, 1, color);
    }

    /** A wording of the page. */
    public static Component words(String key, Object... args) {
        return Component.translatable("skills.equivalent_access." + key, args);
    }

    /** The marks of the rank below, inside the ring. */
    private void below(
            CodexHostScreen host, GuiGraphics g, RankViewEntity rank, int cx, int cy, int radius) {
        circle(host, g, cx, cy, radius, host.theme().line());
        for (int i = 0; i < rank.skills().size(); i++) {
            double angle = Math.toRadians(90 + 360.0 * i / rank.skills().size());
            int x = (int) Math.round(cx + radius * Math.cos(angle));
            int y = (int) Math.round(cy + radius * Math.sin(angle));
            boolean owned = rank.skills().get(i).state() == Enums.SkillState.OWNED;
            fill(
                    host,
                    g,
                    x - 2,
                    y - 2,
                    5,
                    5,
                    owned ? host.theme().title() : host.theme().disabled());
        }
    }

    /** The seal before a rank: open, ready or closed. */
    private void seal(
            CodexHostScreen host, GuiGraphics g, RankViewEntity rank, SkillTargetEntity at) {
        sprite(
                host,
                g,
                rank.open() ? "seal_open" : rank.buyable() ? "seal_ready" : "seal_closed",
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
            fill(host, g, at.centreX() - 8, at.centreY() - 8, 16, 16, Constants.Skills.LOCKED_VEIL);
            g.pose().popPose();
        }
    }

    /** One rank of the side rail, with its colour. */
    private void rankStep(
            CodexHostScreen host,
            GuiGraphics g,
            SchoolViewEntity school,
            int index,
            int shown,
            SkillTargetEntity at) {
        RankViewEntity rank = school.ranks().get(index);
        String sprite = index == shown ? "rank_shown" : rank.open() ? "rank" : "rank_closed";
        sprite(host, g, sprite, at);
        if (rank.hasSomethingToBuy()) dot(host, g, at.x(), at.y() + 3);
        fill(host, g, at.x() + 2, at.y() + 2, 2, at.height() - 4, rank.color());
        int color =
                index == shown
                        ? host.theme().selectedTabText()
                        : rank.open() ? host.theme().text() : host.theme().disabled();
        Component numeral = Component.literal(Constants.Skills.NUMERALS.get(index));
        g.drawString(
                host.font(),
                numeral,
                host.left() + at.x() + 14 - host.font().width(numeral) / 2,
                host.top() + at.y() + (at.height() - 7) / 2,
                color,
                false);
    }

    /** The balance, at the top right. */
    private void money(CodexHostScreen host, GuiGraphics g) {
        Component balance = CoinLabelsFormatter.component(host.balance());
        text(host, g, balance, 168 - host.font().width(balance), 11, host.theme().balance());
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
