package com.grapeai.game;

import java.util.List;

public record RoundResult(
    int roundNumber,
    DicePair whiteDice,
    DicePair blackDice,
    Bundle whiteAction,
    Bundle blackAction,
    State nextState,
    List<String> events
) {
    public RoundResult {
        events = List.copyOf(events);
    }
}
