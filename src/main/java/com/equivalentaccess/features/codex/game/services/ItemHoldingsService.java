package com.equivalentaccess.features.codex.game.services;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.codex.trade.domain.calculators.HeldContentsCalculator;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.TypedDataComponent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * Asks a game stack what {@link HeldContentsCalculator} judges: its item capability and modded
 * data.
 */
public final class ItemHoldingsService {
    /** Text shaped like a UUID, which marks storage kept elsewhere. */
    private static final Pattern UUID_TEXT =
            Pattern.compile("[0-9a-fA-F]{8}(-[0-9a-fA-F]{4}){3}-[0-9a-fA-F]{12}");

    /** Holds functions only: never made. */
    private ItemHoldingsService() {}

    /**
     * What the stack keeps besides what vanilla containers hold.
     *
     * @param counted how many items were already read from the stack's vanilla containers; its
     *     capability only holds something else when it reports more than these
     */
    public static Enums.Holding of(ItemStack stack, HolderLookup.Provider registries, int counted) {
        // another mod's code runs here and must not stop the server
        try {
            List<Tag> data = moddedData(stack, registries);
            return HeldContentsCalculator.judge(
                    data.stream().anyMatch(ItemHoldingsService::namesAnItem),
                    reportsMore(stack, counted),
                    data.stream().anyMatch(ItemHoldingsService::isAnId));
        } catch (RuntimeException ex) {
            Constants.Mod.LOG.warn("Could not look inside {}", stack.getItem(), ex);
            return Enums.Holding.UNKNOWN;
        }
    }

    /** The saved form of every changed component of a mod, and of the free-form custom data. */
    private static List<Tag> moddedData(ItemStack stack, HolderLookup.Provider registries) {
        List<Tag> found = new ArrayList<>();
        for (var change : stack.getComponentsPatch().entrySet()) {
            DataComponentType<?> type = change.getKey();
            ResourceLocation id = BuiltInRegistries.DATA_COMPONENT_TYPE.getKey(type);
            if (type != DataComponents.CUSTOM_DATA
                    && (id == null
                            || id.getNamespace().equals("minecraft")
                            || id.getNamespace().equals(Constants.Mod.MOD_ID))) {
                continue;
            }
            TypedDataComponent<?> component = stack.getComponents().getTyped(type);
            if (component != null) saved(component, registries).ifPresent(found::add);
        }
        return found;
    }

    /** A data component as saved data, if it can be saved. */
    private static <T> Optional<Tag> saved(
            TypedDataComponent<T> component, HolderLookup.Provider registries) {
        var codec = component.type().codec();
        if (codec == null) return Optional.empty();
        return codec.encodeStart(
                        registries.createSerializationContext(NbtOps.INSTANCE), component.value())
                .result();
    }

    /** True when somewhere in the data there is an item in its saved form. */
    private static boolean namesAnItem(Tag tag) {
        if (tag instanceof ListTag list)
            return list.stream().anyMatch(ItemHoldingsService::namesAnItem);
        if (!(tag instanceof CompoundTag compound)) return false;
        if (compound.contains("count") && compound.contains("id", Tag.TAG_STRING)) {
            ResourceLocation id = ResourceLocation.tryParse(compound.getString("id"));
            if (id != null && BuiltInRegistries.ITEM.containsKey(id)) return true;
        }
        return compound.getAllKeys().stream().anyMatch(key -> namesAnItem(compound.get(key)));
    }

    /** True when the data is, or directly holds, a unique identifier. */
    private static boolean isAnId(Tag tag) {
        if (tag instanceof IntArrayTag ints) return ints.size() == 4;
        if (tag instanceof StringTag text) return UUID_TEXT.matcher(text.getAsString()).matches();
        if (tag instanceof CompoundTag compound) {
            return compound.getAllKeys().stream().anyMatch(key -> isAnId(compound.get(key)));
        }
        return false;
    }

    /**
     * Whether the item says it has more inside than was counted; empty when it has no way to say.
     */
    private static Optional<Boolean> reportsMore(ItemStack stack, int counted) {
        // a copy, since looking may make the item set itself up
        IItemHandler inside = stack.copy().getCapability(Capabilities.ItemHandler.ITEM);
        if (inside == null || inside.getSlots() == 0) return Optional.empty();
        long reported = 0;
        for (int slot = 0; slot < inside.getSlots(); slot++) {
            reported += inside.getStackInSlot(slot).getCount();
        }
        return Optional.of(reported > counted);
    }
}
