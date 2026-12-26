package com.equivalentaccess.features.bestiary.client.screens;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.bestiary.client.formatters.CreatureNameFormatter;
import com.equivalentaccess.features.bestiary.client.renderers.JournalTextRenderer;
import com.equivalentaccess.features.bestiary.client.renderers.PortraitRenderer;
import com.equivalentaccess.features.bestiary.client.renderers.SealRenderer;
import com.equivalentaccess.features.bestiary.client.widgets.DropGridWidget;
import com.equivalentaccess.features.bestiary.domain.calculators.MilestoneCalculator;
import com.equivalentaccess.features.bestiary.domain.entities.JournalRowEntity;
import com.equivalentaccess.features.bestiary.domain.entities.RoundAreaEntity;
import com.equivalentaccess.features.bestiary.domain.entities.StandingEntity;
import com.equivalentaccess.features.bestiary.sigil.game.services.SigilService;
import com.equivalentaccess.features.codex.client.screens.CodexHostScreen;
import com.equivalentaccess.features.codex.domain.entities.CodexThemeEntity;
import com.equivalentaccess.features.economy.money.game.formatters.CoinLabelsFormatter;
import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.Holder;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.minecraft.world.item.ItemStack;

/** One creature's page: its picture, what is known of it and how far its seal is. */
final class CreatureScreen {
    /** The start of every text key of the page. */
    private static final String KEY = "screen.equivalent_access.bestiary.";

    /** Where the page's content begins, in pixels from the window's left. */
    private static final int LEFT = 14;

    /** Where the page's content ends. */
    private static final int RIGHT = 166;

    /** The middle of the creature's name, between the way back and the arrows. */
    private static final int NAME_CENTRE = 100;

    /** The widest a name is drawn before it is shrunk. */
    private static final int NAME_WIDTH = 88;

    /** Where the column of facts starts, beside the portrait. */
    private static final int COLUMN = 80;

    /** The most tally marks drawn, whatever the kills. */
    private static final int TALLY_SHOWN = 20;

    /** The left edge of the buy buttons. */
    private static final int BUTTON_LEFT = 122;

    /** The widest a price is drawn before it is shrunk. */
    private static final int PRICE_WIDTH = 68;

    /** The size of the pin star. */
    private static final int STAR = 9;

    /** The top of the pin star. */
    private static final int STAR_TOP = 30;

    // much wider than the star, and kept below the line under the page's title
    /** Where a click counts as on the star: a circle much wider than it. */
    private static final RoundAreaEntity STAR_AREA =
            new RoundAreaEntity(LEFT + STAR / 2.0, STAR_TOP + STAR / 2.0, 12, 27);

    /** The living creature drawn on the left. */
    private final PortraitRenderer portrait = new PortraitRenderer();

    /** The drops and their tooltips. */
    private final DropGridWidget grid = new DropGridWidget();

    /** The drop grid, so that the panel can scroll it. */
    DropGridWidget drops() {
        return grid;
    }

    /** Draws the whole page of one creature, with whatever the mouse is over. */
    void render(CodexHostScreen host, GuiGraphics g, JournalRowEntity row, int mx, int my) {
        int ox = host.left();
        int oy = host.top();
        CodexThemeEntity theme = host.theme();
        g.drawString(
                host.font(),
                Component.translatable(KEY + "index"),
                ox + LEFT,
                oy + 15,
                theme.wax(),
                false);
        // centred between the way back and the arrows, which are of unequal widths
        String name = CreatureNameFormatter.of(row.id());
        // a long name is drawn smaller rather than cut short
        float shrink = Math.min(1f, NAME_WIDTH / (float) host.font().width(name));
        g.pose().pushPose();
        g.pose().translate(ox + NAME_CENTRE, oy + 19, 0);
        g.pose().scale(shrink, shrink, 1);
        g.drawString(host.font(), name, -host.font().width(name) / 2, -4, theme.ink(), false);
        g.pose().popPose();
        JournalTextRenderer.right(host, g, "<  >", 15, theme.ink());
        g.fill(ox + LEFT, oy + 26, ox + RIGHT, oy + 27, theme.inkMuted());
        portrait.draw(
                g,
                host.font(),
                row.id(),
                row.portraitScale(),
                ox + LEFT,
                oy + 32,
                60,
                98,
                theme.ink());
        g.blitSprite(
                ModIdFormatter.id(row.favourite() ? "codex/star" : "codex/star_empty"),
                ox + LEFT,
                oy + STAR_TOP,
                STAR,
                STAR);
        line(host, g, "health", attribute(row.id(), Attributes.MAX_HEALTH), 36);
        line(host, g, "attack", attribute(row.id(), Attributes.ATTACK_DAMAGE), 47);
        g.drawString(
                host.font(),
                Component.translatable(KEY + "drops"),
                ox + COLUMN,
                oy + 62,
                theme.inkMuted(),
                false);
        Optional<List<Component>> hovered = grid.render(host, g, row.drops(), mx, my);
        line(host, g, "from_sigils", Integer.toString(row.progress().fromSigils()), 116);
        g.drawString(
                host.font(),
                Component.translatable(KEY + "defeated", row.progress().defeated()),
                ox + LEFT + 2,
                oy + 138,
                theme.ink(),
                false);
        Component balance = CoinLabelsFormatter.component(host.balance());
        g.drawString(
                host.font(),
                balance,
                ox + RIGHT - host.font().width(balance),
                oy + 138,
                theme.ink(),
                false);
        tally(host, g, row.progress().defeated());
        nextMilestone(host, g, row);
        g.fill(ox + LEFT, oy + 167, ox + RIGHT, oy + 168, theme.inkMuted());
        seal(host, g, row);
        hovered.ifPresent(lines -> g.renderComponentTooltip(host.font(), lines, mx, my));
        total(host, g, row, mx, my);
        double x = mx - ox - LEFT;
        double y = my - oy - 32;
        if (x >= 0 && x < 60 && y >= 0 && y < 98) description(host, g, row.id(), mx, my);
    }

    /** What a pack wrote about the creature, shown over its picture; nothing without it. */
    private static void description(
            CodexHostScreen host, GuiGraphics g, String entityId, int mx, int my) {
        String key = "bestiary.equivalent_access." + entityId.replace(':', '.').replace('/', '.');
        if (!Language.getInstance().has(key)) return;
        g.renderTooltip(host.font(), host.font().split(Component.translatable(key), 150), mx, my);
    }

    /** Draws a fact's name on the left of the column and its value on the right. */
    private static void line(CodexHostScreen host, GuiGraphics g, String key, String value, int y) {
        g.drawString(
                host.font(),
                Component.translatable(KEY + key),
                host.left() + COLUMN,
                host.top() + y,
                host.theme().inkMuted(),
                false);
        JournalTextRenderer.right(host, g, value, y, host.theme().ink());
    }

    /** Strokes in fives, the fifth across the four; more than fit are counted in figures above. */
    private static void tally(CodexHostScreen host, GuiGraphics g, int kills) {
        int ink = host.theme().ink();
        for (int i = 0; i < Math.min(kills, TALLY_SHOWN); i++) {
            int x = host.left() + LEFT + 3 + i / 5 * 24 + i % 5 * 4;
            int y = host.top() + 150;
            if (i % 5 < 4) {
                g.fill(x, y, x + 2, y + 11, ink);
            } else {
                for (int step = 0; step < 16; step++) {
                    int across = x - 18 + step;
                    g.fill(
                            across,
                            y + 9 - step / 2,
                            across + 1,
                            y + 10 - step / 2,
                            host.theme().wax());
                }
            }
        }
    }

    /** The rank to come and the kills that reach it, beside the tally. */
    private static void nextMilestone(CodexHostScreen host, GuiGraphics g, JournalRowEntity row) {
        StandingEntity standing = row.standing();
        if (standing.nextKills() <= 0) return;
        String words = name(standing.next()).getString() + " " + standing.nextKills();
        JournalTextRenderer.right(host, g, words, 153, host.theme().inkMuted());
    }

    /** A milestone's name, which a pack may give as a language key. */
    private static Component name(String name) {
        return Component.translatableWithFallback(name, name);
    }

    /** Draws the seal and, once unlocked, the rank, price and buy buttons. */
    private static void seal(CodexHostScreen host, GuiGraphics g, JournalRowEntity row) {
        int x = host.left() + 52;
        int y = host.top() + 175;
        CodexThemeEntity theme = host.theme();
        if (!row.sigil()) {
            g.drawString(
                    host.font(),
                    Component.translatable(KEY + "no_sigil"),
                    host.left() + LEFT + 2,
                    y + 8,
                    theme.inkMuted(),
                    false);
            return;
        }
        SealRenderer.draw(g, row, host.left() + 17, host.top() + 173, 28);
        if (!row.sealed()) {
            Component toGo =
                    Component.translatable(KEY + "to_go", row.needed() - row.progress().defeated());
            g.drawString(host.font(), toGo, x, y + 6, theme.ink(), false);
            return;
        }
        StandingEntity standing = row.standing();
        Component rank =
                standing.title().isEmpty()
                        ? Component.translatable(KEY + "unlocked")
                        : name(standing.title());
        g.drawString(host.font(), rank, x, y, theme.ink(), false);
        if (row.price() == Constants.Bestiary.PRICE_PENDING) {
            Component soon = Component.translatable(KEY + "pricing");
            g.drawString(host.font(), soon, x, y + 11, theme.inkMuted(), false);
        }
        if (row.price() <= 0) return;
        Component price =
                CoinLabelsFormatter.component(
                        MilestoneCalculator.cost(row.price(), 1, standing.discount()));
        Component off =
                standing.discount() > 0
                        ? Component.literal(" -" + standing.discount() + "%")
                                .withColor(theme.wax() & 0xFFFFFF)
                        : Component.empty();
        // the buttons start to the right, so a long price is drawn smaller
        Component line = Component.empty().append(price).append(off);
        float shrink = Math.min(1f, PRICE_WIDTH / (float) host.font().width(line));
        g.pose().pushPose();
        g.pose().translate(x, y + 11, 0);
        g.pose().scale(shrink, shrink, 1);
        g.drawString(host.font(), line, 0, 0, theme.ink(), false);
        g.pose().popPose();
        g.drawString(
                host.font(),
                Component.translatable(KEY + "held", held(row.id())),
                x,
                y + 22,
                theme.inkMuted(),
                false);
        for (int count : new int[] {1, Constants.Bestiary.MANY}) {
            int top = host.top() + buttonTop(count);
            boolean affordable =
                    host.balance()
                            >= MilestoneCalculator.cost(row.price(), count, standing.discount());
            int left = host.left() + BUTTON_LEFT;
            g.fill(
                    left,
                    top,
                    host.left() + RIGHT,
                    top + 14,
                    affordable ? theme.wax() : theme.paperRow());
            Component label = Component.translatable(KEY + "buy", count);
            g.drawString(
                    host.font(),
                    label,
                    left + (RIGHT - BUTTON_LEFT - host.font().width(label)) / 2,
                    top + 3,
                    affordable ? theme.paperRow() : theme.inkMuted(),
                    false);
        }
    }

    /** The top of the button that buys this many. */
    private static int buttonTop(int count) {
        return count == 1 ? 171 : 188;
    }

    /** What a button charges, shown while the mouse is over it. */
    private static void total(
            CodexHostScreen host, GuiGraphics g, JournalRowEntity row, int mx, int my) {
        OptionalInt count = buyAt(row, mx - host.left(), my - host.top());
        if (count.isEmpty()) return;
        long cost =
                MilestoneCalculator.cost(row.price(), count.getAsInt(), row.standing().discount());
        g.renderTooltip(host.font(), CoinLabelsFormatter.component(cost), mx, my);
    }

    /** Whether the point is on the star that pins the creature. */
    static boolean onStar(double x, double y) {
        return STAR_AREA.contains(x, y);
    }

    /** How many sigils the button under the point buys, on a page that sells them. */
    static OptionalInt buyAt(JournalRowEntity row, double x, double y) {
        if (!row.sealed() || row.price() <= 0 || x < BUTTON_LEFT || x >= RIGHT) {
            return OptionalInt.empty();
        }
        for (int count : new int[] {1, Constants.Bestiary.MANY}) {
            if (y >= buttonTop(count) && y < buttonTop(count) + 14) return OptionalInt.of(count);
        }
        return OptionalInt.empty();
    }

    /** How many sigils of this creature the player carries. */
    private static int held(String entityId) {
        var player = Minecraft.getInstance().player;
        ResourceLocation target = ResourceLocation.tryParse(entityId);
        if (player == null || target == null) return 0;
        ItemStack sigil = SigilService.of(target, 1);
        int held = 0;
        for (ItemStack stack : player.getInventory().items) {
            if (ItemStack.isSameItemSameComponents(stack, sigil)) held += stack.getCount();
        }
        return held;
    }

    /** A value every creature of the kind starts with, or a dash when it has none. */
    private static String attribute(String entityId, Holder<Attribute> attribute) {
        Optional<EntityType<?>> type = CreatureNameFormatter.type(entityId);
        if (type.isEmpty() || !DefaultAttributes.hasSupplier(type.get())) return "-";
        @SuppressWarnings("unchecked")
        var living = (EntityType<? extends LivingEntity>) type.get();
        var supplier = DefaultAttributes.getSupplier(living);
        if (!supplier.hasAttribute(attribute)) return "-";
        double value = supplier.getValue(attribute);
        return value == Math.rint(value) ? Long.toString((long) value) : Double.toString(value);
    }
}
