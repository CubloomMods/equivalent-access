package com.equivalentaccess.features.surveyor.client.renderers;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.codex.client.gateways.CreatureFacesGateway;
import com.equivalentaccess.features.codex.client.screens.CodexHostScreen;
import com.equivalentaccess.features.economy.game.formatters.CoinLabelsFormatter;
import com.equivalentaccess.features.surveyor.client.calculators.PlaceLayoutCalculator;
import com.equivalentaccess.features.surveyor.client.entities.PlaceLayoutEntity;
import com.equivalentaccess.features.surveyor.client.formatters.CompassWordsFormatter;
import com.equivalentaccess.features.surveyor.client.states.CompassPageState;
import com.equivalentaccess.features.surveyor.domain.entities.CompassRowEntity;
import com.equivalentaccess.features.surveyor.game.registries.CompassItemsRegistry;
import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

/** Draws the page of one place, and says what a click on it lands on. */
public final class PlacePageRenderer {
    /** No instances: only static members. */
    private PlacePageRenderer() {}

    /** The whole page. */
    public static void render(
            CodexHostScreen host,
            GuiGraphics g,
            CompassRowEntity row,
            CompassPageState state,
            Optional<CreatureFacesGateway> faces,
            int mouseX,
            int mouseY) {
        int left = host.left();
        int top = host.top();
        text(host, g, CompassWordsFormatter.words("back"), left + 13, top + 12);
        g.blitSprite(
                ModIdFormatter.id(row.favourite() ? "codex/star" : "codex/star_empty"),
                left + 157,
                top + 11,
                9,
                9);
        header(host, g, row);
        List<FormattedCharSequence> lines = description(host, row);
        for (int i = 0; i < lines.size(); i++) {
            g.drawString(
                    host.font(),
                    lines.get(i),
                    left + 13,
                    top + Constants.Compass.TEXT_TOP + i * Constants.Compass.LINE_HEIGHT,
                    host.theme().text(),
                    false);
        }
        PlaceLayoutEntity layout =
                PlaceLayoutCalculator.layout(row.facts(), lines.size(), faces.isPresent());
        Optional<Component> creature = residents(host, g, row, layout, faces, mouseX, mouseY);
        Optional<Component> hovered = loot(host, g, row, layout, mouseX, mouseY);
        button(host, g, row, state, top + layout.button());
        creature.or(() -> hovered)
                .ifPresent(name -> g.renderTooltip(host.font(), name, mouseX, mouseY));
    }

    /** What a click at a spot lands on. */
    public static Optional<Enums.PlaceSpot> spotAt(
            CodexHostScreen host,
            CompassRowEntity row,
            boolean faces,
            double mouseX,
            double mouseY) {
        double x = mouseX - host.left();
        double y = mouseY - host.top();
        if (x >= 13 && x < 70 && y >= 10 && y < 22) return Optional.of(Enums.PlaceSpot.BACK);
        if (x >= 155 && x < 168 && y >= 9 && y < 22) return Optional.of(Enums.PlaceSpot.STAR);
        PlaceLayoutEntity layout =
                PlaceLayoutCalculator.layout(row.facts(), description(host, row).size(), faces);
        int button = layout.button();
        if (creatureAt(host, row, layout, mouseX, mouseY).isPresent()) {
            return Optional.of(Enums.PlaceSpot.CREATURE);
        }
        if (x >= 15 && x < 165 && y >= button && y < button + 15) {
            return Optional.of(Enums.PlaceSpot.BUTTON);
        }
        return Optional.empty();
    }

    /** The creature whose slot is under the mouse. */
    public static Optional<String> creatureAt(
            CodexHostScreen host,
            CompassRowEntity row,
            PlaceLayoutEntity layout,
            double mouseX,
            double mouseY) {
        if (layout.residents().isEmpty()) return Optional.empty();
        int y = host.top() + layout.residents().get() + 10;
        for (int i = 0; i < row.facts().residents().size(); i++) {
            int x = host.left() + 13 + i * Constants.Compass.SLOT_STEP;
            if (mouseX >= x
                    && mouseX < x + Constants.Compass.SLOT
                    && mouseY >= y
                    && mouseY < y + Constants.Compass.SLOT) {
                return Optional.of(row.facts().residents().get(i));
            }
        }
        return Optional.empty();
    }

    /** The creature under the mouse on the page, for a click. */
    public static Optional<String> creature(
            CodexHostScreen host, CompassRowEntity row, double mouseX, double mouseY) {
        return creatureAt(
                host,
                row,
                PlaceLayoutCalculator.layout(row.facts(), description(host, row).size(), true),
                mouseX,
                mouseY);
    }

    /** The faces of who is there, and the name of the one under the mouse. */
    private static Optional<Component> residents(
            CodexHostScreen host,
            GuiGraphics g,
            CompassRowEntity row,
            PlaceLayoutEntity layout,
            Optional<CreatureFacesGateway> faces,
            int mouseX,
            int mouseY) {
        if (layout.residents().isEmpty() || faces.isEmpty()) return Optional.empty();
        int y = host.top() + layout.residents().get();
        text(host, g, CompassWordsFormatter.words("who"), host.left() + 13, y);
        List<String> who = row.facts().residents();
        for (int i = 0; i < who.size(); i++) {
            int x = host.left() + 13 + i * Constants.Compass.SLOT_STEP;
            g.blitSprite(
                    ModIdFormatter.id("compass/drawer"),
                    x,
                    y + 10,
                    Constants.Compass.SLOT,
                    Constants.Compass.SLOT);
            if (BuiltInRegistries.ENTITY_TYPE.containsKey(ResourceLocation.parse(who.get(i)))) {
                faces.get().draw(g, who.get(i), x + 2, y + 12, 16);
            }
        }
        return creatureAt(host, row, layout, mouseX, mouseY)
                .map(id ->
                        BuiltInRegistries.ENTITY_TYPE
                                .get(ResourceLocation.parse(id))
                                .getDescription());
    }

    /** The compass, the names and the danger marks. */
    private static void header(CodexHostScreen host, GuiGraphics g, CompassRowEntity row) {
        int left = host.left();
        int top = host.top();
        g.blitSprite(ModIdFormatter.id("compass/drawer_open"), left + 13, top + 24, 36, 36);
        ItemStack compass = item(Constants.Mod.MOD_ID + ":compass");
        compass.set(CompassItemsRegistry.PLACE.get(), row.id());
        compass.set(CompassItemsRegistry.LOOK.get(), row.look());
        g.pose().pushPose();
        g.pose().translate(left + 15, top + 26, 0);
        g.pose().scale(2f, 2f, 1f);
        g.renderItem(compass, 0, 0);
        g.pose().popPose();
        String name =
                host.font().plainSubstrByWidth(CompassWordsFormatter.place(row).getString(), 112);
        g.drawString(host.font(), name, left + 54, top + 26, host.theme().title(), false);
        g.drawString(
                host.font(),
                CompassWordsFormatter.category(row.category()),
                left + 54,
                top + 36,
                host.theme().muted(),
                false);
        row.facts()
                .danger()
                .ifPresent(danger -> {
                    Component word = CompassWordsFormatter.words("danger");
                    g.drawString(
                            host.font(), word, left + 54, top + 49, host.theme().muted(), false);
                    int x = left + 58 + host.font().width(word);
                    for (int i = 0; i < Constants.Compass.MOST_DANGER; i++) {
                        int color = i < danger ? host.theme().wax() : host.theme().line();
                        g.fill(x + i * 8, top + 50, x + i * 8 + 6, top + 56, color);
                    }
                });
    }

    /** The pack's description, else the language's, wrapped to the page. */
    private static List<FormattedCharSequence> description(
            CodexHostScreen host, CompassRowEntity row) {
        Component words =
                row.facts()
                        .description()
                        .<Component>map(Component::translatable)
                        .orElseGet(() ->
                                Component.translatableWithFallback(
                                        "place.equivalent_access."
                                                + row.id().replace(':', '.')
                                                + ".description",
                                        ""));
        if (words.getString().isEmpty()) return List.of();
        return host.font().split(words, 154).stream()
                .limit(Constants.Compass.DESCRIPTION_LINES)
                .toList();
    }

    /** The items that can be found, and the name of the one under the mouse. */
    private static Optional<Component> loot(
            CodexHostScreen host,
            GuiGraphics g,
            CompassRowEntity row,
            PlaceLayoutEntity layout,
            int mouseX,
            int mouseY) {
        if (layout.loot().isEmpty()) return Optional.empty();
        int left = host.left();
        int y = host.top() + layout.loot().get();
        text(host, g, CompassWordsFormatter.words("loot"), left + 13, y);
        Optional<Component> hovered = Optional.empty();
        for (int i = 0; i < row.facts().loot().size(); i++) {
            String id = row.facts().loot().get(i);
            int x = left + 13 + i * Constants.Compass.SLOT_STEP;
            boolean only = row.facts().only().contains(id);
            g.blitSprite(
                    ModIdFormatter.id(only ? "compass/drawer_open" : "compass/drawer"),
                    x,
                    y + 10,
                    Constants.Compass.SLOT,
                    Constants.Compass.SLOT);
            ItemStack stack = item(id);
            g.renderItem(stack, x + 2, y + 12);
            if (mouseX >= x
                    && mouseX < x + Constants.Compass.SLOT
                    && mouseY >= y + 10
                    && mouseY < y + 10 + Constants.Compass.SLOT) {
                hovered = Optional.of(stack.getHoverName());
            }
        }
        layout.toLearn()
                .ifPresent(at ->
                        g.drawString(
                                host.font(),
                                CompassWordsFormatter.words(
                                        "to_learn",
                                        row.toLearn().size(),
                                        row.facts().loot().size()),
                                left + 13,
                                host.top() + at,
                                host.theme().muted(),
                                false));
        layout.only()
                .ifPresent(at ->
                        text(
                                host,
                                g,
                                CompassWordsFormatter.words("only"),
                                left + 13,
                                host.top() + at));
        return hovered;
    }

    /** Whether the player's inventory has a free slot, which taking a compass needs. */
    public static boolean room(CodexHostScreen host) {
        return host.minecraft().player.getInventory().getFreeSlot() >= 0;
    }

    /** The one button: buy, take or return, or why it cannot take. */
    private static void button(
            CodexHostScreen host,
            GuiGraphics g,
            CompassRowEntity row,
            CompassPageState state,
            int y) {
        g.blitSprite(ModIdFormatter.id("compass/plank_owned"), host.left() + 15, y, 150, 15);
        Component words =
                switch (row.standing()) {
                    case STORED ->
                            CompassWordsFormatter.words(
                                    room(host) ? "take_compass" : "no_room_button");
                    case CARRIED -> CompassWordsFormatter.words("return_compass");
                    case FOR_SALE ->
                            state.asking(row.id())
                                    ? CompassWordsFormatter.words("buy")
                                    : CompassWordsFormatter.words(
                                            "buy_for", CoinLabelsFormatter.component(row.price()));
                };
        g.drawString(
                host.font(),
                words,
                host.left() + (host.width() - host.font().width(words)) / 2,
                y + 4,
                row.standing() == Enums.CompassStanding.STORED && !room(host)
                        ? host.theme().disabled()
                        : host.theme().balance(),
                false);
    }

    /** A stack of an item by id; empty for one the game does not have. */
    private static ItemStack item(String id) {
        return new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(id)));
    }

    /** A title or a link, without a shadow. */
    private static void text(CodexHostScreen host, GuiGraphics g, Component words, int x, int y) {
        g.drawString(host.font(), words, x, y, host.theme().title(), false);
    }
}
