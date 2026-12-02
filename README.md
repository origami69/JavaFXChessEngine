# JavaFXChessEngine

A local two-player chess engine with a JavaFX GUI.

## Build and run

Requires the project's existing JDK 25 and JavaFX 25.0.2 configuration.

```sh
./gradlew javaToolchains
./gradlew run
```

On Windows, use `gradlew.bat run`. Use `./gradlew clean run` for a clean rebuild.

## Live tactical visualization

The tactical panel below the board has four independently configurable options, enabled by default:

- **Attack heatmap:** blue shows White's control; red shows Black's control. Color intensity increases with the number of attacking pieces, and split squares are controlled by both sides. Friendly occupied squares are included as defended squares. Pawn pushes are not attacks.
- **Legal moves:** press and drag a piece belonging to the side to move to see green destination markers. The same rules evaluator is used for both these markers and accepted moves.
- **Threat arrows:** show geometric attacks on enemy-occupied squares. Blue arrows are White's attacks and red arrows are Black's attacks. Pinned pieces can still control squares, so arrows do not necessarily represent legal captures.
- **Live preview:** drag a selected piece over a legal destination without releasing it. The gold outline marks the hypothetical destination; control and threat overlays update to show the resulting position, including discovered attacks and checks. A prospective captured piece is dimmed. Drag away or release on an illegal square to restore the actual position. Only a legal drop commits a move.

The status line shows whose turn it is, selected square, legal move count, hovered destination, control counts for that destination, and check status. Overlays rotate together with the board; the panel remains upright. No continuous game loop is required: analysis updates on selection, destination changes, move completion, or toggle changes.

## Tests

The dependency-free tests use the same `TacticalPosition` class as the GUI. Run with a JDK (21 or newer):

```sh
./tests/run-tactical-tests.sh
```

They cover starting position perft depths 1-3 (20, 400, 8902), attack maps, pawn direction, blocked double moves, pins, friendly defense, check detection, captures, and non-mutating previews.

## Remaining chess rules

- Checkmate and stalemate / game-over handling
- Pawn promotion
- En passant
- Castling
- Draw rules

The tactical view and legal-move markers cover the movement rules currently supported by the engine. Special moves listed above are not yet implemented.
