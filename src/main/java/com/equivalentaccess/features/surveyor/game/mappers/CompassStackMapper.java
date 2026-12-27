package com.equivalentaccess.features.surveyor.game.mappers;

import com.equivalentaccess.features.surveyor.domain.entities.FoundSpotEntity;
import com.equivalentaccess.features.surveyor.domain.entities.PlaceEntity;
import com.equivalentaccess.features.surveyor.game.formatters.PlaceNameFormatter;
import com.equivalentaccess.features.surveyor.game.registries.CompassItemsRegistry;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Turns a place into the compass handed to a player. */
public final class CompassStackMapper {
    /** No instances: only static members. */
    private CompassStackMapper() {}

    /** The owner's compass of a place, its needle set to what it last found. */
    public static ItemStack map(
            Item item, PlaceEntity place, UUID owner, Optional<FoundSpotEntity> spot) {
        ItemStack stack = new ItemStack(item);
        stack.set(CompassItemsRegistry.PLACE.get(), place.id());
        stack.set(CompassItemsRegistry.OWNER.get(), owner);
        stack.set(CompassItemsRegistry.LOOK.get(), place.look());
        stack.set(
                DataComponents.ITEM_NAME,
                Component.translatable(
                        "item.equivalent_access.compass.named", PlaceNameFormatter.of(place)));
        spot.ifPresent(found -> stack.set(CompassItemsRegistry.SPOT.get(), found));
        return stack;
    }
}
