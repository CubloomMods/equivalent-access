package com.equivalentaccess.features.bestiary.integration;

import com.equivalentaccess.app.FeatureSlice;
import com.equivalentaccess.features.bestiary.data.JsonBestiaryRepository;
import com.equivalentaccess.features.bestiary.domain.BestiaryRepository;
import com.equivalentaccess.features.bestiary.domain.CreatureSettings;
import com.equivalentaccess.features.summon.domain.LootRule;
import com.equivalentaccess.features.summon.domain.SummonRules;
import com.equivalentaccess.shared.platform.ModPaths;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

/** The Bestiary: what the pack says about each creature. */
public final class BestiarySlice implements FeatureSlice {
    private final BestiaryRepository repository =
            new JsonBestiaryRepository(ModPaths.config(""), () -> System.nanoTime() / 1_000_000);

    /** Returns "bestiary". */
    @Override
    public String name() {
        return "bestiary";
    }

    /** Adds the saved data and counts kills. */
    @Override
    public void registerCommon(IEventBus modBus) {
        BestiaryData.ATTACHMENTS.register(modBus);
        NeoForge.EVENT_BUS.addListener(
                EventPriority.LOWEST, LivingDeathEvent.class, KillCounter::onDeath);
    }

    /** The settings of one creature, by the current rules. */
    CreatureSettings settings(String entityId) {
        boolean tagged =
                BuiltInRegistries.ENTITY_TYPE
                        .getOptional(ResourceLocation.tryParse(entityId))
                        .map(type -> type.is(Tags.EntityTypes.BOSSES))
                        .orElse(false);
        return repository.rules().resolve(entityId, tagged, repository.override(entityId));
    }

    /** What sigils may do, by these settings. */
    public SummonRules summonRules() {
        return new SummonRules() {
            /** Whether the creature has a sigil. */
            @Override
            public boolean allows(String entityId) {
                return settings(entityId).sigil();
            }

            /** The creature's loot settings. */
            @Override
            public LootRule loot(String entityId) {
                CreatureSettings settings = settings(entityId);
                return new LootRule(settings.loot(), settings.keep());
            }
        };
    }
}
