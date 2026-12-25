package com.equivalentaccess.features.milestone.integration;

import com.equivalentaccess.EquivalentAccess;
import com.equivalentaccess.features.condition.integration.PlayerFacts;
import com.equivalentaccess.features.knowledge.integration.KnowledgeSlice;
import com.equivalentaccess.features.milestone.domain.Milestone;
import com.equivalentaccess.features.milestone.domain.MilestoneSet;
import com.equivalentaccess.shared.config.ConfigFile;
import com.equivalentaccess.shared.platform.ProjectEBridge;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/**
 * Checks each online player against the milestone list and applies each milestone once. Statistics
 * (cheap) are checked every STATISTICS_TICKS; milestones that read the player's saved data every
 * SAVED_DATA_TICKS, with one lazy snapshot per player per pass and none when the player has nothing
 * left to reach.
 */
final class MilestoneService {
    static final int STATISTICS_TICKS = 40;
    static final int SAVED_DATA_TICKS = 100;
    private static final int PASS_TICKS = 20; // both intervals are multiples of this

    private static final ConfigFile<MilestoneSet> MILESTONES =
            new ConfigFile<>("milestones.json", MilestoneSet.SAMPLE, MilestoneSet::parse);

    private MilestoneService() {}

    /** The milestones as the file holds them now. */
    static MilestoneSet current() {
        return MILESTONES.get();
    }

    static void onServerTick(MinecraftServer server) {
        int tick = server.getTickCount();
        if (tick % PASS_TICKS != 0) return;
        boolean statistics = tick % STATISTICS_TICKS == 0;
        boolean savedData = tick % SAVED_DATA_TICKS == 0;
        if (!statistics && !savedData) return;
        MilestoneSet set = MILESTONES.get();
        if (set.milestones().isEmpty()) return;
        for (ServerPlayer player : server.getPlayerList().getPlayers())
            check(server, player, set, statistics, savedData);
    }

    private static void check(
            MinecraftServer server,
            ServerPlayer player,
            MilestoneSet set,
            boolean statistics,
            boolean savedData) {
        if (ProjectEBridge.emc(player).isEmpty()) return;
        Set<String> reached = player.getData(MilestoneSlice.REACHED.get());
        List<Milestone> pending = set.pending(reached, statistics, savedData);
        if (pending.isEmpty()) return;
        PlayerFacts facts =
                new PlayerFacts(
                        player, set.facts()); // reads nothing until a condition asks, then once
        for (Milestone m : pending) {
            if (!m.reachedBy(facts)) continue;
            Set<String> updated = new HashSet<>(reached);
            updated.add(m.id());
            player.setData(MilestoneSlice.REACHED.get(), updated);
            reached = updated;
            apply(server, player, m);
        }
    }

    private static void apply(MinecraftServer server, ServerPlayer player, Milestone m) {
        EquivalentAccess.LOG.info(
                "Milestone '{}' reached by {}", m.id(), player.getGameProfile().getName());
        if (m.knowledgeSet() != null) {
            int learned = KnowledgeSlice.learnSet(player, m.knowledgeSet());
            if (learned < 0)
                EquivalentAccess.LOG.warn(
                        "Milestone '{}': unknown knowledge set '{}'", m.id(), m.knowledgeSet());
        }
        var source = player.createCommandSourceStack().withPermission(4).withSuppressedOutput();
        for (String cmd : m.commands()) {
            server.getCommands()
                    .performPrefixedCommand(
                            source, cmd.replace("%player%", player.getGameProfile().getName()));
        }
        if (m.message() != null) {
            player.sendSystemMessage(Component.literal(m.message()).withStyle(ChatFormatting.AQUA));
        }
    }
}
