package com.grapeai.game;

import java.util.ArrayList;
import java.util.List;

final class BoardSupport {
    private BoardSupport() {}

    public static State initialState() {
        List<Piece> pieces = new ArrayList<>();

        // White back rank
        addPiece(pieces, "WR1", Side.WHITE, Kind.ROOK, Role.LEFT_ROOK, new Square(0, 0));
        addPiece(pieces, "WN1", Side.WHITE, Kind.KNIGHT, Role.LEFT_KNIGHT, new Square(1, 0));
        addPiece(pieces, "WB1", Side.WHITE, Kind.BISHOP, Role.LEFT_BISHOP, new Square(2, 0));
        addPiece(pieces, "WQ", Side.WHITE, Kind.QUEEN, Role.QUEEN, new Square(3, 0));
        addPiece(pieces, "WK", Side.WHITE, Kind.KING, Role.KING, new Square(4, 0));
        addPiece(pieces, "WB2", Side.WHITE, Kind.BISHOP, Role.RIGHT_BISHOP, new Square(5, 0));
        addPiece(pieces, "WN2", Side.WHITE, Kind.KNIGHT, Role.RIGHT_KNIGHT, new Square(6, 0));
        addPiece(pieces, "WR2", Side.WHITE, Kind.ROOK, Role.RIGHT_ROOK, new Square(7, 0));

        // White pawns
        for (int f = 0; f < 8; f++) {
            Role role = Role.valueOf((char) ('A' + f) + "_PAWN");
            addPiece(pieces, "WP" + (char) ('a' + f), Side.WHITE, Kind.PAWN, role, new Square(f, 1));
        }

        // Black back rank
        addPiece(pieces, "BR1", Side.BLACK, Kind.ROOK, Role.LEFT_ROOK, new Square(0, 7));
        addPiece(pieces, "BN1", Side.BLACK, Kind.KNIGHT, Role.LEFT_KNIGHT, new Square(1, 7));
        addPiece(pieces, "BB1", Side.BLACK, Kind.BISHOP, Role.LEFT_BISHOP, new Square(2, 7));
        addPiece(pieces, "BQ", Side.BLACK, Kind.QUEEN, Role.QUEEN, new Square(3, 7));
        addPiece(pieces, "BK", Side.BLACK, Kind.KING, Role.KING, new Square(4, 7));
        addPiece(pieces, "BB2", Side.BLACK, Kind.BISHOP, Role.RIGHT_BISHOP, new Square(5, 7));
        addPiece(pieces, "BN2", Side.BLACK, Kind.KNIGHT, Role.RIGHT_KNIGHT, new Square(6, 7));
        addPiece(pieces, "BR2", Side.BLACK, Kind.ROOK, Role.RIGHT_ROOK, new Square(7, 7));

        // Black pawns
        for (int f = 0; f < 8; f++) {
            Role role = Role.valueOf((char) ('A' + f) + "_PAWN");
            addPiece(pieces, "BP" + (char) ('a' + f), Side.BLACK, Kind.PAWN, role, new Square(f, 6));
        }

        return new State(pieces, Outcome.ONGOING, 0, null);
    }

    private static void addPiece(List<Piece> pieces, String id, Side side, Kind kind, Role role, Square square) {
        pieces.add(new Piece(id, side, kind, role, square, false));
    }

    public static Piece at(State state, Square square) {
        return state.pieceAt(square);
    }

    public static Outcome outcome(State state) {
        boolean whiteKing = state.pieces().stream().anyMatch(p -> p.side() == Side.WHITE && p.kind() == Kind.KING);
        boolean blackKing = state.pieces().stream().anyMatch(p -> p.side() == Side.BLACK && p.kind() == Kind.KING);

        if (!whiteKing && !blackKing) return Outcome.DRAW;
        if (!whiteKing) return Outcome.BLACK_WIN;
        if (!blackKing) return Outcome.WHITE_WIN;
        return Outcome.ONGOING;
    }
}
