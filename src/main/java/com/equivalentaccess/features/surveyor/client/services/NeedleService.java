package com.equivalentaccess.features.surveyor.client.services;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.surveyor.client.calculators.NeedleAngleCalculator;
import com.equivalentaccess.features.surveyor.client.states.NeedleSetState;
import com.equivalentaccess.features.surveyor.client.states.NeedleState;
import com.equivalentaccess.features.surveyor.domain.entities.FoundSpotEntity;
import com.equivalentaccess.features.surveyor.game.registries.CompassItemsRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.item.ItemStack;

/** Moves every compass's needle. Another player's shows your own direction to its spot. */
public final class NeedleService {
    /** The swing of each place's needle. */
    private final NeedleSetState needles = new NeedleSetState();

    /** Where the needle of a stack is now, in degrees clockwise from up. */
    public float degrees(ItemStack stack) {
        Entity holder = stack.getEntityRepresentation();
        if (holder == null) holder = Minecraft.getInstance().player;
        if (holder == null) return Constants.Compass.REST_DEGREES;
        long tick = holder.level().getGameTime();
        boolean framed = holder instanceof ItemFrame;
        String place = stack.getOrDefault(CompassItemsRegistry.PLACE.get(), "");
        // a framed compass swings apart from a held one of the same place
        NeedleState state = needles.of(framed ? place + " " + holder.getId() : place);
        // one hung mid search has nobody searching for it
        if (!framed && stack.has(CompassItemsRegistry.SEARCHING.get())) return state.search(tick);
        String here = holder.level().dimension().location().toString();
        if (here.equals(stack.get(CompassItemsRegistry.ASTRAY.get()))) {
            return drift(state, tick);
        }
        FoundSpotEntity spot = stack.get(CompassItemsRegistry.SPOT.get());
        if (spot == null) {
            if (state.searching()) state.flick();
            float sway = Constants.Compass.REST_SWAY * (float) Math.sin(tick / 9.0);
            return state.toward(Constants.Compass.REST_DEGREES + sway, tick);
        }
        if (!spot.dimension().equals(here)) return drift(state, tick);
        return state.toward(
                NeedleAngleCalculator.toward(
                        holder.getX(),
                        holder.getZ(),
                        framed ? holder.getVisualRotationYInDegrees() : holder.getYRot(),
                        spot.x(),
                        spot.z()),
                tick);
    }

    /** Wandering, as a needle does where its place cannot be. */
    private static float drift(NeedleState state, long tick) {
        float drift = (float) (tick * 4.0 + 120.0 * Math.sin(tick / 17.0));
        return state.toward(NeedleAngleCalculator.wrap(drift), tick);
    }
}
