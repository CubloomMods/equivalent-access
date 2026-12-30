package com.equivalentaccess.features.skills.client.renderers;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.codex.client.screens.CodexHostScreen;
import com.equivalentaccess.features.codex.data.parsers.ItemStackParser;
import com.equivalentaccess.features.codex.domain.entities.CodexThemeEntity;
import com.equivalentaccess.features.economy.domain.parsers.KilledStatParser;
import com.equivalentaccess.features.economy.domain.parsers.MinedStatParser;
import com.equivalentaccess.features.economy.game.formatters.CoinLabelsFormatter;
import com.equivalentaccess.features.skills.client.calculators.NeedCalculator;
import com.equivalentaccess.features.skills.client.calculators.SkillsLayoutCalculator;
import com.equivalentaccess.features.skills.client.entities.SearchResultEntity;
import com.equivalentaccess.features.skills.client.entities.SkillCardEntity;
import com.equivalentaccess.features.skills.client.entities.SkillTargetEntity;
import com.equivalentaccess.features.skills.domain.entities.NeedEntity;
import com.equivalentaccess.features.skills.domain.entities.RankViewEntity;
import com.equivalentaccess.features.skills.domain.entities.SchoolViewEntity;
import com.equivalentaccess.features.skills.domain.entities.SkillViewEntity;
import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import com.equivalentaccess.shared.text.formatters.NumberFormatter;
import com.google.gson.JsonObject;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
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

    /** The card under a ring, drawn above what it covers. */
    public void card(CodexHostScreen host, GuiGraphics g, SkillCardEntity card, String school) {
        CodexThemeEntity theme = host.theme();
        int lines = card.lines().size();
        int y = SkillsLayoutCalculator.cardY(lines);
        g.pose().pushPose();
        // the ring's icons are drawn raised, and a long card lies over them
        g.pose().translate(0, 0, 300);
        sprite(host, g, "card", 5, y, 170, 211 - y);
        sprite(host, g, "node_locked", 13, y + 8, 20, 20);
        String drawn =
                card.iconJson().equals(Constants.Skills.SEAL_ICON)
                        ? stackJson(host.theme().icon("seal", Constants.Skills.SEAL_ICON))
                        : card.iconJson();
        icon(host, g, drawn, 15, y + 10);
        // the price sits beside the title, so that the foot is free for two buttons
        Component price =
                card.button() == Enums.CardButton.OWNED || card.button() == Enums.CardButton.EARN
                        ? Component.empty()
                        : card.price() == 0
                                ? words("free")
                                : CoinLabelsFormatter.component(card.price());
        int priceWidth = host.font().width(price);
        // the cross takes the corner, so the price and the title end before it
        text(host, g, price, 153 - priceWidth, y + 7, theme.balance());
        text(host, g, fit(host, card.title(), 112 - priceWidth), 37, y + 7, theme.title());
        text(host, g, Component.literal("\u00d7"), 160, y + 7, theme.muted());
        int room = 130;
        if (!card.other().isEmpty()) {
            Component other = fit(host, "+ " + school, 60);
            text(host, g, other, 167 - host.font().width(other), y + 17, theme.text());
            room = 66;
        }
        Component sub =
                card.seal()
                        ? words("seal")
                        : Component.literal(host.font().plainSubstrByWidth(card.note(), room));
        text(host, g, sub, 37, y + 17, theme.text());
        int line = y + 28;
        for (NeedEntity need : card.lines()) {
            need(host, g, need, line);
            line += 9;
        }
        int foot = SkillsLayoutCalculator.BUTTON_Y;
        if (!card.extra().isEmpty()) {
            sprite(host, g, "button", 12, foot, 76, 14);
            centred(host, g, fit(host, card.extra(), 70), 50, foot + 3, theme.tabText());
        }
        boolean buy = card.button() == Enums.CardButton.BUY;
        boolean press = buy || card.button() == Enums.CardButton.GO_SEAL;
        sprite(host, g, press ? "button" : "button_off", 92, foot, 76, 14);
        Component label =
                switch (card.button()) {
                    case BUY -> words("buy");
                    case LOCKED -> words("locked");
                    case OWNED -> words("owned");
                    case EARN -> words("earn");
                    case GO_SEAL -> words("go_seal");
                };
        centred(
                host,
                g,
                fit(host, label.getString(), 70),
                130,
                foot + 3,
                press ? theme.tabText() : theme.muted());
        g.pose().popPose();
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

    /** One requirement: its icon, its name cut to the room left and "have / need". */
    private void need(CodexHostScreen host, GuiGraphics g, NeedEntity need, int y) {
        int color = need.met() ? host.theme().good() : host.theme().bad();
        smallIcon(host, g, NeedCalculator.icon(need, host.theme()), 13, y);
        Component value = value(need);
        int valueWidth = host.font().width(value);
        text(host, g, value, 167 - valueWidth, y, color);
        text(host, g, fit(host, name(need), 167 - valueWidth - 28), 24, y, color);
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
        g.pose().pushPose();
        // over the icons, which the game draws raised
        g.pose().translate(0, 0, 600);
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
