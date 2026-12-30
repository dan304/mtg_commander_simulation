package com.mtg.commander.model;

/** Closed set of operations an AI seat may ask the human to authorize. */
public enum AccessScope {
    HAND_VIEW(false),
    LIBRARY_TOP_N(false),
    LIBRARY_SEARCH(false),
    DRAW(true),
    DISCARD(true),
    SCRY(true),
    SURVEIL(true),
    SEARCH_AND_MOVE(true),
    GAIN_LIFE(true),
    LOSE_LIFE(true),
    ADD_COUNTERS(true),
    REMOVE_COUNTERS(true);

    private final boolean action;

    AccessScope(boolean action) {
        this.action = action;
    }

    public boolean isAction() {
        return action;
    }
}
