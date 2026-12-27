package com.equivalentaccess.features.surveyor.client.entities;

import java.util.Optional;
import net.minecraft.network.chat.Component;

/** A choice of a picker: its name and its icon; without an item its first letter is drawn. */
public record CompassChoiceEntity(Component name, Optional<String> item) {}
