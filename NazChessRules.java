package com.grapeai.game;

import java.util.List;

public final class NazChessRules {

    private NazChessRules() {}

    public static State initialState() {
        return BoardSupport.initialState();
    }

    public static List<Bundle> legalBundles(
        State state,
        Side side,
        DicePair dice,
        Rules rules,
        int limit
    ) {
        return LegalActions.legalBundles(
            state, side, dice, rules, limit
        );
    }

    public static void validateBundle(
        State state,
        Side side,
        DicePair dice,
        Bundle bundle,
        Rules rules
    ) {
        LegalActions.validateBundle(
            state, side, dice, bundle, rules
        );
    }

    public static RoundResult resolve(
        State state,
        DicePair whiteDice,
        DicePair blackDice,
        Bundle white,
        Bundle black,
        Rules rules
    ) {
        return JointMoveResolver.resolve(
            state,
            whiteDice,
            blackDice,
            white,
            black,
            rules
        );
    }
}
