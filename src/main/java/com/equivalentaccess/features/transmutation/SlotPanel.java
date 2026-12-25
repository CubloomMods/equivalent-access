package com.equivalentaccess.features.transmutation;

import java.util.Optional;
import net.minecraft.world.inventory.Slot;

/** A panel that draws menu slots itself and can tell which one is under the mouse. */
interface SlotPanel {
    Optional<Slot> slotAt(double mouseX, double mouseY);
}
