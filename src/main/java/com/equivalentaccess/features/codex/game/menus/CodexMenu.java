package com.equivalentaccess.features.codex.game.menus;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.codex.CodexSlice;
import com.equivalentaccess.features.codex.domain.states.CursorOriginState;
import com.equivalentaccess.features.codex.game.services.CodexTradingService;
import com.equivalentaccess.features.codex.game.states.CodexSessionState;
import com.equivalentaccess.features.codex.game.states.PendingSaleState;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * The menu of the Codex: the player's inventory and a sell slot. The sell slot never holds
 * anything: putting something there, or shift-clicking it in the inventory, offers it for sale
 * where it is. It also remembers whether what the mouse holds was bought here.
 */
public final class CodexMenu extends AbstractContainerMenu implements CodexSessionState {
    /** Selling and buying; empty on the client. */
    private final Optional<CodexTradingService> trading;

    /** Whether the way it was opened still holds. */
    private final Predicate<Player> stillOpen;

    /** The slot of the tablet in use, which may not move, or none. */
    private final int kept;

    /** The sale that waits for a yes. */
    private Optional<PendingSaleState> pending = Optional.empty();

    /** Whether this tab shows the item slots. */
    private boolean slotsShown = true;

    /** Where what the mouse holds came from. */
    private final CursorOriginState origin = new CursorOriginState();

    /** Numbers the questions, so that an old answer is ignored. */
    private int questions;

    /**
     * {@code trading} is there on the server and empty on the client. {@code stillOpen} says
     * whether the way the player came in still holds. {@code kept} is the inventory slot of the
     * tablet in use, which may not be moved, or {@link Constants.Codex#NO_KEPT_SLOT}.
     */
    public CodexMenu(
            int containerId,
            Inventory inventory,
            Optional<CodexTradingService> trading,
            Predicate<Player> stillOpen,
            int kept) {
        super(CodexSlice.MENU.get(), containerId);
        this.trading = trading;
        this.stillOpen = stillOpen;
        this.kept = kept;
        for (int i = 0; i < Constants.Codex.INVENTORY_SLOTS; i++) {
            // the main inventory first, then the hotbar, as vanilla lays them out
            int index = i < 27 ? i + 9 : i - 27;
            int row = i < 27 ? i / 9 : 3;
            addSlot(
                    shown(
                            inventory,
                            index,
                            Constants.Codex.INVENTORY_X + i % 9 * 18,
                            Constants.Codex.INVENTORY_Y + row * 18 + (row == 3 ? 4 : 0)));
        }
        addSlot(
                new Slot(
                        new SimpleContainer(1), 0, Constants.Codex.SELL_X, Constants.Codex.SELL_Y) {
                    /** Takes nothing by hand: the sell slot sells through the server. */
                    @Override
                    public boolean mayPlace(ItemStack stack) {
                        return false;
                    }

                    /** Hides the slot with its tab. */
                    @Override
                    public boolean isActive() {
                        return slotsShown;
                    }
                });
    }

    /** A player slot that hides with the tab and cannot move the tablet in use. */
    private Slot shown(Inventory inventory, int inventorySlot, int x, int y) {
        return new Slot(inventory, inventorySlot, x, y) {
            /** Hides the slot with its tab. */
            @Override
            public boolean isActive() {
                return slotsShown;
            }

            /** Keeps the tablet in use where it is. */
            @Override
            public boolean mayPickup(Player player) {
                return inventorySlot != kept && super.mayPickup(player);
            }

            /** Nothing may be put over the tablet in use. */
            @Override
            public boolean mayPlace(ItemStack stack) {
                return inventorySlot != kept && super.mayPlace(stack);
            }
        };
    }

    /** Hides the slots while another page than the collection is shown. Client only. */
    public void showSlots(boolean shown) {
        slotsShown = shown;
    }

    /** A number no earlier question of this menu had. */
    public int nextQuestion() {
        return ++questions;
    }

    /** Where what the mouse holds came from. */
    public CursorOriginState origin() {
        return origin;
    }

    /** The sale that waits for a yes. */
    public Optional<PendingSaleState> pending() {
        return pending;
    }

    /** Holds a sale until the player answers, or drops it. */
    public void setPending(Optional<PendingSaleState> sale) {
        pending = sale;
    }

    /** A click on the sell slot sells the cursor: all of it, or one with the right button. */
    @Override
    public void clicked(int slotId, int button, ClickType type, Player player) {
        // a number key or the swap key moves a slot that was not the one clicked
        if (type == ClickType.SWAP && button == kept) return;
        if (slotId != Constants.Codex.SELL_SLOT) {
            ItemStack held = getCarried().copy();
            super.clicked(slotId, button, type, player);
            origin.clicked(
                    getCarried().isEmpty(), ItemStack.isSameItemSameComponents(held, getCarried()));
            return;
        }
        if (type == ClickType.PICKUP && player instanceof ServerPlayer seller) {
            int amount = button == 1 ? 1 : getCarried().getCount();
            trading.ifPresent(t -> t.sell(seller, this, Constants.Codex.CURSOR, amount, false));
        }
    }

    /** Shift-clicking an inventory slot sells what is in it. */
    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (index < Constants.Codex.INVENTORY_SLOTS && player instanceof ServerPlayer seller) {
            int amount = getSlot(index).getItem().getCount();
            trading.ifPresent(t -> t.sell(seller, this, index, amount, false));
        }
        return ItemStack.EMPTY;
    }

    /** Open as long as the player could open it. */
    @Override
    public boolean stillValid(Player player) {
        return player.isAlive() && !player.isSpectator() && stillOpen.test(player);
    }
}
