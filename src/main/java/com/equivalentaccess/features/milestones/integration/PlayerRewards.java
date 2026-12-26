package com.equivalentaccess.features.milestones.integration;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.economy.knowledge.integration.KnowledgeTeacher;
import com.equivalentaccess.features.milestones.domain.MilestoneRewards;
import com.equivalentaccess.shared.text.Placeholders;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/** Gives one player a milestone's rewards in the game. */
final class PlayerRewards implements MilestoneRewards {
    /** Who is rewarded. */
    private final ServerPlayer player;

    /** Teaches a knowledge set. */
    private final KnowledgeTeacher knowledge;

    /** Rewards for this player, teaching through {@code knowledge}. */
    PlayerRewards(ServerPlayer player, KnowledgeTeacher knowledge) {
        this.player = player;
        this.knowledge = knowledge;
    }

    /** False when the pack has no such set. */
    @Override
    public boolean learn(String setId) {
        return knowledge.learn(player, setId).isPresent();
    }

    /** Runs quietly as the player with full permission; a throwing command is logged. */
    @Override
    public void run(String command) {
        var source = player.createCommandSourceStack().withPermission(4).withSuppressedOutput();
        String filled = Placeholders.fill(command, player.getGameProfile().getName());
        try {
            player.server.getCommands().performPrefixedCommand(source, filled);
        } catch (RuntimeException ex) {
            Constants.Mod.LOG.error("Milestone command '{}' failed", command, ex);
        }
    }

    /** Sends a chat message. */
    @Override
    public void say(String message) {
        player.sendSystemMessage(Component.literal(message).withStyle(ChatFormatting.AQUA));
    }
}
