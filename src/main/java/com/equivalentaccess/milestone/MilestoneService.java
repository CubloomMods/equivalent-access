package com.equivalentaccess.milestone;

import com.equivalentaccess.core.ConfigFile;
import com.equivalentaccess.core.EquivalentAccess;
import com.equivalentaccess.core.PlayerStats;
import com.equivalentaccess.knowledge.KnowledgeSlice;
import com.equivalentaccess.projecte.ProjectEBridge;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.math.BigInteger;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Checks each online player's EMC against the milestone list and applies each milestone once. */
final class MilestoneService {
    private static final ConfigFile<List<Milestone>> MILESTONES =
            new ConfigFile<>("milestones.json", Milestone.SAMPLE, Milestone::parseAll);

    private MilestoneService() {}

    static void onServerTick(MinecraftServer server) {
        if (server.getTickCount() % 40 != 0) return;
        List<Milestone> all = MILESTONES.get();
        if (all.isEmpty()) return;
        for (ServerPlayer player : server.getPlayerList().getPlayers()) check(server, player, all);
    }

    private static void check(MinecraftServer server, ServerPlayer player, List<Milestone> all) {
        BigInteger emc = ProjectEBridge.emc(player).orElse(null);
        if (emc == null) return;
        Set<String> reached = player.getData(MilestoneSlice.REACHED.get());
        for (Milestone m : all) {
            if (reached.contains(m.id()) || PlayerStats.get(player, m.stat()).compareTo(BigInteger.valueOf(m.emc())) < 0) continue;
            Set<String> updated = new HashSet<>(reached);
            updated.add(m.id());
            player.setData(MilestoneSlice.REACHED.get(), updated);
            reached = updated;
            apply(server, player, m);
        }
    }

    private static void apply(MinecraftServer server, ServerPlayer player, Milestone m) {
        EquivalentAccess.LOG.info("Milestone '{}' reached by {}", m.id(), player.getGameProfile().getName());
        if (m.knowledgeSet() != null) {
            int learned = KnowledgeSlice.learnSet(player, m.knowledgeSet());
            if (learned < 0) EquivalentAccess.LOG.warn("Milestone '{}': unknown knowledge set '{}'", m.id(), m.knowledgeSet());
        }
        var source = player.createCommandSourceStack().withPermission(4).withSuppressedOutput();
        for (String cmd : m.commands()) {
            server.getCommands().performPrefixedCommand(source, cmd.replace("%player%", player.getGameProfile().getName()));
        }
        if (m.message() != null) {
            player.sendSystemMessage(Component.literal(m.message()).withStyle(ChatFormatting.AQUA));
        }
    }
}
