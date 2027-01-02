package com.equivalentaccess.features.skills.game.services;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.CommandFailedException;
import com.equivalentaccess.features.codex.game.repositories.PlayerPurchaseRecordsRepository;
import com.equivalentaccess.features.economy.domain.gateways.CommandGateway;
import com.equivalentaccess.features.economy.game.gateways.PlayerFactGateway;
import com.equivalentaccess.features.economy.game.gateways.ServerCommandGateway;
import com.equivalentaccess.features.economy.game.services.AccountsService;
import com.equivalentaccess.features.economy.game.services.PlayerStatsService;
import com.equivalentaccess.features.skills.domain.calculators.ReapplyCommandsCalculator;
import com.equivalentaccess.features.skills.domain.calculators.RespawnHealthCalculator;
import com.equivalentaccess.features.skills.domain.calculators.SkillTreeCalculator;
import com.equivalentaccess.features.skills.domain.entities.SchoolEntity;
import com.equivalentaccess.features.skills.domain.entities.SchoolViewEntity;
import com.equivalentaccess.features.skills.domain.mappers.SchoolViewMapper;
import com.equivalentaccess.features.skills.domain.repositories.SchoolRepository;
import com.equivalentaccess.features.skills.domain.usecases.BuySkillParams;
import com.equivalentaccess.features.skills.domain.usecases.BuySkillResult;
import com.equivalentaccess.features.skills.domain.usecases.BuySkillUseCase;
import com.equivalentaccess.features.skills.domain.usecases.PressSkillButtonParams;
import com.equivalentaccess.features.skills.domain.usecases.PressSkillButtonUseCase;
import com.equivalentaccess.features.skills.game.payloads.SkillsStatePayload;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.UUID;
import java.util.function.BiPredicate;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

/** Server side of the Skills page: sends what a player sees, buys and reapplies. */
public final class SkillService {
    /** The pack's schools. */
    private final SchoolRepository schools;

    /** Decides a purchase. */
    private final BuySkillUseCase buy;

    /** The players' money. */
    private final AccountsService accounts;

    /** The players' statistics. */
    private final PlayerStatsService stats;

    /** The health of players on their way back from the End. */
    private final Map<UUID, Float> kept = new HashMap<>();

    /** Whether the world has the feature on. */
    private final BooleanSupplier on;

    /** Sells from {@code schools}, paid from {@code accounts}. */
    public SkillService(
            SchoolRepository schools,
            AccountsService accounts,
            PlayerStatsService stats,
            BooleanSupplier on) {
        this.on = on;
        this.schools = schools;
        this.buy = new BuySkillUseCase(schools);
        this.accounts = accounts;
        this.stats = stats;
    }

    /** Sends the player every school. */
    public void sendState(ServerPlayer player) {
        // schools usually declare the same facts, and reading them saves the player once each time
        Map<Map<String, String>, PlayerFactGateway> facts = new HashMap<>();
        Function<SchoolEntity, PlayerFactGateway> factsOf =
                school ->
                        facts.computeIfAbsent(
                                school.facts(),
                                paths -> new PlayerFactGateway(player, paths, stats));
        BiPredicate<String, String> bought = bought(player);
        List<SchoolViewEntity> views =
                // no schools takes the tab away
                (on.getAsBoolean() ? schools.all() : List.<SchoolEntity>of())
                        .stream()
                                .map(school ->
                                        SchoolViewMapper.view(
                                                SkillTreeCalculator.stand(
                                                        school, factsOf.apply(school), bought)))
                                .toList();
        PacketDistributor.sendToPlayer(player, new SkillsStatePayload(views));
    }

    /** Buys, tells the player the outcome and sends the new state. */
    public void buy(ServerPlayer player, String schoolId, String target) {
        if (!on.getAsBoolean()) return;
        BuySkillResult result =
                buy.execute(
                        new BuySkillParams(
                                schoolId,
                                target,
                                school -> new PlayerFactGateway(player, school.facts(), stats),
                                accounts.of(player),
                                new PlayerPurchaseRecordsRepository(player),
                                new ServerCommandGateway(player)));
        result.name().ifPresent(name -> player.displayClientMessage(message(result, name), true));
        sendState(player);
    }

    /** Runs the pack's button of a skill; the player is told only when it failed. */
    public void press(ServerPlayer player, String schoolId, String skillId) {
        new PressSkillButtonUseCase(schools)
                .execute(
                        new PressSkillButtonParams(
                                schoolId, skillId, new ServerCommandGateway(player)))
                .filter(failure -> failure.reason() == Enums.FailureReason.COMMAND_FAILED)
                .ifPresent(failure ->
                        player.displayClientMessage(
                                Component.translatable(
                                        "message.equivalent_access.skill_button_failed"),
                                true));
        sendState(player);
    }

    /** Remembers the health held on leaving the End, before the new body is capped. */
    public void keepHealth(ServerPlayer original) {
        kept.put(original.getUUID(), original.getHealth());
    }

    /** Drops what is remembered of a player who left. */
    public void forget(UUID player) {
        kept.remove(player);
    }

    /** Runs again what the player's bought skills need after a respawn, then mends the health. */
    public void reapply(ServerPlayer player) {
        float maxBefore = player.getMaxHealth();
        Float held = kept.remove(player.getUUID());
        CommandGateway runner = new ServerCommandGateway(player);
        for (String command : ReapplyCommandsCalculator.commands(schools.all(), bought(player))) {
            try {
                runner.run(command);
            } catch (CommandFailedException ex) {
                Constants.Mod.LOG.warn("Could not reapply a skill: {}", ex.getMessage());
            }
        }
        player.setHealth(
                RespawnHealthCalculator.health(
                        player.getHealth(),
                        maxBefore,
                        player.getMaxHealth(),
                        held == null ? OptionalDouble.empty() : OptionalDouble.of(held)));
    }

    /** Whether the player bought a skill or seal of a school. */
    private static BiPredicate<String, String> bought(ServerPlayer player) {
        PlayerPurchaseRecordsRepository records = new PlayerPurchaseRecordsRepository(player);
        return (school, key) -> records.bought(BuySkillUseCase.recordId(school), key) > 0;
    }

    /** What the player is told of a purchase. */
    private static Component message(BuySkillResult result, String name) {
        if (result.failure().isEmpty()) {
            return Component.translatable("message.equivalent_access.skill_bought", name);
        }
        String key =
                switch (result.failure().get().reason()) {
                    case LOCKED -> "shop_locked";
                    case LIMIT_REACHED -> "skill_owned";
                    case CANNOT_AFFORD -> "shop_cannot_afford";
                    case VERIFY_FAILED -> "shop_verify_failed";
                    case COMMAND_FAILED -> "shop_command_failed";
                    case REFUND_FAILED -> "shop_refund_failed";
                    default -> "skill_broken";
                };
        return Component.translatable("message.equivalent_access." + key);
    }
}
