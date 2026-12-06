package com.grapeai.game;

public enum Side {
    WHITE, BLACK;

    public Side opposite() {
        return this == WHITE ? BLACK : WHITE;
    }

    public int forward() {
        return this == WHITE ? 1 : -1;
    }

    public int homePawnRank() {
        return this == WHITE ? 1 : 6;
    }
}
