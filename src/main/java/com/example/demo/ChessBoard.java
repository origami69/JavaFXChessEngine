package com.example.demo;

import javafx.animation.Interpolator;
import javafx.animation.RotateTransition;
import javafx.geometry.Pos;
import javafx.geometry.Insets;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import java.util.List;
import com.example.demo.TacticalPosition.Analysis;
import com.example.demo.TacticalPosition.Square;
import javafx.scene.layout.*;
import javafx.util.Duration;

public class ChessBoard extends GridPane {

    public final int SIZE;
    private final int TILE_SIZE;

    private final Tile[][] tiles;
    private final PieceView[][] pieces;

    private final GridPane squareGrid = new GridPane();
    private final Pane pieceLayer = new Pane();
    private final StackPane boardArea = new StackPane();

    private PieceListener listener;
    private GameEngine engine;
    private final TacticalOverlay overlay;
    private final CheckBox heatmap = new CheckBox("Attack heatmap");
    private final CheckBox legalMoves = new CheckBox("Legal moves");
    private final CheckBox threats = new CheckBox("Threat arrows");
    private final CheckBox livePreview = new CheckBox("Live preview");
    private final Label tacticalStatus = new Label();

    public ChessBoard(String tile1, String tile2, int tileCount, int tileSize) {
        TILE_SIZE = tileSize;
        SIZE = tileCount;
        tiles = new Tile[SIZE][SIZE];
        pieces = new PieceView[SIZE][SIZE];
        double boardSize = SIZE * TILE_SIZE;
        setAlignment(Pos.CENTER);
        getStyleClass().add("chess-board");
        setHgap(0);
        setVgap(0);
        setPadding(javafx.geometry.Insets.EMPTY);
        boardArea.setMinSize(boardSize, boardSize);
        boardArea.setPrefSize(boardSize, boardSize);
        boardArea.setMaxSize(boardSize, boardSize);
        boardArea.setAlignment(Pos.TOP_LEFT);

        squareGrid.setMinSize(boardSize, boardSize);
        squareGrid.setPrefSize(boardSize, boardSize);
        squareGrid.setMaxSize(boardSize, boardSize);
        squareGrid.setAlignment(Pos.TOP_LEFT);
        squareGrid.setHgap(0);
        squareGrid.setVgap(0);

        pieceLayer.setMinSize(boardSize, boardSize);
        pieceLayer.setPrefSize(boardSize, boardSize);
        pieceLayer.setMaxSize(boardSize, boardSize);
        pieceLayer.setPickOnBounds(false);

        overlay = new TacticalOverlay(SIZE, TILE_SIZE);
        boardArea.getChildren().addAll(squareGrid, overlay.squares(), pieceLayer, overlay.arrows());



        // Create the 64 tiles
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {

                Tile tile = new Tile(col, row, tile1, tile2, tileSize);

                tiles[row][col] = tile;

                squareGrid.add(tile, col, row);
            }
        }
        // Put the board and piece layer in the outer grid
        add(boardArea, 0, 0);
        add(createTacticalPanel(boardSize), 0, 1);
    }

    // Add a piece
    public void addPiece(int x, int y, String asset, String name, Boolean isWhite, Boolean isSlide, int[][] general, int[][] killerMoves) {

        PieceView piece = new PieceView(x, y, asset, TILE_SIZE);

        pieces[y][x] = piece;
        Piece makePiece = new Piece(name);
        makePiece.setWhite(isWhite);
        makePiece.setIsSlide(isSlide);
        makePiece.generalMoves = general;
        makePiece.killMoves = killerMoves;
        makePiece.setName(name);
        if (listener != null) {
            piece.setPieceInputListener(listener);
            listener.addPiece(x, y, makePiece);
        }

        pieceLayer.getChildren().add(piece);
        positionPiece(piece, y, x);
    }

    // Register the game engine
    public void addEngine(GameEngine engine) {

        this.engine = engine;
        listener = engine;

        for (PieceView[] pieceRow : pieces) {
            for (PieceView piece : pieceRow) {

                if (piece != null) {
                    piece.setPieceInputListener(listener);
                }
            }
        }
    }

    // Move an existing piece
    public void movePiece(
            int startY, int startX,
            int endY, int endX
    ) {

        PieceView piece = pieces[startY][startX];

        if (piece == null) return;

        pieces[startY][startX] = null;

        // Remove a captured piece, if present
        PieceView captured = pieces[endY][endX];

        if (captured != null) {
            pieceLayer.getChildren().remove(captured);
        }

        pieces[endY][endX] = piece;

        piece.setBoardPosition(endX, endY);

        positionPiece(piece, endY, endX);
        piece.setTranslateX(0);
        piece.setTranslateY(0);
        piece.toFront();
    }

    // Remove a piece
    public void removePiece(int y, int x) {

        PieceView piece = pieces[y][x];

        if (piece != null) {
            pieceLayer.getChildren().remove(piece);
            pieces[y][x] = null;
        }
    }

    private void positionPiece(PieceView piece, int y, int x) {

        piece.relocate(
                x * TILE_SIZE,
                y * TILE_SIZE
        );
    }

    // Find a tile using scene coordinates
    public Tile getTileAt(double sceneX, double sceneY) {

        var point = boardArea.sceneToLocal(sceneX, sceneY);

        double x = point.getX();
        double y = point.getY();

        double boardSize = SIZE * TILE_SIZE;

        if (x < 0 || y < 0 || x >= boardSize || y >= boardSize) {
            return null;
        }

        int col = (int) (x / TILE_SIZE);
        int row = (int) (y / TILE_SIZE);

        return tiles[row][col];
    }
    public void flipScreen(boolean isWhi){
        double targetAngle = !isWhi ? 180 : 0;

        RotateTransition boardAnimation =
                new RotateTransition(Duration.millis(500), boardArea);

        boardAnimation.setToAngle(targetAngle);
        boardAnimation.setInterpolator(Interpolator.EASE_BOTH);
        pieceLayer.setMouseTransparent(true);
        boardAnimation.setOnFinished(event -> pieceLayer.setMouseTransparent(false));
        boardAnimation.play();

        for (PieceView[] row : pieces) {
            for (PieceView piece : row) {
                if (piece != null) {
                    RotateTransition pieceAnimation =
                            new RotateTransition(Duration.millis(500), piece);

                    pieceAnimation.setToAngle(-targetAngle);
                    pieceAnimation.setInterpolator(Interpolator.EASE_BOTH);
                    pieceAnimation.play();
                }
            }
        }

    }
    private VBox createTacticalPanel(double boardSize) {
        Label heading = new Label("TACTICAL VIEW");
        heading.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #f1f5f9;");
        FlowPane toggles = new FlowPane(14, 8);
        for (CheckBox box : List.of(heatmap, legalMoves, threats, livePreview)) {
            box.setSelected(true);
            box.setStyle("-fx-text-fill: #e2e8f0;");
            box.selectedProperty().addListener((observable, oldValue, newValue) -> {
                if (engine != null) engine.refreshTactics();
            });
            toggles.getChildren().add(box);
        }
        Label white = new Label("Blue: White control");
        white.setStyle("-fx-text-fill: #38bdf8;");
        Label black = new Label("Red: Black control");
        black.setStyle("-fx-text-fill: #f87171;");
        Label green = new Label("Green: legal move");
        green.setStyle("-fx-text-fill: #4ade80;");
        FlowPane legend = new FlowPane(14, 5, white, black, green);
        Label explanation = new Label("Stronger color = more attackers; split squares are contested. Arrows show attacks on opposing pieces.");
        explanation.setWrapText(true);
        explanation.setStyle("-fx-text-fill: #aab7c7; -fx-font-size: 11px;");
        tacticalStatus.setWrapText(true);
        tacticalStatus.setMinHeight(34);
        tacticalStatus.setStyle("-fx-text-fill: #f8fafc; -fx-font-weight: bold;");
        VBox panel = new VBox(7, heading, toggles, legend, explanation, tacticalStatus);
        panel.setPadding(new Insets(10, 12, 10, 12));
        panel.setPrefWidth(boardSize);
        panel.setMaxWidth(boardSize);
        panel.setStyle("-fx-background-color: #202934;");
        return panel;
    }

    public boolean isLivePreviewEnabled() { return livePreview.isSelected(); }

    public void showTactics(Analysis analysis, Square selected, Square hovered, List<Square> legal,
                            boolean preview, boolean whiteTurn, boolean whiteCheck, boolean blackCheck,
                            boolean previewCapture) {
        overlay.draw(analysis, selected, hovered, legal, preview,
                heatmap.isSelected(), legalMoves.isSelected(), threats.isSelected());
        for (PieceView[] row : pieces) for (PieceView piece : row) {
            if (piece != null) piece.setOpacity(1);
        }
        if (previewCapture && hovered != null && pieces[hovered.y()][hovered.x()] != null)
            pieces[hovered.y()][hovered.x()].setOpacity(0.25);
        String status = whiteTurn ? "White to move" : "Black to move";
        if (selected != null) status += "  |  " + selected.notation() + ": " + legal.size() + " legal moves";
        if (hovered != null && selected != null && !hovered.equals(selected)) {
            status += "  |  " + (preview ? "Preview " : "Target ") + hovered.notation();
            if (!legal.contains(hovered)) status += " (illegal)";
            else if (previewCapture) status += " (capture)";
            status += "  |  Control W:" + analysis.whiteControl()[hovered.y()][hovered.x()]
                    + " B:" + analysis.blackControl()[hovered.y()][hovered.x()];
        }
        if (whiteCheck) status += "  |  White in check";
        if (blackCheck) status += "  |  Black in check";
        tacticalStatus.setText(status);
    }

    public Tile getTile(int y, int x) {
        return tiles[y][x];
    }
}
