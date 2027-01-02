package com.equivalentaccess.shared.platform.handlers;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.shared.platform.calculators.PackModelCalculator;
import com.equivalentaccess.shared.platform.formatters.ModIdFormatter;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.BakedModelWrapper;

/**
 * Lets a resource pack give an item a model of its own for each id it can hold, such as one
 * Keepsake per story. A stack without one keeps the item's shared model.
 */
public final class PackModelsHandler {
    /** The item whose models are picked. */
    private final Supplier<? extends Item> item;

    /** The id a stack holds. */
    private final Function<ItemStack, Optional<String>> id;

    /** The models the loaded resource packs give. */
    private final Set<ResourceLocation> found = new HashSet<>();

    /** Picks models of {@code item} by what {@code id} reads from a stack. */
    private PackModelsHandler(
            Supplier<? extends Item> item, Function<ItemStack, Optional<String>> id) {
        this.item = item;
        this.id = id;
    }

    /** Loads the packs' models of {@code item} and draws each stack with its own. */
    public static void register(
            IEventBus modBus,
            Supplier<? extends Item> item,
            Function<ItemStack, Optional<String>> id) {
        PackModelsHandler handler = new PackModelsHandler(item, id);
        modBus.addListener(handler::load);
        modBus.addListener(handler::wrap);
    }

    /** The item's own name, which is also the folder of its models. */
    private String name() {
        return BuiltInRegistries.ITEM.getKey(item.get()).getPath();
    }

    /** Asks the game to load every model the packs have in the item's folder. */
    private void load(ModelEvent.RegisterAdditional event) {
        found.clear();
        Minecraft.getInstance()
                .getResourceManager()
                .listResources(
                        "models/" + PackModelCalculator.folder(name()),
                        path -> path.getPath().endsWith(".json"))
                .keySet()
                .stream()
                .filter(file -> file.getNamespace().equals(Constants.Mod.MOD_ID))
                .map(file -> file.getPath())
                .map(path -> path.substring("models/".length(), path.length() - ".json".length()))
                .map(ModIdFormatter::id)
                .forEach(model -> {
                    found.add(model);
                    event.register(ModelResourceLocation.standalone(model));
                });
    }

    /** Puts the choice in front of the item's shared model. */
    private void wrap(ModelEvent.ModifyBakingResult event) {
        event.getModels()
                .computeIfPresent(
                        ModelResourceLocation.inventory(ModIdFormatter.id(name())),
                        (key, shared) -> new ById(shared));
    }

    /** The pack's model for the stack's id, empty when it has none. */
    private Optional<BakedModel> own(ItemStack stack) {
        return id.apply(stack)
                .flatMap(held -> PackModelCalculator.path(name(), held))
                .map(ModIdFormatter::id)
                .filter(found::contains)
                .map(model ->
                        Minecraft.getInstance()
                                .getModelManager()
                                .getModel(ModelResourceLocation.standalone(model)));
    }

    /** The shared model, which hands over to the stack's own when a pack has one. */
    private final class ById extends BakedModelWrapper<BakedModel> {
        /** The choice the game asks for before it draws. */
        private final ItemOverrides choice =
                new ItemOverrides() {
                    @Override
                    @Nullable
                    public BakedModel resolve(
                            BakedModel model,
                            ItemStack stack,
                            @Nullable ClientLevel level,
                            @Nullable LivingEntity entity,
                            int seed) {
                        return own(stack)
                                .orElseGet(() ->
                                        originalModel
                                                .getOverrides()
                                                .resolve(
                                                        originalModel, stack, level, entity, seed));
                    }
                };

        /** Wraps the item's shared model. */
        private ById(BakedModel shared) {
            super(shared);
        }

        @Override
        public ItemOverrides getOverrides() {
            return choice;
        }
    }
}
