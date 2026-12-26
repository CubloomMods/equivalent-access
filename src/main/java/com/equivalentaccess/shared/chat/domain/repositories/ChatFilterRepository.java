package com.equivalentaccess.shared.chat.domain.repositories;

import com.equivalentaccess.shared.chat.domain.services.ChatFilterService;

/** The pack's chat filter. */
public interface ChatFilterRepository {
    /** The filter as it is now. */
    public ChatFilterService get();
}
