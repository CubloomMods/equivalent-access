package com.equivalentaccess.features.economy.value.domain.usecases;

import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.economy.value.domain.repositories.OverrideEditorRepository;
import java.util.Optional;

/** Sets, resets or removes the value of an item. */
public final class ChangeValueUseCase {
    /** Writes the pack's changes. */
    private final OverrideEditorRepository editor;

    /** Changes what {@code editor} keeps. */
    public ChangeValueUseCase(OverrideEditorRepository editor) {
        this.editor = editor;
    }

    /** Makes the change, or says why it could not be made. */
    public Optional<Failure> execute(ChangeValueParams params) {
        return editor.change(params.itemId(), params.value());
    }
}
