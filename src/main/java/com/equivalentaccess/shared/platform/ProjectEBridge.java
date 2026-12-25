package com.equivalentaccess.shared.platform;

import java.math.BigInteger;
import java.util.Optional;
import moze_intel.projecte.api.ItemInfo;
import moze_intel.projecte.api.capabilities.IKnowledgeProvider;
import moze_intel.projecte.api.capabilities.PECapabilities;
import moze_intel.projecte.api.proxy.IEMCProxy;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

/**
 * The only class that talks to ProjectE's player data. Slices depend on this instead of on ProjectE
 * directly, so an API change touches one file.
 */
public final class ProjectEBridge {
    private ProjectEBridge() {}

    public static Optional<IKnowledgeProvider> knowledge(ServerPlayer player) {
        return Optional.ofNullable(player.getCapability(PECapabilities.KNOWLEDGE_CAPABILITY));
    }

    /** Adds EMC to the player's account and syncs it to the client. */
    public static boolean addEmc(ServerPlayer player, long amount) {
        return knowledge(player)
                .map(k -> {
                    k.setEmc(k.getEmc().add(BigInteger.valueOf(amount)));
                    k.syncEmc(player);
                    return true;
                })
                .orElse(false);
    }

    /**
     * Removes EMC if the account holds at least that much. Returns false (and changes nothing)
     * otherwise.
     */
    public static boolean tryRemoveEmc(ServerPlayer player, long amount) {
        if (amount <= 0) return true;
        return knowledge(player)
                .map(k -> {
                    BigInteger cost = BigInteger.valueOf(amount);
                    if (k.getEmc().compareTo(cost) < 0) return false;
                    k.setEmc(k.getEmc().subtract(cost));
                    k.syncEmc(player);
                    return true;
                })
                .orElse(false);
    }

    public static Optional<BigInteger> emc(ServerPlayer player) {
        return knowledge(player).map(IKnowledgeProvider::getEmc);
    }

    /** True if ProjectE gives this item an EMC value (items without EMC cannot be learned). */
    public static boolean hasEmc(ItemLike item) {
        return IEMCProxy.INSTANCE.hasValue(item);
    }

    /** Teaches one item. Returns true if it was newly learned. */
    public static boolean learn(ServerPlayer player, ItemLike item) {
        if (!hasEmc(item)) return false;
        return knowledge(player)
                .map(k -> {
                    ItemInfo info = ItemInfo.fromItem(item);
                    if (k.hasKnowledge(info)) return false;
                    boolean added = k.addKnowledge(info);
                    if (added) k.syncKnowledgeChange(player, info, true);
                    return added;
                })
                .orElse(false);
    }

    public static boolean learn(ServerPlayer player, ItemStack stack) {
        return learn(player, stack.getItem());
    }
}
