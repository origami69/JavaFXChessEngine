package com.example.demo;

import javafx.animation.Interpolator;
import javafx.animation.RotateTransition;
import javafx.geometry.Pos;
import javafx.scene.layout.*;
import javafx.scene.media.AudioClip;
import javafx.util.Duration;

public class ChessBoard extends GridPane {

    public final int SIZE;
    private final int TILE_SIZE;
    public static AudioClip sound = new AudioClip(ChessBoard.class.getResource("/com/example/demo/sounds/freesound_community-ficha-de-ajedrez-34722.mp3").toExternalForm());
    private final Tile[][] tiles;
    private final PieceView[][] pieces;
    public static AudioClip sound2 = new AudioClip(ChessBoard.class.getResource("/com/example/demo/sounds/u_xg7ssi08yr-button-clicks-572422.mp3").toExternalForm());

    private final GridPane squareGrid = new GridPane();
    private final Pane pieceLayer = new Pane();
    private final StackPane boardArea = new StackPane();

    private PieceListener listener;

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

        boardArea.getChildren().addAll(squareGrid, pieceLayer);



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
            sound2.play();
        }else{
            sound.play();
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
                new RotateTransition(Duration.millis(800), boardArea);

        boardAnimation.setToAngle(targetAngle);
        boardAnimation.setInterpolator(Interpolator.EASE_BOTH);
        boardAnimation.play();

        for (PieceView[] row : pieces) {
            for (PieceView piece : row) {
                if (piece != null) {
                    RotateTransition pieceAnimation =
                            new RotateTransition(Duration.millis(500), piece);

                    pieceAnimation.setToAngle(-targetAngle);
                    pieceAnimation.setInterpolator(Interpolator.EASE_BOTH);
                    piece.setFlipped();
                    pieceAnimation.play();
                }
            }
        }

    }
    public Tile getTile(int y, int x) {
        return tiles[y][x];
    }
}
