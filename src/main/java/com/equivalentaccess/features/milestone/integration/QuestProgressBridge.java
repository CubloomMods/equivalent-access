package com.equivalentaccess.features.milestone.integration;

import com.equivalentaccess.core.constants.MilestoneConstants;
import com.equivalentaccess.core.constants.ModConstants;
import com.equivalentaccess.features.condition.integration.PlayerFacts;
import com.equivalentaccess.features.condition.integration.PlayerStats;
import com.equivalentaccess.features.milestone.domain.Milestone;
import com.equivalentaccess.features.milestone.domain.MilestoneRepository;
import com.equivalentaccess.features.milestone.domain.Progress;
import com.equivalentaccess.features.milestone.usecases.QuestProgressParams;
import com.equivalentaccess.features.milestone.usecases.QuestProgressUseCase;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.List;
import java.util.Optional;
import net.minecraft.server.level.ServerPlayer;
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
final class QuestProgressBridge {
    private final java.util.concurrent.atomic.AtomicInteger setUp =
            new java.util.concurrent.atomic.AtomicInteger();

    private final MilestoneRepository milestones;
    private final QuestProgressUseCase progress;
    private final PlayerStats stats;

    /** Shows the progress of {@code milestones} on FTB Quests tasks. */
    QuestProgressBridge(
            MilestoneRepository milestones, QuestProgressUseCase progress, PlayerStats stats) {
        this.milestones = milestones;
        this.progress = progress;
        this.stats = stats;
    }

    /** Listens for custom tasks when FTB Quests is loaded. */
    void register() {
        if (!ModList.get().isLoaded(MilestoneConstants.QUEST_MOD)) return;
        try {
            ClassLoader loader = QuestProgressBridge.class.getClassLoader();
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
            ModConstants.LOG.info("Quest progress bars: listening for FTB Quests custom tasks");
        } catch (ReflectiveOperationException | LinkageError | RuntimeException ex) {
            ModConstants.LOG.warn(
                    "Quest progress bars are off: FTB Quests looks different from what was expected ({})",
                    ex.toString());
        }
    }

    private void onTask(ClassLoader loader, Object event) {
        try {
            if (ServerLifecycleHooks.getCurrentServer() == null)
                return; // a remote client has no milestones.json; the server sends the bar
            Object task = event.getClass().getMethod("getTask").invoke(event);
            String code = (String) task.getClass().getMethod("getCodeString").invoke(task);
            List<Milestone> named = milestones.current().forTask(code);
            if (named.isEmpty()) return;
            Class<?> taskClass = task.getClass();
            taskClass
                    .getMethod("setMaxProgress", long.class)
                    .invoke(task, Progress.maxOf(named.get(0).requires()));
            taskClass
                    .getMethod("setCheckTimer", int.class)
                    .invoke(task, MilestoneConstants.QUEST_CHECK_TICKS);
            Class<?> checkClass =
                    Class.forName(
                            "dev.ftb.mods.ftbquests.quest.task.CustomTask$Check", true, loader);
            Object check =
                    Proxy.newProxyInstance(loader, new Class<?>[] {checkClass}, new Check(code));
            taskClass.getMethod("setCheck", checkClass).invoke(task, check);
            if (setUp.incrementAndGet() == 1)
                ModConstants.LOG.info(
                        "Quest progress: first progress bar set up (task {}, length {})",
                        code,
                        Progress.maxOf(named.get(0).requires()));
            ModConstants.LOG.debug(
                    "Quest progress: task {} follows milestone {}", code, named.get(0).id());
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ex) {
            ModConstants.LOG.warn(
                    "Quest progress: could not set up a custom task ({})", ex.toString());
        }
    }

    /**
     * The check FTB Quests runs for one task every MilestoneConstants.QUEST_CHECK_TICKS for a
     * player who has not finished it.
     */
    private final class Check implements InvocationHandler {
        private final String code;

        /** Follows the milestones of one task code. */
        Check(String code) {
            this.code = code;
        }

        /** Writes the player progress when it moved forward. */
        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            try {
                return check(method, args);
            } catch (ReflectiveOperationException | RuntimeException | LinkageError ex) {
                ModConstants.LOG.warn("Quest progress: could not check a task", ex);
                return null; // FTB Quests expects nothing back
            }
        }

        private Object check(Method method, Object[] args) throws ReflectiveOperationException {
            if (!method.getName().equals("check")) return null;
            Object data = args[0];
            ServerPlayer player = (ServerPlayer) args[1];
            Optional<Progress> found =
                    progress.execute(
                            new QuestProgressParams(
                                    code, facts -> new PlayerFacts(player, facts, stats)));
            if (found.isEmpty()) return null;
            long value = found.get().value();
            long have = (Long) data.getClass().getMethod("getProgress").invoke(data);
            if (value > have)
                data.getClass().getMethod("setProgress", long.class).invoke(data, value);
            return null;
        }
    }
}
