package com.grapeai.game;

import java.util.Objects;

public record Square(int file, int rank) {
    public Square {
        if (file < 0 || file > 7 || rank < 0 || rank > 7) {
            throw new IllegalArgumentException(
                "Square must be inside the board"
            );
        }
    }

    public static Square of(String text) {
        Objects.requireNonNull(text, "text");

        if (text.length() != 2) {
            throw new IllegalArgumentException(
                "Use algebraic square notation, e.g. g1"
            );
        }

        return new Square(
            text.charAt(0) - 'a',
            text.charAt(1) - '1'
        );
    }

    @Override
    public String toString() {
        return "" + (char) ('a' + file) + (rank + 1);
    }
}
