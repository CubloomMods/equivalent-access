package com.equivalentaccess.features.economy.value.game.gateways;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.economy.value.domain.entities.RecipeEntity;
import com.equivalentaccess.features.economy.value.domain.gateways.GameItemsGateway;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SmithingTransformRecipe;

/** The item registry, tags and recipes of the running game. */
public final class RegistryGameItemsGateway implements GameItemsGateway {
    /** The recipe types that values are worked out from. */
    private static final Set<RecipeType<?>> READ =
            Set.of(
                    RecipeType.CRAFTING,
                    RecipeType.SMELTING,
                    RecipeType.BLASTING,
                    RecipeType.SMOKING,
                    RecipeType.CAMPFIRE_COOKING,
                    RecipeType.STONECUTTING,
                    RecipeType.SMITHING);

    /** Counts reloads of the game's data. */
    private final AtomicLong generation = new AtomicLong();

    /** The server whose recipes are read, while one runs. */
    private Optional<MinecraftServer> server = Optional.empty();

    /** The server whose recipes count from now on, or none. */
    public void serving(Optional<MinecraftServer> running) {
        server = running;
        reloaded();
    }

    /** Says that the game has loaded its tags or recipes again. */
    public void reloaded() {
        generation.incrementAndGet();
    }

    /** The items in a tag. */
    @Override
    public Set<String> tagged(String tagId) {
        ResourceLocation id = ResourceLocation.tryParse(tagId);
        Set<String> found = new LinkedHashSet<>();
        if (id == null) return found;
        BuiltInRegistries.ITEM
                .getTagOrEmpty(TagKey.create(Registries.ITEM, id))
                .forEach(item ->
                        item.unwrapKey().ifPresent(key -> found.add(key.location().toString())));
        return found;
    }

    /** The recipes values are worked out from. */
    @Override
    public List<RecipeEntity> recipes() {
        List<RecipeEntity> found = new ArrayList<>();
        server.ifPresent(running -> {
            for (RecipeHolder<?> holder : running.getRecipeManager().getRecipes()) {
                // a recipe is another mod's or a pack's code, and must not stop the server
                try {
                    read(running, holder).ifPresent(found::add);
                } catch (RuntimeException ex) {
                    Constants.Mod.LOG.warn("Could not price from the recipe {}", holder.id(), ex);
                }
            }
        });
        return found;
    }

    /** Empty for a recipe of another kind, or one that does not say what it makes. */
    private static Optional<RecipeEntity> read(MinecraftServer running, RecipeHolder<?> holder) {
        var recipe = holder.value();
        if (!READ.contains(recipe.getType()) || recipe.isSpecial()) return Optional.empty();
        ItemStack made = recipe.getResultItem(running.registryAccess());
        if (made.isEmpty()) return Optional.empty();
        List<Ingredient> used =
                recipe instanceof SmithingTransformRecipe smithing
                        ? List.of(smithing.template, smithing.base, smithing.addition)
                        : recipe.getIngredients();
        List<List<String>> ingredients = new ArrayList<>();
        for (Ingredient ingredient : used) {
            if (ingredient.isEmpty()) continue;
            List<String> choices = new ArrayList<>();
            for (ItemStack choice : ingredient.getItems()) choices.add(id(choice.getItem()));
            ingredients.add(choices);
        }
        if (ingredients.isEmpty()) return Optional.empty();
        return Optional.of(new RecipeEntity(id(made.getItem()), made.getCount(), ingredients));
    }

    /** The item an ingredient hands back. */
    @Override
    public Optional<String> leftBehind(String itemId) {
        return Optional.ofNullable(ResourceLocation.tryParse(itemId))
                .flatMap(BuiltInRegistries.ITEM::getOptional)
                .map(ItemStack::new)
                .filter(ItemStack::hasCraftingRemainingItem)
                .map(stack -> id(stack.getCraftingRemainingItem().getItem()));
    }

    /** The id of an item. */
    private static String id(Item item) {
        return BuiltInRegistries.ITEM.getKey(item).toString();
    }

    /** Grows when the game's data is reloaded. */
    @Override
    public long generation() {
        return generation.get();
    }
}
