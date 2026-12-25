package com.equivalentaccess.shared.platform;

import com.equivalentaccess.core.constants.ModConstants;
import com.equivalentaccess.shared.economy.Wallet;
import java.math.BigInteger;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;
import moze_intel.projecte.api.ItemInfo;
import moze_intel.projecte.api.capabilities.IKnowledgeProvider;
import moze_intel.projecte.api.capabilities.PECapabilities;
import moze_intel.projecte.api.proxy.IEMCProxy;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;

/**
 * The only class that reaches ProjectE's player data. An error inside ProjectE is logged and counts
 * as a failed operation, so that it cannot take the server down.
 */
public final class ProjectE {
    /** The player's EMC, or empty when the player has no ProjectE account. */
    public Optional<BigInteger> emc(ServerPlayer player) {
        return guarded("read EMC", () -> knowledge(player).map(IKnowledgeProvider::getEmc))
                .flatMap(Function.identity());
    }

    /** A wallet over the player's account. */
    public Wallet wallet(ServerPlayer player) {
        return new Wallet() {
            /** Removes the EMC only when the account holds it. */
            @Override
            public boolean tryCharge(long emc) {
                return removeEmc(player, emc);
            }

            /** Adds EMC and syncs it to the client. */
            @Override
            public boolean add(long emc) {
                return addEmc(player, emc);
            }
        };
    }

    /** Teaches one item. True when it was newly learned; items without EMC cannot be learned. */
    public boolean learn(ServerPlayer player, Item item) {
        return guarded(
                        "teach an item",
                        () ->
                                IEMCProxy.INSTANCE.hasValue(item)
                                        && knowledge(player)
                                                .map(k -> addKnowledge(k, player, item))
                                                .orElse(false))
                .orElse(false);
    }

    private static boolean addKnowledge(IKnowledgeProvider k, ServerPlayer player, Item item) {
        ItemInfo info = ItemInfo.fromItem(item);
        if (k.hasKnowledge(info)) return false;
        boolean added = k.addKnowledge(info);
        if (added) k.syncKnowledgeChange(player, info, true);
        return added;
    }

    private boolean addEmc(ServerPlayer player, long amount) {
        return guarded(
                        "add EMC",
                        () ->
                                knowledge(player)
                                        .map(k -> {
                                            k.setEmc(k.getEmc().add(BigInteger.valueOf(amount)));
                                            sync(k, player);
                                            return true;
                                        })
                                        .orElse(false))
                .orElse(false);
    }

    private boolean removeEmc(ServerPlayer player, long amount) {
        if (amount <= 0) return true;
        return guarded(
                        "take EMC",
                        () ->
                                knowledge(player)
                                        .map(k -> {
                                            BigInteger cost = BigInteger.valueOf(amount);
                                            if (k.getEmc().compareTo(cost) < 0) return false;
                                            k.setEmc(k.getEmc().subtract(cost));
                                            sync(k, player);
                                            return true;
                                        })
                                        .orElse(false))
                .orElse(false);
    }

    // The EMC has already changed here, so a failing sync must not report the change as not made.
    private static void sync(IKnowledgeProvider k, ServerPlayer player) {
        try {
            k.syncEmc(player);
        } catch (RuntimeException ex) {
            ModConstants.LOG.error("ProjectE failed to sync EMC", ex);
        }
    }

    private static Optional<IKnowledgeProvider> knowledge(ServerPlayer player) {
        return Optional.ofNullable(player.getCapability(PECapabilities.KNOWLEDGE_CAPABILITY));
    }

    private static <T> Optional<T> guarded(String doing, Supplier<T> call) {
        try {
            return Optional.of(call.get());
        } catch (RuntimeException ex) {
            ModConstants.LOG.error("ProjectE failed to {}", doing, ex);
            return Optional.empty();
        }
    }
}
