package com.grapeai.game;

/**
 * Configurable rules for NazChess variants.
 * Defaults favor classic dice-chess style with simultaneous resolution.
 */
public record Rules(
    boolean allowCastling,
    boolean allowEnPassant,
    boolean captureKingWins,
    boolean checkRequiredForWin
) {
    public static Rules classic() {
        return new Rules(true, true, true, false);
    }

    public static Rules strict() {
        return new Rules(true, true, false, true);
    }
}
