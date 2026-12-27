package com.equivalentaccess.features.skills.domain.usecases;

import com.equivalentaccess.features.codex.domain.repositories.PurchaseRecordsRepository;
import com.equivalentaccess.features.economy.domain.gateways.CommandGateway;
import com.equivalentaccess.features.economy.domain.gateways.FactGateway;
import com.equivalentaccess.features.economy.domain.gateways.WalletGateway;
import com.equivalentaccess.features.skills.domain.entities.SchoolEntity;
import java.util.function.Function;

/**
 * One purchase of a skill, or of a seal when {@code target} starts with '#'. {@code facts} reads
 * the player's data each time it is asked, so that what commands changed is seen.
 */
public record BuySkillParams(
        String schoolId,
        String target,
        Function<SchoolEntity, FactGateway> facts,
        WalletGateway wallet,
        PurchaseRecordsRepository records,
        CommandGateway commands) {}
