# NazChess – Simultaneous Dice Chess

A Java rules engine for a simultaneous-move dice chess variant.

## Concept

Both players secretly roll a pair of dice, then submit a **Bundle** of piece actions allowed by those dice. The two bundles are resolved together:

- Destination conflicts cancel both moves.
- Attempting to capture a piece that is also moving cancels both.
- Surviving moves are applied; captured kings end the game.

Dice faces map roughly as:

| Face | Selector          |
|------|-------------------|
| 1    | Any Pawn          |
| 2    | Either Knight     |
| 3    | Any Bishop        |
| 4    | Any Rook          |
| 5    | Queen             |
| 6    | King              |

Doubles permit up to two actions of the matching type (or a free choice).

## Structure

```
com.grapeai.game
├── Side, Kind, Role, Selector, Outcome
├── Square, Piece, DicePair, PieceAction, Bundle
├── State, Rules, RoundResult
├── BoardSupport, DiceRules, MovementRules
├── LegalActions, JointMoveResolver
└── NazChessRules   ← public facade
```

## Usage

```java
State state = NazChessRules.initialState();
Rules rules = Rules.classic();

DicePair whiteDice = new DicePair(2, 5);
List<Bundle> options = NazChessRules.legalBundles(state, Side.WHITE, whiteDice, rules, 50);

// … choose a Bundle …

RoundResult result = NazChessRules.resolve(
    state, whiteDice, blackDice, whiteBundle, blackBundle, rules
);
```

## Build & Run Demo

```bash
cd nazchess
javac -d target/classes src/main/java/com/grapeai/game/*.java
java -cp target/classes com.grapeai.game.Demo
```

The engine is intentionally pure and immutable, suitable for AI search or multiplayer servers.
