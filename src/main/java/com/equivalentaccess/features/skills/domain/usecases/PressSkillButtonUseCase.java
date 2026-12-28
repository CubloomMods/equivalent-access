package com.equivalentaccess.features.skills.domain.usecases;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.CommandFailedException;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.skills.domain.entities.SkillButtonEntity;
import com.equivalentaccess.features.skills.domain.repositories.SchoolRepository;
import java.util.Optional;

/** Runs the commands of a button the pack put on a skill; nothing is charged. */
public final class PressSkillButtonUseCase {
    /** The pack's schools. */
    private final SchoolRepository schools;

    /** Presses the buttons of {@code schools}. */
    public PressSkillButtonUseCase(SchoolRepository schools) {
        this.schools = schools;
    }

    /** Runs the button's commands in order, stopping at the first that fails. */
    public Optional<Failure> execute(PressSkillButtonParams params) {
        Optional<SkillButtonEntity> button =
                schools.find(params.schoolId())
                        .flatMap(school -> school.skill(params.skillId()))
                        .flatMap(skill -> skill.button())
                        .filter(b -> !b.commands().isEmpty());
        if (button.isEmpty()) return Failure.of(Enums.FailureReason.NOT_FOUND);
        try {
            for (String command : button.get().commands()) params.commands().run(command);
        } catch (CommandFailedException ex) {
            Constants.Mod.LOG.warn(
                    "School '{}' skill '{}' button: {}",
                    params.schoolId(),
                    params.skillId(),
                    ex.getMessage());
            return Failure.of(Enums.FailureReason.COMMAND_FAILED);
        }
        return Optional.empty();
    }
}
