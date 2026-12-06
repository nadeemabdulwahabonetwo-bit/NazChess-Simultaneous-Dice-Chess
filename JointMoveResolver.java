package com.grapeai.game;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static com.grapeai.game.BoardSupport.at;
import static com.grapeai.game.BoardSupport.outcome;
import static com.grapeai.game.LegalActions.validateBundle;
import static com.grapeai.game.MovementRules.legalMove;

final class JointMoveResolver {
    private JointMoveResolver() {}

    /**
     * An intended move from a piece to a destination.
     */
    record Intent(String pieceId, Side side, Square from, Square to, Kind kind) {}

    /**
     * Resolve simultaneous bundles into a new State.
     * Conflict rules (simple but deterministic):
     * - If two pieces try to occupy the same square, both moves fail (pieces stay).
     * - If a piece is captured by the opponent, its own move is cancelled.
     * - Captures of the same piece by both sides: both fail, piece stays.
     * - Kings captured: game ends according to Rules.
     */
    public static RoundResult resolve(
        State state,
        DicePair whiteDice,
        DicePair blackDice,
        Bundle white,
        Bundle black,
        Rules rules
    ) {
        // Validate both bundles against the starting state
        validateBundle(state, Side.WHITE, whiteDice, white, rules);
        validateBundle(state, Side.BLACK, blackDice, black, rules);

        List<String> events = new ArrayList<>();
        List<Intent> intents = new ArrayList<>();

        collectIntents(state, Side.WHITE, white, intents);
        collectIntents(state, Side.BLACK, black, intents);

        // Detect conflicts
        Map<Square, List<Intent>> byDestination = new HashMap<>();
        for (Intent intent : intents) {
            byDestination.computeIfAbsent(intent.to(), k -> new ArrayList<>()).add(intent);
        }

        Set<String> cancelled = new HashSet<>();

        // Destination conflicts
        for (var entry : byDestination.entrySet()) {
            if (entry.getValue().size() > 1) {
                for (Intent i : entry.getValue()) {
                    cancelled.add(i.pieceId());
                    events.add(i.side() + " " + i.pieceId() + " cancelled (destination conflict on " + entry.getKey() + ")");
                }
            }
        }

        // Capture of a moving piece
        Map<String, Intent> byPiece = new HashMap<>();
        for (Intent i : intents) byPiece.put(i.pieceId(), i);

        for (Intent intent : intents) {
            Piece target = at(state, intent.to());
            if (target != null && target.side() != intent.side()) {
                // Capturing a piece that is also trying to move
                if (byPiece.containsKey(target.id())) {
                    cancelled.add(intent.pieceId());
                    cancelled.add(target.id());
                    events.add(intent.pieceId() + " and " + target.id() + " cancelled (mutual capture attempt)");
                }
            }
        }

        // Apply surviving intents
        Map<String, Piece> nextPieces = new HashMap<>();
        for (Piece p : state.pieces()) {
            nextPieces.put(p.id(), p);
        }

        Integer newEnPassant = null;
        int clock = state.halfMoveClock();

        for (Intent intent : intents) {
            if (cancelled.contains(intent.pieceId())) continue;

            Piece moving = nextPieces.get(intent.pieceId());
            if (moving == null) continue;

            // Capture
            Piece victim = null;
            for (Piece p : nextPieces.values()) {
                if (p.square().equals(intent.to()) && !p.id().equals(moving.id())) {
                    victim = p;
                    break;
                }
            }
            if (victim != null) {
                nextPieces.remove(victim.id());
                events.add(intent.side() + " " + intent.pieceId() + " captures " + victim.id() + " on " + intent.to());
                clock = 0;
            }

            Piece relocated = moving.relocate(intent.to());
            nextPieces.put(moving.id(), relocated);
            events.add(intent.side() + " " + intent.pieceId() + " moves to " + intent.to());

            // En passant detection for future
            if (moving.kind() == Kind.PAWN && Math.abs(intent.to().rank() - intent.from().rank()) == 2) {
                newEnPassant = intent.to().file();
            }
            if (moving.kind() == Kind.PAWN || victim != null) {
                clock = 0;
            } else {
                clock++;
            }
        }

        List<Piece> finalPieces = new ArrayList<>(nextPieces.values());
        Outcome nextOutcome = outcome(new State(finalPieces, Outcome.ONGOING, clock, newEnPassant));

        if (nextOutcome != Outcome.ONGOING) {
            events.add("Game over: " + nextOutcome);
        }

        State next = new State(finalPieces, nextOutcome, clock, newEnPassant);

        return new RoundResult(
            state.halfMoveClock() / 2 + 1, // rough round number
            whiteDice,
            blackDice,
            white,
            black,
            next,
            events
        );
    }

    private static void collectIntents(State state, Side side, Bundle bundle, List<Intent> intents) {
        for (PieceAction action : bundle.actions()) {
            Piece piece = state.byId().get(action.pieceId());
            if (piece == null) continue;
            Square dest = action.destinations().get(0);
            intents.add(new Intent(piece.id(), side, piece.square(), dest, piece.kind()));
        }
    }
}
