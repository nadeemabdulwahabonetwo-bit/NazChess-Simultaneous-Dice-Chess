package com.grapeai.game;

import java.util.List;

public record Bundle(List<PieceAction> actions) {
    public Bundle {
        actions = List.copyOf(actions);
    }

    public static Bundle pass() {
        return new Bundle(List.of());
    }
}
