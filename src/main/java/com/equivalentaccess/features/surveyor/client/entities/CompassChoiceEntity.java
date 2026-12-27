package com.equivalentaccess.features.surveyor.client.entities;

import com.equivalentaccess.core.constants.Enums;
import java.util.Optional;
import net.minecraft.network.chat.Component;

/** A choice of a picker: its name, its icon (else its first letter) and a source's coin. */
public record CompassChoiceEntity(
        Component name, Optional<String> item, Optional<Enums.Metal> metal) {}
