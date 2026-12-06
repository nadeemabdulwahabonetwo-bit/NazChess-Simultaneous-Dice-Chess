package com.grapeai.game;

import java.util.List;
import java.util.Random;

/**
 * Simple demonstration of NazChess simultaneous dice resolution.
 */
public class Demo {
    public static void main(String[] args) {
        State state = NazChessRules.initialState();
        Rules rules = Rules.classic();
        Random rnd = new Random(42);

        System.out.println("NazChess demo – simultaneous dice chess");
        System.out.println("Initial pieces: " + state.pieces().size());

        for (int round = 1; round <= 5 && state.outcome() == Outcome.ONGOING; round++) {
            DicePair whiteDice = new DicePair(rnd.nextInt(6) + 1, rnd.nextInt(6) + 1);
            DicePair blackDice = new DicePair(rnd.nextInt(6) + 1, rnd.nextInt(6) + 1);

            List<Bundle> whiteOptions = NazChessRules.legalBundles(state, Side.WHITE, whiteDice, rules, 20);
            List<Bundle> blackOptions = NazChessRules.legalBundles(state, Side.BLACK, blackDice, rules, 20);

            Bundle white = whiteOptions.get(rnd.nextInt(whiteOptions.size()));
            Bundle black = blackOptions.get(rnd.nextInt(blackOptions.size()));

            RoundResult result = NazChessRules.resolve(state, whiteDice, blackDice, white, black, rules);

            System.out.printf("%nRound %d%n  White dice %s → %d actions%n  Black dice %s → %d actions%n",
                round, whiteDice, white.actions().size(), blackDice, black.actions().size());
            result.events().forEach(e -> System.out.println("  • " + e));

            state = result.nextState();
        }

        System.out.println("\nFinal outcome: " + state.outcome());
        System.out.println("Remaining pieces: " + state.pieces().size());
    }
}
