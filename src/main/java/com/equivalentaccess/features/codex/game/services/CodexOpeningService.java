package com.equivalentaccess.features.codex.game.services;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.constants.Enums.CodexWay;
import com.equivalentaccess.features.codex.domain.entities.AccessSettingsEntity;
import com.equivalentaccess.features.codex.game.menus.CodexMenu;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

/** Opens the Codex by the key, the table or the tablet, while the world leaves that way on. */
public final class CodexOpeningService {
    /** Which ways of opening the world's settings allow. */
    private final Supplier<AccessSettingsEntity> access;

    /** Sells, buys and marks for a player. */
    private final CodexTradingService trading;

    /** Opens menus that trade through {@code trading}, by the ways {@code access} allows. */
    public CodexOpeningService(Supplier<AccessSettingsEntity> access, CodexTradingService trading) {
        this.access = access;
        this.trading = trading;
    }

    /** Opens by the key, which needs nothing in reach. */
    public void byKey(Player player) {
        open(player, CodexWay.KEY, holder -> true, Constants.Codex.NO_KEPT_SLOT);
    }

    /**
     * Opens by the {@code table} at {@code pos}, for as long as the player could still use that
     * table.
     */
    public void atTable(Player player, BlockPos pos, Block table) {
        Level level = player.level();
        open(
                player,
                CodexWay.TABLE,
                holder ->
                        holder.level() == level
                                && level.getBlockState(pos).is(table)
                                && holder.canInteractWithBlock(
                                        pos, Constants.Codex.TABLE_EXTRA_REACH),
                Constants.Codex.NO_KEPT_SLOT);
    }

    /**
     * Opens by the {@code tablet} in {@code hand}, which stays in its slot for as long as the menu
     * is up.
     */
    public void withTablet(Player player, InteractionHand hand, Item tablet) {
        int slot =
                hand == InteractionHand.MAIN_HAND
                        ? player.getInventory().selected
                        : Inventory.SLOT_OFFHAND;
        open(
                player,
                CodexWay.TABLET,
                holder -> holder.getInventory().getItem(slot).is(tablet),
                slot);
    }

    /**
     * Opens the Codex if the world leaves {@code way} on; {@code stillThere} says whether what the
     * player opened it with is still in reach, and {@code kept} which inventory slot to hold still.
     */
    private void open(Player player, CodexWay way, Predicate<Player> stillThere, int kept) {
        if (!(player instanceof ServerPlayer sp) || !sp.isAlive() || sp.isSpectator()) return;
        if (!access.get().allows(way)) {
            // the key is silent, so that only using the table or the tablet tells of it
            if (way != CodexWay.KEY) {
                sp.displayClientMessage(
                        Component.translatable("message.equivalent_access.codex_off"), true);
            }
            return;
        }
        sp.openMenu(
                new SimpleMenuProvider(
                        (id, inventory, p) ->
                                new CodexMenu(
                                        id,
                                        inventory,
                                        Optional.of(trading),
                                        holder ->
                                                access.get().allows(way) && stillThere.test(holder),
                                        kept),
                        Component.translatable("container.equivalent_access.codex")),
                data -> data.writeVarInt(kept));
        trading.sendMarks(sp);
        trading.sendCatalog(sp);
    }
}
