package com.equivalentaccess.features.transmutation;

import com.equivalentaccess.core.constants.CodexConstants;
import com.equivalentaccess.shared.codex.CodexHost;
import com.equivalentaccess.shared.codex.CodexPanel;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import moze_intel.projecte.gameObjs.container.inventory.TransmutationInventory;
import moze_intel.projecte.gameObjs.container.slots.transmutation.SlotConsume;
import moze_intel.projecte.gameObjs.container.slots.transmutation.SlotInput;
import moze_intel.projecte.gameObjs.container.slots.transmutation.SlotLock;
import moze_intel.projecte.gameObjs.container.slots.transmutation.SlotOutput;
import moze_intel.projecte.gameObjs.container.slots.transmutation.SlotUnlearn;
import moze_intel.projecte.utils.TransmutationEMCFormatter;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * The Exchange tab: ProjectE's own slots (outputs, inputs, lock, burn, unlearn, player inventory)
 * laid out in our grid. Nothing here changes ProjectE's rules; it only decides where each existing
 * slot is drawn and clicked.
 */
final class ExchangePanel implements CodexPanel, SlotPanel {
    private final CodexScreen screen;
    private final TransmutationInventory inv;
    private final Map<Slot, int[]> positions = new LinkedHashMap<>();
    private Optional<Button> previous = Optional.empty();
    private Optional<Button> next = Optional.empty();
    private String searchText = "";
    private Optional<Slot> unlearnSlot = Optional.empty();

    /** The slots of the menu of {@code screen}. */
    ExchangePanel(CodexScreen screen) {
        this.screen = screen;
        this.inv = screen.getMenu().transmutationInventory;
    }

    /** Lays out the slots and adds search and page buttons. */
    @Override
    public void init(CodexHost host) {
        layoutSlots(host);
        EditBox search =
                host.add(
                        new EditBox(
                                host.font(),
                                host.left() + 10,
                                host.top() + 22,
                                140,
                                14,
                                Component.empty()));
        search.setValue(searchText);
        search.setResponder(text -> {
            searchText = text;
            inv.updateFilter(text);
        });
        previous =
                Optional.of(
                        host.add(
                                Button.builder(Component.literal("<"), b -> inv.previousPage())
                                        .bounds(host.left() + 156, host.top() + 21, 20, 16)
                                        .build()));
        next =
                Optional.of(
                        host.add(
                                Button.builder(Component.literal(">"), b -> inv.nextPage())
                                        .bounds(host.left() + 180, host.top() + 21, 20, 16)
                                        .build()));
        tick();
    }

    private void layoutSlots(CodexHost host) {
        positions.clear();
        int ox = host.left(), oy = host.top();
        List<Slot> outputs = new ArrayList<>(), inputs = new ArrayList<>();
        Optional<Slot> lock = Optional.empty();
        Optional<Slot> consume = Optional.empty();
        unlearnSlot = Optional.empty();
        List<Slot> main = new ArrayList<>(), hotbar = new ArrayList<>();
        for (Slot s : screen.getMenu().slots) {
            if (s instanceof SlotOutput) outputs.add(s);
            else if (s instanceof SlotInput) inputs.add(s);
            else if (s instanceof SlotLock) lock = Optional.of(s);
            else if (s instanceof SlotConsume) consume = Optional.of(s);
            else if (s instanceof SlotUnlearn) unlearnSlot = Optional.of(s);
            else if (s.container instanceof Inventory)
                (s.getContainerSlot() < 9 ? hotbar : main).add(s);
        }
        // ProjectE fills output slots by their handler index; its ring layout adds them to the menu
        // in a different order,
        // so sorting by menu index leaves gaps in a grid. Sort by handler index to keep the items
        // contiguous.
        outputs.sort(Comparator.comparingInt(Slot::getSlotIndex));
        inputs.sort(Comparator.comparingInt(Slot::getSlotIndex));
        main.sort(Comparator.comparingInt(Slot::getContainerSlot));
        hotbar.sort(Comparator.comparingInt(Slot::getContainerSlot));

        // ProjectE fills handler slots 0-11 with normal items and 12-15 with fuel (the
        // collector_fuel tag: coal, redstone...).
        // getSlotIndex() is the index inside ProjectE's COMBINED inventory (inputs, lock, burn,
        // unlearn, then outputs), so the
        // first output is not 0: make it relative to the lowest output index.
        int firstOutput = outputs.isEmpty() ? 0 : outputs.get(0).getSlotIndex();
        for (Slot out : outputs) {
            int h = out.getSlotIndex() - firstOutput;
            if (h < 12) put(out, ox + 10 + (h % 6) * 20, oy + 50 + (h / 6) * 20);
            else put(out, ox + 146 + ((h - 12) % 2) * 20, oy + 50 + ((h - 12) / 2) * 20);
        }
        for (int i = 0; i < inputs.size(); i++)
            put(inputs.get(i), ox + 10 + (i % 8) * 20, oy + 108 + (i / 8) * 20);
        consume.ifPresent(s -> put(s, ox + 196, oy + 52));
        unlearnSlot.ifPresent(s -> put(s, ox + 196, oy + 76));
        lock.ifPresent(s -> put(s, ox + 196, oy + 100));
        for (int i = 0; i < main.size(); i++)
            put(main.get(i), ox + 10 + (i % 9) * 18, oy + 142 + (i / 9) * 18);
        for (int i = 0; i < hotbar.size(); i++) put(hotbar.get(i), ox + 10 + i * 18, oy + 200);
    }

    private void put(Slot slot, int x, int y) {
        positions.put(slot, new int[] {x, y});
    }

    /** Enables the page buttons as ProjectE allows. */
    @Override
    public void tick() {
        previous.ifPresent(b -> b.active = inv.hasPreviousPage());
        next.ifPresent(b -> b.active = inv.hasNextPage());
    }

    /** The slot drawn at this point. */
    @Override
    public Optional<Slot> slotAt(double mx, double my) {
        for (Map.Entry<Slot, int[]> e : positions.entrySet()) {
            int[] p = e.getValue();
            if (mx >= p[0] && mx < p[0] + 16 && my >= p[1] && my < p[1] + 16)
                return Optional.of(e.getKey());
        }
        return Optional.empty();
    }

    /** Draws labels, EMC and every slot. */
    @Override
    public void render(CodexHost host, GuiGraphics g, int mx, int my, float pt) {
        int ox = host.left(), oy = host.top();
        g.drawString(host.font(), screen.getTitle(), ox + 10, oy + 8, 0xE8C060, false);
        Component emc =
                Component.literal("EMC: ")
                        .append(TransmutationEMCFormatter.formatEMC(inv.getAvailableEmc()));
        g.drawString(
                host.font(),
                emc,
                ox + CodexConstants.WIDTH - 10 - host.font().width(emc),
                oy + 8,
                0x5CC8E8,
                false);

        label(host, g, "Learned items", ox + 10, oy + 39);
        label(host, g, "Fuel", ox + 146, oy + 39);
        label(host, g, "Inputs", ox + 10, oy + 97);
        label(
                host,
                g,
                inv.learnFlag > 0 ? "Learned!" : "Burn",
                ox + 218,
                oy + 56,
                inv.learnFlag > 0 ? 0x66FF66 : 0xA89870);
        boolean forgotten =
                // ProjectE keeps the item in the slot once it is forgotten
                unlearnSlot.map(Slot::hasItem).orElse(false);
        label(
                host,
                g,
                forgotten ? "Forgot!" : "Forget",
                ox + 218,
                oy + 80,
                forgotten ? 0xFF6666 : 0xA89870);
        label(host, g, "Lock", ox + 218, oy + 104);

        for (Map.Entry<Slot, int[]> e : positions.entrySet()) {
            int x = e.getValue()[0], y = e.getValue()[1];
            g.fill(x - 1, y - 1, x + 17, y + 17, 0xFF5A4020);
            g.fill(x, y, x + 16, y + 16, 0xFF241810);
            ItemStack stack = e.getKey().getItem();
            if (!stack.isEmpty()) {
                g.renderItem(stack, x, y);
                g.renderItemDecorations(host.font(), stack, x, y);
            }
            if (screen.hoveredSlotForPanel().filter(e.getKey()::equals).isPresent())
                g.fill(x, y, x + 16, y + 16, 0x80FFFFFF);
        }
    }

    private static void label(CodexHost host, GuiGraphics g, String text, int x, int y) {
        label(host, g, text, x, y, 0xA89870);
    }

    private static void label(CodexHost host, GuiGraphics g, String text, int x, int y, int color) {
        g.drawString(host.font(), text, x, y, color, false);
    }
}
