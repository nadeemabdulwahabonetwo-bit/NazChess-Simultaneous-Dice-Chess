package com.grapeai.game;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

final class DiceRules {
    private DiceRules() {}

    /**
     * A requirement that a piece must satisfy to be eligible for an action slot.
     */
    public record Requirement(Selector selector, boolean mandatory) {
        public boolean matches(Piece piece) {
            return switch (selector) {
                case ANY_PAWN -> piece.kind() == Kind.PAWN;
                case LEFT_KNIGHT -> piece.role() == Role.LEFT_KNIGHT;
                case RIGHT_KNIGHT -> piece.role() == Role.RIGHT_KNIGHT;
                case ANY_ROOK -> piece.kind() == Kind.ROOK;
                case ANY_BISHOP -> piece.kind() == Kind.BISHOP;
                case QUEEN -> piece.kind() == Kind.QUEEN;
                case KING -> piece.kind() == Kind.KING;
            };
        }
    }

    /**
     * Map a die face to a Selector.
     * 1 = ANY_PAWN, 2 = LEFT_KNIGHT / RIGHT_KNIGHT (caller chooses), 
     * but simplified: we return primary selectors.
     */
    public static Selector selectorFor(int face) {
        return switch (face) {
            case 1 -> Selector.ANY_PAWN;
            case 2 -> Selector.LEFT_KNIGHT; // or RIGHT, handled specially
            case 3 -> Selector.ANY_BISHOP;
            case 4 -> Selector.ANY_ROOK;
            case 5 -> Selector.QUEEN;
            case 6 -> Selector.KING;
            default -> throw new IllegalArgumentException("bad face");
        };
    }

    /**
     * Whether the dice allow a double pawn push (doubles on 1).
     */
    public static boolean doublePawn(DicePair dice) {
        return dice.first() == 1 && dice.second() == 1;
    }

    /**
     * Produce the list of requirements the player must satisfy with their Bundle.
     * Non-doubles: one action for either selector.
     * Doubles: either any piece, or two of the matching type if possible.
     */
    public static List<Requirement> requirements(DicePair dice) {
        if (dice.first() == dice.second()) {
            // Doubles: free choice of any one piece, or two of the type
            Selector sel = selectorFor(dice.first());
            return List.of(
                new Requirement(sel, false),
                new Requirement(sel, false)
            );
        }
        Selector a = selectorFor(dice.first());
        Selector b = selectorFor(dice.second());
        // Special case for knights: both left and right available when 2 rolled
        if (dice.first() == 2 || dice.second() == 2) {
            return List.of(
                new Requirement(Selector.LEFT_KNIGHT, false),
                new Requirement(Selector.RIGHT_KNIGHT, false)
            );
        }
        return List.of(new Requirement(a, false), new Requirement(b, false));
    }

    public static boolean selected(Piece piece, DicePair dice) {
        return requirements(dice).stream().anyMatch(r -> r.matches(piece));
    }
}
