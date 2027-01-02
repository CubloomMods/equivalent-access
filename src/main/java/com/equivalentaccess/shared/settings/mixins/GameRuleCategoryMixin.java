package com.equivalentaccess.shared.settings.mixins;

import com.equivalentaccess.core.constants.Constants;
import java.util.Arrays;
import net.minecraft.world.level.GameRules;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Adds the mod's own section to the Game Rules screen. The game lists the sections in an enum that
 * NeoForge does not let a mod extend, so the constant is added as the enum loads.
 */
// the game calls both methods once the mixin is applied, which the analysis cannot see
@SuppressWarnings({"UnusedMethod", "UnusedVariable"})
@Mixin(GameRules.Category.class)
public abstract class GameRuleCategoryMixin {
    /** The sections of the game, in the order the screen shows them. */
    @Shadow @Final @Mutable private static GameRules.Category[] $VALUES;

    /** Makes one more section. */
    @Invoker("<init>")
    private static GameRules.Category equivalentAccess$create(
            String name, int ordinal, String descriptionId) {
        throw new AssertionError();
    }

    /** Puts the mod's section after the game's own. */
    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void equivalentAccess$addSection(CallbackInfo ci) {
        int ordinal = $VALUES.length;
        GameRules.Category[] values = Arrays.copyOf($VALUES, ordinal + 1);
        values[ordinal] =
                equivalentAccess$create(
                        Constants.Rules.CATEGORY, ordinal, Constants.Rules.CATEGORY_KEY);
        $VALUES = values;
    }
}
