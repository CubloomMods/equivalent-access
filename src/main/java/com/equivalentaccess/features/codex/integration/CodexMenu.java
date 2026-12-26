package com.equivalentaccess.features.codex.integration;

import com.equivalentaccess.core.constants.CodexConstants;
import com.equivalentaccess.shared.codex.CodexSession;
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
 * where it is.
 */
public final class CodexMenu extends AbstractContainerMenu implements CodexSession {
    private final Optional<CodexTrading> trading;
    private final Predicate<Player> stillOpen;
    private final int kept;
    private Optional<PendingSale> pending = Optional.empty();
    private boolean slotsShown = true;
    private int questions;

    /**
     * {@code trading} is there on the server and empty on the client. {@code stillOpen} says
     * whether the way the player came in still holds. {@code kept} is the inventory slot of the
     * tablet in use, which may not be moved, or {@link CodexConstants#NO_KEPT_SLOT}.
     */
    CodexMenu(
            int containerId,
            Inventory inventory,
            Optional<CodexTrading> trading,
            Predicate<Player> stillOpen,
            int kept) {
        super(CodexSlice.MENU.get(), containerId);
        this.trading = trading;
        this.stillOpen = stillOpen;
        this.kept = kept;
        for (int i = 0; i < CodexConstants.INVENTORY_SLOTS; i++) {
            // the main inventory first, then the hotbar, as vanilla lays them out
            int index = i < 27 ? i + 9 : i - 27;
            int row = i < 27 ? i / 9 : 3;
            addSlot(
                    shown(
                            inventory,
                            index,
                            CodexConstants.INVENTORY_X + i % 9 * 18,
                            CodexConstants.INVENTORY_Y + row * 18 + (row == 3 ? 4 : 0)));
        }
        addSlot(
                new Slot(new SimpleContainer(1), 0, CodexConstants.SELL_X, CodexConstants.SELL_Y) {
                    @Override
                    public boolean mayPlace(ItemStack stack) {
                        return false;
                    }

                    @Override
                    public boolean isActive() {
                        return slotsShown;
                    }
                });
    }

    private Slot shown(Inventory inventory, int inventorySlot, int x, int y) {
        return new Slot(inventory, inventorySlot, x, y) {
            @Override
            public boolean isActive() {
                return slotsShown;
            }

            @Override
            public boolean mayPickup(Player player) {
                return inventorySlot != kept && super.mayPickup(player);
            }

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
    int nextQuestion() {
        return ++questions;
    }

    Optional<PendingSale> pending() {
        return pending;
    }

    void setPending(Optional<PendingSale> sale) {
        pending = sale;
    }

    /** A click on the sell slot sells the cursor: all of it, or one with the right button. */
    @Override
    public void clicked(int slotId, int button, ClickType type, Player player) {
        // a number key or the swap key moves a slot that was not the one clicked
        if (type == ClickType.SWAP && button == kept) return;
        if (slotId != CodexConstants.SELL_SLOT) {
            super.clicked(slotId, button, type, player);
            return;
        }
        if (type == ClickType.PICKUP && player instanceof ServerPlayer seller) {
            int amount = button == 1 ? 1 : getCarried().getCount();
            trading.ifPresent(t -> t.sell(seller, this, CodexConstants.CURSOR, amount, false));
        }
    }

    /** Shift-clicking an inventory slot sells what is in it. */
    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (index < CodexConstants.INVENTORY_SLOTS && player instanceof ServerPlayer seller) {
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
