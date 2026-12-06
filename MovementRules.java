package com.grapeai.game;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static com.grapeai.game.BoardSupport.at;

final class MovementRules {
    private MovementRules() {}

    /**
     * True if the path between from (exclusive) and to (exclusive) is clear.
     */
    public static boolean clearLine(State state, Square from, Square to) {
        int df = Integer.compare(to.file() - from.file(), 0);
        int dr = Integer.compare(to.rank() - from.rank(), 0);
        if (df == 0 && dr == 0) return false;

        int f = from.file() + df;
        int r = from.rank() + dr;
        while (f != to.file() || r != to.rank()) {
            if (at(state, new Square(f, r)) != null) return false;
            f += df;
            r += dr;
        }
        return true;
    }

    /**
     * Returns true if the piece can legally move to the destination
     * under standard chess movement rules (ignoring check for now).
     */
    public static boolean legalMove(State state, Piece piece, Square dest, Rules rules) {
        if (dest.equals(piece.square())) return false;
        Piece occupant = at(state, dest);
        if (occupant != null && occupant.side() == piece.side()) return false;

        int df = dest.file() - piece.square().file();
        int dr = dest.rank() - piece.square().rank();
        int adf = Math.abs(df);
        int adr = Math.abs(dr);

        return switch (piece.kind()) {
            case PAWN -> legalPawn(state, piece, dest, rules);
            case KNIGHT -> (adf == 1 && adr == 2) || (adf == 2 && adr == 1);
            case BISHOP -> adf == adr && adf > 0 && clearLine(state, piece.square(), dest);
            case ROOK -> (adf == 0 || adr == 0) && (adf + adr > 0) && clearLine(state, piece.square(), dest);
            case QUEEN -> ((adf == adr || adf == 0 || adr == 0) && adf + adr > 0)
                    && clearLine(state, piece.square(), dest);
            case KING -> adf <= 1 && adr <= 1 && adf + adr > 0;
        };
    }

    private static boolean legalPawn(State state, Piece piece, Square dest, Rules rules) {
        int dir = piece.side().forward();
        int df = dest.file() - piece.square().file();
        int dr = dest.rank() - piece.square().rank();

        // Single step forward
        if (df == 0 && dr == dir && at(state, dest) == null) return true;

        // Double step from home
        if (df == 0 && dr == 2 * dir
                && piece.square().rank() == piece.side().homePawnRank()
                && at(state, dest) == null
                && at(state, new Square(dest.file(), piece.square().rank() + dir)) == null) {
            return true;
        }

        // Capture
        if (Math.abs(df) == 1 && dr == dir) {
            Piece occupant = at(state, dest);
            if (occupant != null && occupant.side() != piece.side()) return true;

            // En passant
            if (rules.allowEnPassant() && state.enPassantFile() != null
                    && dest.file() == state.enPassantFile()
                    && dest.rank() == piece.side().homePawnRank() + 3 * dir) {
                return true;
            }
        }
        return false;
    }

    /**
     * Generate all legal destination squares for a piece.
     */
    public static List<Square> destinations(State state, Piece piece, Rules rules) {
        List<Square> result = new ArrayList<>();
        for (int f = 0; f < 8; f++) {
            for (int r = 0; r < 8; r++) {
                Square sq = new Square(f, r);
                if (legalMove(state, piece, sq, rules)) {
                    result.add(sq);
                }
            }
        }
        return result;
    }
}
