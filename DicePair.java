package com.grapeai.game;

public record DicePair(int first, int second) {
    public DicePair {
        if (first < 1 || first > 6
                || second < 1 || second > 6) {
            throw new IllegalArgumentException(
                "Dice values must be 1 through 6"
            );
        }
    }

    public boolean matches(int a, int b) {
        return (first == a && second == b)
            || (first == b && second == a);
    }
}
