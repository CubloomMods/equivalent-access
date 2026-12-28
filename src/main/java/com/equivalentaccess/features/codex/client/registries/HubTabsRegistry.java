package com.equivalentaccess.features.codex.client.registries;

import com.equivalentaccess.features.codex.client.entities.HubTabEntity;
import com.equivalentaccess.features.codex.client.gateways.CreatureFacesGateway;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.BooleanSupplier;

/** The tabs of the Codex. Slices register theirs on the client. */
public final class HubTabsRegistry {
    /** Every tab offered, in order. */
    private final List<HubTabEntity> tabs = new ArrayList<>();

    /** Who draws creatures' faces, when a feature does. */
    private Optional<CreatureFacesGateway> faces = Optional.empty();

    /** Whether the faces may be asked for right now. */
    private BooleanSupplier facesOffered = () -> true;

    /** Offers creatures' faces to every tab, while {@code offered} holds. */
    public void offerFaces(CreatureFacesGateway gateway, BooleanSupplier offered) {
        faces = Optional.of(gateway);
        facesOffered = offered;
    }

    /** Who draws faces, empty when no feature does. */
    public Optional<CreatureFacesGateway> faces() {
        return faces.filter(f -> facesOffered.getAsBoolean());
    }

    /** Adds a tab, replacing one with the same id. */
    public void register(HubTabEntity tab) {
        tabs.removeIf(t -> t.id().equals(tab.id()));
        tabs.add(tab);
        tabs.sort(Comparator.comparingInt(HubTabEntity::order));
    }

    /** The tabs in the order they are shown. */
    public List<HubTabEntity> all() {
        return List.copyOf(tabs);
    }

    /** The tabs that have something to show right now, in order. */
    public List<HubTabEntity> shown() {
        return tabs.stream().filter(t -> t.shown().getAsBoolean()).toList();
    }

    /** The tab with this id. */
    public Optional<HubTabEntity> find(String id) {
        return tabs.stream().filter(t -> t.id().equals(id)).findFirst();
    }
}
