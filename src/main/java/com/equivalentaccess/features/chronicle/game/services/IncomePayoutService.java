package com.equivalentaccess.features.chronicle.game.services;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.chronicle.IncomeSlice;
import com.equivalentaccess.features.chronicle.domain.usecases.PayIncomeParams;
import com.equivalentaccess.features.chronicle.domain.usecases.PayIncomeUseCase;
import com.equivalentaccess.features.chronicle.game.handlers.FullNoticesHandler;
import com.equivalentaccess.features.chronicle.game.repositories.PlayerChronicleRepository;
import com.equivalentaccess.features.codex.game.states.CodexSessionState;
import com.equivalentaccess.features.economy.game.services.AccountsService;
import java.util.function.BooleanSupplier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/** Pays every player's chronicle when a payment is due. */
public final class IncomePayoutService {
    /** Pays what is due. */
    private final PayIncomeUseCase pay;

    /** The players' money. */
    private final AccountsService accounts;

    /** Says when a story fills. */
    private final FullNoticesHandler notices;

    /** Sends the chronicle. */
    private final ChronicleService chronicle;

    /** Whether the world has the feature on. */
    private final BooleanSupplier on;

    /** Pays through {@code pay} into {@code accounts}, and tells the players. */
    public IncomePayoutService(
            PayIncomeUseCase pay,
            AccountsService accounts,
            FullNoticesHandler notices,
            ChronicleService chronicle,
            BooleanSupplier on) {
        this.on = on;
        this.pay = pay;
        this.accounts = accounts;
        this.notices = notices;
        this.chronicle = chronicle;
    }

    /** Pays everyone if this tick is a payment's. */
    public void payDue(MinecraftServer server) {
        int tick = server.getTickCount();
        if (tick % Constants.Income.TICKS_PER_PAYOUT != 0) return;
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (on.getAsBoolean()) {
                pay.execute(
                        new PayIncomeParams(
                                tick,
                                new PlayerChronicleRepository(player),
                                accounts.of(player),
                                IncomeSlice.gameTime(player)));
                notices.check(player);
            }
            // keeps the tab's count of full stories right on every tab
            if (CodexSessionState.isOpenFor(player)) chronicle.sendState(player);
        }
    }
}
