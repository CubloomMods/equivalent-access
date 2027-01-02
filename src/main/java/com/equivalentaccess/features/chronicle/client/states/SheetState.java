package com.equivalentaccess.features.chronicle.client.states;

import java.util.List;

/**
 * A picture's frames, stacked in one file.
 *
 * @param count how many frames the file holds
 * @param steps what shows in turn; empty for a still picture
 */
public record SheetState(int count, List<FrameState> steps) {}
