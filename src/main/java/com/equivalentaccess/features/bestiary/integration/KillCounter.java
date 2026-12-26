package com.equivalentaccess.features.bestiary.integration;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.bestiary.domain.BestiaryRepository;
import com.equivalentaccess.features.bestiary.domain.BestiaryRules;
import com.equivalentaccess.features.bestiary.domain.CreatureSettings;
import com.equivalentaccess.features.bestiary.domain.Milestone;
import com.equivalentaccess.features.bestiary.domain.Progress;
import com.equivalentaccess.features.bestiary.sigil.integration.CarriedItems;
import com.equivalentaccess.features.bestiary.sigil.integration.SummonMark;
import com.equivalentaccess.features.bestiary.usecases.ClaimMilestonesParams;
import com.equivalentaccess.features.bestiary.usecases.ClaimMilestonesUseCase;
import com.equivalentaccess.features.economy.account.game.services.AccountsService;
import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Counts a death for the player the game credits it to, which covers arrows and pets. A machine
 * that acts as a player counts nothing.
 */
final class KillCounter {
    /** The pack's rules. */
    private final BestiaryRepository repository;

    /** Settings of creatures. */
    private final SigilOffers offers;

    /** Where milestone coins are paid. */
    private final AccountsService accounts;

    /** Told the player and creature whose line changed. */
    private final BiConsumer<ServerPlayer, String> changed;

    /** Gives the milestones a kill reached. */
    private final ClaimMilestonesUseCase claim = new ClaimMilestonesUseCase();

    /** Counts kills into these. */
    KillCounter(
            BestiaryRepository repository,
            SigilOffers offers,
            AccountsService accounts,
            BiConsumer<ServerPlayer, String> changed) {
        this.changed = changed;
        this.accounts = accounts;
        this.repository = repository;
        this.offers = offers;
    }

    /**
     * Remembers what a creature dropped for the player the game credits. What someone had given it,
     * or it had picked up, is not its drop.
     */
    void onDrops(LivingDropsEvent event) {
        LivingEntity entity = event.getEntity();
        if (!(entity.getKillCredit() instanceof ServerPlayer player)
                || player instanceof FakePlayer
                || entity instanceof ServerPlayer) {
            return;
        }
        CarriedItems carried = CarriedItems.noted(entity);
        List<String> items =
                event.getDrops().stream()
                        .filter(drop -> !carried.given(drop.getItem()))
                        .map(drop -> BuiltInRegistries.ITEM.getKey(drop.getItem().getItem()))
                        .map(Object::toString)
                        .toList();
        if (items.isEmpty()) return;
        String id = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString();
        new PlayerKillBook(player).found(id, items);
        changed.accept(player, id);
    }

    /** Runs after anything that might still cancel the death. */
    void onDeath(LivingDeathEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide() || entity instanceof ServerPlayer) return;
        if (entity.getKillCredit() instanceof ServerPlayer player
                && !(player instanceof FakePlayer)) {
            String id = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString();
            boolean summoned = SummonMark.isOn(entity);
            PlayerKillBook book = new PlayerKillBook(player);
            book.record(id, summoned);
            Progress progress = book.of(id);
            tell(player, id, progress, summoned);
            reward(player, id, progress, summoned);
            changed.accept(player, id);
        }
    }

    /** Tells the player of an unlocked sigil, unless the pack turned notices off. */
    private void tell(ServerPlayer player, String id, Progress progress, boolean summoned) {
        BestiaryRules rules = repository.rules();
        if (!rules.enabled() || !rules.notices()) return;
        CreatureSettings settings = offers.settings(id);
        if (settings.shown() && progress.unlockedNow(settings, summoned)) {
            PacketDistributor.sendToPlayer(player, new UnlockedPayload(id));
        }
    }

    /** Gives what the kill earned among the milestones; the notices can be off, the rewards not. */
    private void reward(ServerPlayer player, String id, Progress progress, boolean summoned) {
        BestiaryRules rules = repository.rules();
        if (!rules.enabled()) return;
        List<Milestone> given =
                claim.execute(
                        new ClaimMilestonesParams(
                                id,
                                player.getGameProfile().getName(),
                                offers.settings(id),
                                progress,
                                summoned,
                                new PlayerClaims(player),
                                accounts.of(player),
                                command -> run(player.server, command)));
        if (!rules.notices()) return;
        for (Milestone each : given) {
            PacketDistributor.sendToPlayer(
                    player,
                    new MilestonePayload(
                            id,
                            each.name(),
                            each.discount(),
                            each.coins(),
                            each.sound().orElse("")));
        }
    }

    /** Runs a milestone's command as the server; its error is logged. */
    private static void run(MinecraftServer server, String command) {
        try {
            server.getCommands()
                    .performPrefixedCommand(
                            server.createCommandSourceStack().withSuppressedOutput(), command);
        } catch (RuntimeException ex) {
            // Another mod's command: its error costs that command, not the server.
            Constants.Mod.LOG.error("Milestone command '{}' threw", command, ex);
        }
    }
}
