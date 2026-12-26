package com.equivalentaccess.features.milestones.integration;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.economy.condition.game.gateways.PlayerFactGateway;
import com.equivalentaccess.features.economy.condition.game.services.PlayerStatsService;
import com.equivalentaccess.features.milestones.domain.Progress;
import com.equivalentaccess.features.milestones.usecases.QuestProgressParams;
import com.equivalentaccess.features.milestones.usecases.QuestProgressUseCase;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.util.Optional;
import net.minecraft.server.level.ServerPlayer;

/** The check FTB Quests runs every few seconds for a player who has not finished one task. */
final class QuestCheck implements InvocationHandler {
    /** Works out how far the player is. */
    private final QuestProgressUseCase progress;

    /** The players' statistics. */
    private final PlayerStatsService stats;

    /** The code of the quest task. */
    private final String code;

    /** Follows the milestones of one task code. */
    QuestCheck(QuestProgressUseCase progress, PlayerStatsService stats, String code) {
        this.progress = progress;
        this.stats = stats;
        this.code = code;
    }

    /** Writes the player progress when it moved forward. */
    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        try {
            return check(method, args);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ex) {
            Constants.Mod.LOG.warn("Quest progress: could not check a task", ex);
            return null; // FTB Quests expects nothing back
        }
    }

    /** Writes progress into the quest data when it grew. */
    private Object check(Method method, Object[] args) throws ReflectiveOperationException {
        if (!method.getName().equals("check")) return null;
        Object data = args[0];
        ServerPlayer player = (ServerPlayer) args[1];
        Optional<Progress> found =
                progress.execute(
                        new QuestProgressParams(
                                code, facts -> new PlayerFactGateway(player, facts, stats)));
        if (found.isEmpty()) return null;
        long value = found.get().value();
        long have = (Long) data.getClass().getMethod("getProgress").invoke(data);
        if (value > have) data.getClass().getMethod("setProgress", long.class).invoke(data, value);
        return null;
    }
}
