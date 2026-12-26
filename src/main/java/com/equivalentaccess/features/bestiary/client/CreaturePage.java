package com.equivalentaccess.features.bestiary.client;

import com.equivalentaccess.features.bestiary.domain.JournalRow;
import com.equivalentaccess.shared.codex.CodexHost;
import com.equivalentaccess.shared.codex.CodexTheme;
import com.equivalentaccess.shared.codex.Icons;
import com.equivalentaccess.shared.platform.CoinLabels;
import com.equivalentaccess.shared.platform.ModIds;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.minecraft.world.item.ItemStack;

/** One creature's page: its picture, what is known of it and how far its seal is. */
final class CreaturePage {
    private static final String KEY = "screen.equivalent_access.bestiary.";
    private static final int LEFT = 14;
    private static final int RIGHT = 166;
    private static final int COLUMN = 80;
    private static final int TALLY_SHOWN = 20;
    private static final int SLOT = 20;
    private static final int PER_ROW = 4;

    private final Portrait portrait = new Portrait();

    void render(CodexHost host, GuiGraphics g, JournalRow row, int mx, int my) {
        int ox = host.left();
        int oy = host.top();
        CodexTheme theme = host.theme();
        g.drawString(
                host.font(),
                Component.translatable(KEY + "index"),
                ox + LEFT,
                oy + 15,
                theme.wax(),
                false);
        String name = host.font().plainSubstrByWidth(CreatureNames.of(row.id()), 80);
        JournalText.centred(host, g, Component.literal(name), 15, theme.ink());
        JournalText.right(host, g, "<  >", 15, theme.ink());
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
        line(host, g, "health", attribute(row.id(), Attributes.MAX_HEALTH), 36);
        line(host, g, "attack", attribute(row.id(), Attributes.ATTACK_DAMAGE), 47);
        g.drawString(
                host.font(),
                Component.translatable(KEY + "drops"),
                ox + COLUMN,
                oy + 62,
                theme.inkMuted(),
                false);
        Optional<ItemStack> hovered = drops(host, g, row.drops(), mx, my);
        line(host, g, "from_sigils", Integer.toString(row.progress().fromSigils()), 116);
        g.drawString(
                host.font(),
                Component.translatable(KEY + "defeated", row.progress().defeated()),
                ox + LEFT + 2,
                oy + 138,
                theme.ink(),
                false);
        Component balance = CoinLabels.component(host.balance());
        g.drawString(
                host.font(),
                balance,
                ox + RIGHT - host.font().width(balance),
                oy + 138,
                theme.ink(),
                false);
        tally(host, g, row.progress().defeated());
        g.fill(ox + LEFT, oy + 167, ox + RIGHT, oy + 168, theme.inkMuted());
        seal(host, g, row);
        hovered.ifPresent(stack -> g.renderTooltip(host.font(), stack, mx, my));
    }

    private static void line(CodexHost host, GuiGraphics g, String key, String value, int y) {
        g.drawString(
                host.font(),
                Component.translatable(KEY + key),
                host.left() + COLUMN,
                host.top() + y,
                host.theme().inkMuted(),
                false);
        JournalText.right(host, g, value, y, host.theme().ink());
    }

    private static Optional<ItemStack> drops(
            CodexHost host, GuiGraphics g, List<String> drops, int mx, int my) {
        Optional<ItemStack> hovered = Optional.empty();
        for (int i = 0; i < Math.min(drops.size(), PER_ROW * 2); i++) {
            int x = host.left() + COLUMN + i % PER_ROW * SLOT;
            int y = host.top() + 73 + i / PER_ROW * SLOT;
            g.blitSprite(ModIds.id("codex/slot"), x, y, 18, 18);
            Optional<ItemStack> stack = Icons.of(drops.get(i));
            stack.ifPresent(item -> g.renderItem(item, x + 1, y + 1));
            if (mx >= x && mx < x + 18 && my >= y && my < y + 18) hovered = stack;
        }
        return hovered;
    }

    /** Strokes in fives, the fifth across the four; more than fit are counted in figures above. */
    private static void tally(CodexHost host, GuiGraphics g, int kills) {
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

    private static void seal(CodexHost host, GuiGraphics g, JournalRow row) {
        int x = host.left() + 52;
        int y = host.top() + 175;
        CodexTheme theme = host.theme();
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
        Seals.draw(g, row, host.left() + 17, host.top() + 173, 28);
        Component line =
                row.sealed()
                        ? Component.translatable(KEY + "unlocked")
                        : Component.translatable(
                                KEY + "to_go", row.needed() - row.progress().defeated());
        g.drawString(host.font(), line, x, y, theme.ink(), false);
    }

    /** A value every creature of the kind starts with, or a dash when it has none. */
    private static String attribute(String entityId, Holder<Attribute> attribute) {
        Optional<EntityType<?>> type = CreatureNames.type(entityId);
        if (type.isEmpty() || !DefaultAttributes.hasSupplier(type.get())) return "-";
        @SuppressWarnings("unchecked")
        var living = (EntityType<? extends LivingEntity>) type.get();
        var supplier = DefaultAttributes.getSupplier(living);
        if (!supplier.hasAttribute(attribute)) return "-";
        double value = supplier.getValue(attribute);
        return value == Math.rint(value) ? Long.toString((long) value) : Double.toString(value);
    }
}
