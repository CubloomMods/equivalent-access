package com.equivalentaccess.features.bestiary.game.handlers;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.shared.settings.registries.GameRuleCategoryRegistry;
import java.util.Optional;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.GameRules;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityMobGriefingEvent;

/**
 * Keeps what a sigil summoned, and what it shoots, from damaging blocks unless the game rule allows
 * it. Attacks still hurt, and vanilla's {@code mobGriefing} turned off still stops everything.
 */
public final class SummonGriefHandler {
    /** The game rule, once {@link #registerRule()} has made it. */
    private Optional<GameRules.Key<GameRules.BooleanValue>> rule = Optional.empty();

    /** Adds the game rule, off until someone turns it on; call once, on the game's thread. */
    public void registerRule() {
        rule =
                Optional.of(
                        GameRules.register(
                                Constants.Summon.DAMAGE_RULE,
                                GameRuleCategoryRegistry.category(),
                                GameRules.BooleanValue.create(false)));
    }

    /** Marks what a summoned creature shoots, so that the mark outlasts the creature. */
    public void onJoin(EntityJoinLevelEvent event) {
        if (event.getEntity() instanceof Projectile shot
                && shot.getOwner() != null
                && SummonMarkHandler.isOn(shot.getOwner())) {
            SummonMarkHandler.put(shot);
        }
    }

    /** Refuses a summoned creature, or its shot, that asks to damage blocks. */
    public void onGrief(EntityMobGriefingEvent event) {
        Entity actor = event.getEntity();
        if (!SummonMarkHandler.isOn(actor)) return;
        boolean allowed =
                rule.map(key -> actor.level().getGameRules().getBoolean(key)).orElse(false);
        if (!allowed) event.setCanGrief(false);
    }
}
