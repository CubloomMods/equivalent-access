package com.equivalentaccess.features.milestone.integration;

import com.equivalentaccess.core.constants.MilestoneConstants;
import com.equivalentaccess.core.constants.ModConstants;
import com.equivalentaccess.features.condition.integration.PlayerFacts;
import com.equivalentaccess.features.knowledge.integration.KnowledgeSlice;
import com.equivalentaccess.features.milestone.data.JsonMilestoneRepository;
import com.equivalentaccess.features.milestone.data.MilestoneSetModel;
import com.equivalentaccess.features.milestone.domain.Milestone;
import com.equivalentaccess.features.milestone.domain.MilestoneRepository;
import com.equivalentaccess.features.milestone.domain.MilestoneSet;
import com.equivalentaccess.shared.config.JsonFileSource;
import com.equivalentaccess.shared.config.ReloadingConfig;
import com.equivalentaccess.shared.platform.ModPaths;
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
 * (cheap) are checked every MilestoneConstants.STATISTICS_TICKS; milestones that read the player's
 * saved data every MilestoneConstants.SAVED_DATA_TICKS, with one lazy snapshot per player per pass
 * and none when the player has nothing left to reach.
 */
final class MilestoneService {

    private static final MilestoneRepository MILESTONES =
            new JsonMilestoneRepository(
                    new ReloadingConfig<>(
                            new JsonFileSource<>(
                                    ModPaths.config("milestones.json"),
                                    MilestoneConstants.SAMPLE,
                                    MilestoneSetModel::fromJson),
                            MilestoneSetModel::toEntity,
                            MilestoneSetModel.fromJson(new com.google.gson.JsonObject()).toEntity(),
                            System::currentTimeMillis));

    private MilestoneService() {}

    /** The milestones as the file holds them now. */
    static MilestoneSet current() {
        return MILESTONES.current();
    }

    static void onServerTick(MinecraftServer server) {
        int tick = server.getTickCount();
        if (tick % MilestoneConstants.PASS_TICKS != 0) return;
        boolean statistics = tick % MilestoneConstants.STATISTICS_TICKS == 0;
        boolean savedData = tick % MilestoneConstants.SAVED_DATA_TICKS == 0;
        if (!statistics && !savedData) return;
        MilestoneSet set = MILESTONES.current();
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
        ModConstants.LOG.info(
                "Milestone '{}' reached by {}", m.id(), player.getGameProfile().getName());
        if (m.knowledgeSet().isPresent()) {
            int learned = KnowledgeSlice.learnSet(player, m.knowledgeSet().get());
            if (learned < 0)
                ModConstants.LOG.warn(
                        "Milestone '{}': unknown knowledge set '{}'",
                        m.id(),
                        m.knowledgeSet().get());
        }
        var source = player.createCommandSourceStack().withPermission(4).withSuppressedOutput();
        for (String cmd : m.commands()) {
            server.getCommands()
                    .performPrefixedCommand(
                            source, cmd.replace("%player%", player.getGameProfile().getName()));
        }
        if (m.message().isPresent()) {
            player.sendSystemMessage(
                    Component.literal(m.message().get()).withStyle(ChatFormatting.AQUA));
        }
    }
}
