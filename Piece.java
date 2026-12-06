package com.grapeai.game;

import java.util.Objects;

public record Piece(
    String id,
    Side side,
    Kind kind,
    Role role,
    Square square,
    boolean moved
) {
    public Piece {
        Objects.requireNonNull(id);
        Objects.requireNonNull(side);
        Objects.requireNonNull(kind);
        Objects.requireNonNull(role);
        Objects.requireNonNull(square);
    }

    public Piece relocate(Square destination) {
        Kind nextKind = kind;

        if (kind == Kind.PAWN
                && (destination.rank() == 0
                || destination.rank() == 7)) {
            nextKind = Kind.QUEEN;
        }

        return new Piece(
            id, side, nextKind, role, destination, true
        );
    }
}
