package com.equivalentaccess.features.bestiary.client.screens;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.bestiary.client.formatters.CreatureNameFormatter;
import com.equivalentaccess.features.bestiary.client.renderers.JournalTextRenderer;
import com.equivalentaccess.features.bestiary.client.renderers.PortraitRenderer;
import com.equivalentaccess.features.bestiary.client.widgets.DropGridWidget;
import com.equivalentaccess.features.bestiary.domain.calculators.MilestoneCalculator;
import com.equivalentaccess.features.bestiary.domain.entities.JournalRowEntity;
import com.equivalentaccess.features.bestiary.domain.entities.RoundAreaEntity;
import com.equivalentaccess.features.bestiary.domain.entities.StandingEntity;
import com.equivalentaccess.features.bestiary.game.services.SigilService;
import com.equivalentaccess.features.codex.client.screens.CodexHostScreen;
import com.equivalentaccess.features.codex.domain.entities.CodexThemeEntity;
import com.equivalentaccess.features.economy.game.formatters.CoinLabelsFormatter;
import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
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

    /** The top of the Buy button. */
    private static final int BUY_Y = 188;

    /** How wide the button is. */
    private static final int BUY_WIDTH = 138;

    /** How tall the button is. */
    private static final int BUY_HEIGHT = 17;

    /** Where the question mark beside it stands. */
    private static final int HELP_X = 158;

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
                116,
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
        line(host, g, "from_sigils", Integer.toString(row.progress().fromSigils()), 138);
        g.drawString(
                host.font(),
                Component.translatable(KEY + "defeated", row.progress().defeated()),
                ox + LEFT + 2,
                oy + 156,
                theme.ink(),
                false);
        Component balance = CoinLabelsFormatter.component(host.balance());
        host.balanceAt(host.balance(), ox + RIGHT, oy + 156);
        g.drawString(
                host.font(),
                balance,
                ox + RIGHT - host.font().width(balance),
                oy + 156,
                theme.ink(),
                false);
        tally(host, g, row.progress().defeated());
        nextMilestone(host, g, row);
        g.fill(ox + LEFT, oy + 182, ox + RIGHT, oy + 183, theme.inkMuted());
        buyRow(host, g, row);
        hovered.ifPresent(lines -> g.renderComponentTooltip(host.font(), lines, mx, my));
        hover(host, g, row, mx, my);
        double x = mx - ox - LEFT;
        double y = my - oy - 32;
        if (x >= 0 && x < 60 && y >= 0 && y < 116) description(host, g, row.id(), mx, my);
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
            int y = host.top() + 168;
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
        JournalTextRenderer.right(host, g, words, 171, host.theme().inkMuted());
    }

    /** A milestone's name, which a pack may give as a language key. */
    private static Component name(String name) {
        return Component.translatableWithFallback(name, name);
    }

    /**
     * The Buy button, for one sigil or many with Shift held, and the mark that explains it; before
     * the creature is unlocked, how far off that is.
     */
    private static void buyRow(CodexHostScreen host, GuiGraphics g, JournalRowEntity row) {
        CodexThemeEntity theme = host.theme();
        int left = host.left() + LEFT;
        int top = host.top() + BUY_Y;
        Optional<Component> instead = Optional.empty();
        if (!row.sigil()) {
            instead = Optional.of(Component.translatable(KEY + "no_sigil"));
        } else if (!row.sealed()) {
            instead =
                    Optional.of(
                            Component.translatable(
                                    KEY + "to_go", row.needed() - row.progress().defeated()));
        } else if (row.price() == Constants.Bestiary.PRICE_PENDING) {
            instead = Optional.of(Component.translatable(KEY + "pricing"));
        }
        if (instead.isPresent()) {
            g.drawString(host.font(), instead.get(), left + 2, top + 5, theme.inkMuted(), false);
            return;
        }
        if (row.price() <= 0) return;
        int count = asked();
        long cost = MilestoneCalculator.cost(row.price(), count, row.standing().discount());
        boolean affordable = host.balance() >= cost;
        g.blitSprite(
                ModIdFormatter.id(affordable ? "codex/button" : "codex/button_off"),
                left,
                top,
                BUY_WIDTH,
                BUY_HEIGHT);
        int colour = affordable ? theme.tabText() : theme.inkMuted();
        Component label =
                count == 1
                        ? Component.translatable(KEY + "buy_one")
                        : Component.translatable(KEY + "buy", count);
        g.drawString(host.font(), label, left + 6, top + 5, colour, false);
        Component price = CoinLabelsFormatter.component(cost);
        g.drawString(
                host.font(),
                price,
                left + BUY_WIDTH - 6 - host.font().width(price),
                top + 5,
                colour,
                false);
        g.drawString(host.font(), "?", host.left() + HELP_X, top + 5, theme.inkMuted(), false);
    }

    /** How many a press of Buy asks for, by whether Shift is held. */
    private static int asked() {
        return Screen.hasShiftDown() ? Constants.Bestiary.MANY : 1;
    }

    /** What the button under the mouse charges, or what the question mark explains. */
    private static void hover(
            CodexHostScreen host, GuiGraphics g, JournalRowEntity row, int mx, int my) {
        if (!row.sealed() || row.price() <= 0) return;
        double x = mx - host.left();
        double y = my - host.top();
        if (y < BUY_Y || y >= BUY_Y + BUY_HEIGHT) return;
        if (x >= HELP_X - 2 && x < RIGHT) {
            g.renderComponentTooltip(
                    host.font(),
                    List.of(
                            Component.translatable(KEY + "help_title"),
                            Component.translatable(KEY + "help_one"),
                            Component.translatable(KEY + "help_many", Constants.Bestiary.MANY)),
                    mx,
                    my);
            return;
        }
        if (buyAt(row, x, y).isEmpty()) return;
        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable(KEY + "held", held(row.id())));
        if (row.standing().discount() > 0) {
            lines.add(Component.literal("-" + row.standing().discount() + "%"));
        }
        g.renderComponentTooltip(host.font(), lines, mx, my);
    }

    /** Whether the point is on the star that pins the creature. */
    static boolean onStar(double x, double y) {
        return STAR_AREA.contains(x, y);
    }

    /** How many sigils a press at this point buys, on a page that sells them. */
    static OptionalInt buyAt(JournalRowEntity row, double x, double y) {
        boolean sold = row.sealed() && row.price() > 0;
        boolean on = x >= LEFT && x < LEFT + BUY_WIDTH && y >= BUY_Y && y < BUY_Y + BUY_HEIGHT;
        return sold && on ? OptionalInt.of(asked()) : OptionalInt.empty();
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
