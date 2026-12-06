package com.grapeai.game;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Predicate;

import com.grapeai.game.DiceRules.Requirement;

import static com.grapeai.game.BoardSupport.at;
import static com.grapeai.game.DiceRules.requirements;
import static com.grapeai.game.MovementRules.destinations;
import static com.grapeai.game.MovementRules.legalMove;

final class LegalActions {
    private LegalActions() {}

    /**
     * Enumerate all legal Bundles for the side given the dice, up to limit.
     */
    public static List<Bundle> legalBundles(
        State state,
        Side side,
        DicePair dice,
        Rules rules,
        int limit
    ) {
        List<Bundle> result = new ArrayList<>();
        visitLegalBundles(state, side, dice, rules, bundle -> {
            if (result.size() < limit) result.add(bundle);
        });
        if (result.isEmpty()) {
            result.add(Bundle.pass());
        }
        return result;
    }

    public static void visitLegalBundles(
        State state,
        Side side,
        DicePair dice,
        Rules rules,
        Consumer<Bundle> visitor
    ) {
        List<Requirement> reqs = requirements(dice);
        List<Piece> candidates = state.piecesOf(side).stream()
            .filter(p -> reqs.stream().anyMatch(r -> r.matches(p)))
            .toList();

        // Always allow pass
        visitor.accept(Bundle.pass());

        // Single actions
        for (Piece piece : candidates) {
            for (Square dest : destinations(state, piece, rules)) {
                visitor.accept(new Bundle(List.of(new PieceAction(piece.id(), List.of(dest)))));
            }
        }

        // Two-action sequences when requirements allow (doubles or two different)
        if (reqs.size() >= 2) {
            visitPaths(state, side, candidates, rules, 2, List.of(), visitor);
        }
    }

    private static void visitPaths(
        State state,
        Side side,
        List<Piece> candidates,
        Rules rules,
        int remaining,
        List<PieceAction> soFar,
        Consumer<Bundle> visitor
    ) {
        if (remaining == 0) {
            if (!soFar.isEmpty()) visitor.accept(new Bundle(soFar));
            return;
        }
        for (Piece piece : candidates) {
            // Skip if this piece already used in soFar
            if (soFar.stream().anyMatch(a -> a.pieceId().equals(piece.id()))) continue;

            for (Square dest : destinations(state, piece, rules)) {
                List<PieceAction> next = new ArrayList<>(soFar);
                next.add(new PieceAction(piece.id(), List.of(dest)));

                // Apply the move temporarily for subsequent legality (simple version)
                State after = applySingle(state, piece, dest);
                List<Piece> nextCandidates = after.piecesOf(side).stream()
                    .filter(p -> candidates.stream().anyMatch(c -> c.id().equals(p.id())))
                    .toList();

                visitPaths(after, side, nextCandidates, rules, remaining - 1, next, visitor);
            }
        }
    }

    private static State applySingle(State state, Piece piece, Square dest) {
        List<Piece> nextPieces = new ArrayList<>();
        for (Piece p : state.pieces()) {
            if (p.id().equals(piece.id())) {
                nextPieces.add(p.relocate(dest));
            } else if (!p.square().equals(dest)) {
                nextPieces.add(p);
            }
            // captured piece omitted
        }
        return new State(nextPieces, state.outcome(), state.halfMoveClock() + 1, null);
    }

    /**
     * Validate that a Bundle is legal for the given state, side and dice.
     * Throws IllegalArgumentException on failure.
     */
    public static void validateBundle(
        State state,
        Side side,
        DicePair dice,
        Bundle bundle,
        Rules rules
    ) {
        if (bundle.actions().isEmpty()) return; // pass always legal

        List<Requirement> reqs = requirements(dice);
        Set<String> used = new HashSet<>();
        State current = state;

        for (PieceAction action : bundle.actions()) {
            Piece piece = current.byId().get(action.pieceId());
            if (piece == null || piece.side() != side) {
                throw new IllegalArgumentException("Piece not found or wrong side: " + action.pieceId());
            }
            if (used.contains(piece.id())) {
                throw new IllegalArgumentException("Piece used more than once: " + piece.id());
            }
            if (reqs.stream().noneMatch(r -> r.matches(piece))) {
                throw new IllegalArgumentException("Piece not allowed by dice: " + piece.id());
            }

            Square dest = action.destinations().get(0); // single dest per action
            if (!legalMove(current, piece, dest, rules)) {
                throw new IllegalArgumentException("Illegal move for " + piece.id() + " to " + dest);
            }

            used.add(piece.id());
            current = applySingle(current, piece, dest);
        }

        if (bundle.actions().size() > reqs.size()) {
            throw new IllegalArgumentException("Too many actions for dice requirements");
        }
    }
}
