package com.equivalentaccess.features.milestones.game.gateways;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.economy.condition.game.services.PlayerStatsService;
import com.equivalentaccess.features.milestones.domain.entities.MilestoneEntity;
import com.equivalentaccess.features.milestones.domain.entities.ProgressEntity;
import com.equivalentaccess.features.milestones.domain.repositories.MilestoneRepository;
import com.equivalentaccess.features.milestones.domain.usecases.QuestProgressUseCase;
import com.equivalentaccess.features.milestones.game.handlers.QuestCheckHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.List;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

/**
 * Shows a milestone's progress as the progress bar of the FTB Quests custom task it completes (a
 * milestone's "task"): "12 / 50" instead of a bare colour wheel. FTB Quests is an optional mod, so
 * it is reached by reflection: nothing here is loaded without it, and a version that looks
 * different only costs the bars (a warning is logged), never the game.
 *
 * <p>FTB Quests announces every custom task as it reads the quest book (CustomTaskEvent). For a
 * task some milestone names, the bar's length and a check every few seconds are set; each check
 * writes the player's progress towards the milestone's first condition. FTB Quests sends the length
 * to the clients itself, and the progress is the team's, as for any task.
 */
public final class QuestProgressGateway {
    /** How many bars were set up, to log the first. */
    private final java.util.concurrent.atomic.AtomicInteger setUp =
            new java.util.concurrent.atomic.AtomicInteger();

    /** The pack's milestones. */
    private final MilestoneRepository milestones;

    /** Works out a player's progress. */
    private final QuestProgressUseCase progress;

    /** The players' statistics. */
    private final PlayerStatsService stats;

    /** Shows the progress of {@code milestones} on FTB Quests tasks. */
    public QuestProgressGateway(
            MilestoneRepository milestones,
            QuestProgressUseCase progress,
            PlayerStatsService stats) {
        this.milestones = milestones;
        this.progress = progress;
        this.stats = stats;
    }

    /** Listens for custom tasks when FTB Quests is loaded. */
    public void register() {
        if (!ModList.get().isLoaded(Constants.Milestone.QUEST_MOD)) return;
        try {
            ClassLoader loader = QuestProgressGateway.class.getClassLoader();
            Class<?> eventClass =
                    Class.forName("dev.ftb.mods.ftbquests.events.CustomTaskEvent", true, loader);
            Class<?> actorClass = Class.forName("dev.architectury.event.EventActor", true, loader);
            Object event = eventClass.getField("EVENT").get(null);
            Method register =
                    Class.forName("dev.architectury.event.Event", true, loader)
                            .getMethod("register", Object.class);
            Object pass =
                    Class.forName("dev.architectury.event.EventResult", true, loader)
                            .getMethod("pass")
                            .invoke(null);
            Object actor =
                    Proxy.newProxyInstance(
                            loader,
                            new Class<?>[] {actorClass},
                            (proxy, method, args) -> {
                                if (method.getName().equals("act")) onTask(loader, args[0]);
                                return pass; // an actor answers with a result: pass, so FTB Quests
                                // and every other listener carry on
                            });
            register.invoke(event, actor);
            Constants.Mod.LOG.info("Quest progress bars: listening for FTB Quests custom tasks");
        } catch (ReflectiveOperationException | LinkageError | RuntimeException ex) {
            Constants.Mod.LOG.warn(
                    "Quest progress bars are off: FTB Quests looks different from what was expected ({})",
                    ex.toString());
        }
    }

    /** Sets the length and check of a task some milestone names. */
    private void onTask(ClassLoader loader, Object event) {
        try {
            if (ServerLifecycleHooks.getCurrentServer() == null)
                return; // a remote client has no milestones.json; the server sends the bar
            Object task = event.getClass().getMethod("getTask").invoke(event);
            String code = (String) task.getClass().getMethod("getCodeString").invoke(task);
            List<MilestoneEntity> named = milestones.current().forTask(code);
            if (named.isEmpty()) return;
            Class<?> taskClass = task.getClass();
            taskClass
                    .getMethod("setMaxProgress", long.class)
                    .invoke(task, ProgressEntity.maxOf(named.get(0).requires()));
            taskClass
                    .getMethod("setCheckTimer", int.class)
                    .invoke(task, Constants.Milestone.QUEST_CHECK_TICKS);
            Class<?> checkClass =
                    Class.forName(
                            "dev.ftb.mods.ftbquests.quest.task.CustomTask$Check", true, loader);
            Object check =
                    Proxy.newProxyInstance(
                            loader,
                            new Class<?>[] {checkClass},
                            new QuestCheckHandler(progress, stats, code));
            taskClass.getMethod("setCheck", checkClass).invoke(task, check);
            if (setUp.incrementAndGet() == 1)
                Constants.Mod.LOG.info(
                        "Quest progress: first progress bar set up (task {}, length {})",
                        code,
                        ProgressEntity.maxOf(named.get(0).requires()));
            Constants.Mod.LOG.debug(
                    "Quest progress: task {} follows milestone {}", code, named.get(0).id());
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ex) {
            Constants.Mod.LOG.warn(
                    "Quest progress: could not set up a custom task ({})", ex.toString());
        }
    }
}
