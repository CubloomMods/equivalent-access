package com.equivalentaccess.features.bestiary.integration;

import com.equivalentaccess.features.bestiary.domain.BestiaryRepository;
import com.equivalentaccess.features.bestiary.domain.BestiaryRules;
import com.equivalentaccess.features.bestiary.domain.CreatureSettings;
import com.equivalentaccess.features.bestiary.domain.Progress;
import com.equivalentaccess.features.summon.integration.SummonMark;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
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
    private final BestiaryRepository repository;
    private final SigilOffers offers;

    KillCounter(BestiaryRepository repository, SigilOffers offers) {
        this.repository = repository;
        this.offers = offers;
    }

    /** Remembers what a creature dropped for the player the game credits. */
    void onDrops(LivingDropsEvent event) {
        LivingEntity entity = event.getEntity();
        if (!(entity.getKillCredit() instanceof ServerPlayer player)
                || player instanceof FakePlayer
                || entity instanceof ServerPlayer) {
            return;
        }
        List<String> items =
                event.getDrops().stream()
                        .map(drop -> BuiltInRegistries.ITEM.getKey(drop.getItem().getItem()))
                        .map(Object::toString)
                        .toList();
        if (items.isEmpty()) return;
        new PlayerKillBook(player)
                .found(BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString(), items);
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
            tell(player, id, book.of(id), summoned);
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
}
