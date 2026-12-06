package com.grapeai.game;

import java.util.List;
import java.util.Objects;

public record PieceAction(
    String pieceId,
    List<Square> destinations
) {
    public PieceAction {
        Objects.requireNonNull(pieceId);
        destinations = List.copyOf(destinations);

        if (destinations.isEmpty()) {
            throw new IllegalArgumentException(
                "An action needs a destination"
            );
        }
    }
}
