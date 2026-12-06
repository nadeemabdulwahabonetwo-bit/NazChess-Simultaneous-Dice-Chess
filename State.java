package com.grapeai.game;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Immutable game state for NazChess.
 * Pieces are identified by unique ids; board occupancy derived from them.
 */
public record State(
    List<Piece> pieces,
    Outcome outcome,
    int halfMoveClock,
    Integer enPassantFile // nullable, file of pawn that just double-moved
) {
    public State {
        pieces = List.copyOf(pieces);
        Objects.requireNonNull(outcome);
    }

    public Map<String, Piece> byId() {
        return pieces.stream().collect(Collectors.toMap(Piece::id, Function.identity()));
    }

    public Piece pieceAt(Square square) {
        return pieces.stream()
            .filter(p -> p.square().equals(square))
            .findFirst()
            .orElse(null);
    }

    public List<Piece> piecesOf(Side side) {
        return pieces.stream().filter(p -> p.side() == side).toList();
    }
}
