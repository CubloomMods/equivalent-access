package com.equivalentaccess.shared.chat.client.states;

import com.equivalentaccess.shared.chat.data.models.ChatFilterModel;
import com.equivalentaccess.shared.chat.domain.services.ChatFilterService;
import java.util.List;

/** The filters the server's datapacks add to the player's own. */
public final class SentChatFiltersState {
    /** What the server last sent. */
    private ChatFilterService filter = new ChatFilterModel(List.of()).toEntity();

    /** Takes the patterns just sent in place of the last ones. */
    public void replace(List<String> patterns) {
        filter = new ChatFilterModel(patterns).toEntity();
    }

    /** The filter of what was sent. */
    public ChatFilterService filter() {
        return filter;
    }
}
