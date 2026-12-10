
package com.example.demo;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Launcher extends Application {

    @Override
    public void start(Stage stage) {
        //can be nullable with default
        ChessBoard board = new ChessBoard("/com/example/demo/tiles/Pale Maple Wood Grain Texture.png",
                "/com/example/demo/tiles/Rich Walnut Wood Grain Texture.png",
                8,
                80
        );
        GameEngine engine = new GameEngine(board);
        board.addEngine(engine);
        for(int i = 0; i < 8; i++){
            board.addPiece(i, 6, "/com/example/demo/pieceAssets/wP.png",
                    "pawn", true,false, new int[][]{{0, -1}, {0, -2}}, new int[][]{{-1, -1,}, {1, -1}}
                    );
            board.addPiece(i, 1, "/com/example/demo/pieceAssets/bP.png",
                    "pawn", false,false, new int[][]{{0, 1}, {0, 2}}, new int[][]{{1, 1,}, {-1, 1}}
                    );
        }
        board.addPiece(0, 7, "/com/example/demo/pieceAssets/wR.png",
        "rook", true, true, new int[][]{{-1,0},{0,-1},{1,0},{0,1}}, null
        );
        board.addPiece(1, 7, "/com/example/demo/pieceAssets/wN.png",
                "knight", true, false, new int[][]{
                        {-2, -1}, {-2, 1},
                        {2, -1}, {2, 1},
                        {-1, -2}, {-1, 2},
                        {1, -2}, {1, 2}
                }, null
        );
        board.addPiece(2, 7, "/com/example/demo/pieceAssets/wB.png",
                "bishop", true, true, new int[][]{{-1, -1}, {-1, 1},
                        {1, -1}, {1, 1}}, null
        );
        board.addPiece(3, 7, "/com/example/demo/pieceAssets/wQ.png",
                "queen", true, true, new int[][]
                        {{-1, 0}, {1, 0},
                        {0, -1}, {0, 1},
                        {-1, -1}, {-1, 1},
                        {1, -1}, {1, 1}}, null
        );
        board.addPiece(4, 7, "/com/example/demo/pieceAssets/wK.png",
                "king", true, false, new int[][]{
                        {-1, 0}, {1, 0},
                        {0, -1}, {0, 1},
                        {-1, -1}, {-1, 1},
                        {1, -1}, {1, 1}
                }, null
        );
        board.addPiece(5, 7, "/com/example/demo/pieceAssets/wB.png",
                "bishop", true, true, new int[][]{{-1, -1}, {-1, 1},
                        {1, -1}, {1, 1}}, null
        );
        board.addPiece(6, 7, "/com/example/demo/pieceAssets/wN.png",
                "knight", true, false, new int[][]{
                        {-2, -1}, {-2, 1},
                        {2, -1}, {2, 1},
                        {-1, -2}, {-1, 2},
                        {1, -2}, {1, 2}
                }, null
        );
        board.addPiece(7, 7, "/com/example/demo/pieceAssets/wR.png",
                "rook", true, true, new int[][]{{-1,0},{0,-1},{1,0},{0,1}}, null
        );
        board.addPiece(0, 0, "/com/example/demo/pieceAssets/bR.png",
                "rook", false, true, new int[][]{{-1,0},{0,-1},{1,0},{0,1}}, null
        );
        board.addPiece(1, 0, "/com/example/demo/pieceAssets/bN.png",
                "knight", false, false, new int[][]{
                        {-2, -1}, {-2, 1},
                        {2, -1}, {2, 1},
                        {-1, -2}, {-1, 2},
                        {1, -2}, {1, 2}
                }, null
        );
        board.addPiece(2, 0, "/com/example/demo/pieceAssets/bB.png",
                "bishop", false, true, new int[][]{{-1, -1}, {-1, 1},
                        {1, -1}, {1, 1}}, null
        );
        board.addPiece(3, 0, "/com/example/demo/pieceAssets/bQ.png",
                "queen", false, true, new int[][]
                        {{-1, 0}, {1, 0},
                        {0, -1}, {0, 1},
                        {-1, -1}, {-1, 1},
                        {1, -1}, {1, 1}}, null
        );
        board.addPiece(4, 0, "/com/example/demo/pieceAssets/bK.png",
                "king", false, false, new int[][]{
                        {-1, 0}, {1, 0},
                        {0, -1}, {0, 1},
                        {-1, -1}, {-1, 1},
                        {1, -1}, {1, 1}
                }, null
        );
        board.addPiece(5, 0, "/com/example/demo/pieceAssets/bB.png",
                "bishop", false, true, new int[][]{{-1, -1}, {-1, 1},
                        {1, -1}, {1, 1}}, null
        );
        board.addPiece(6, 0, "/com/example/demo/pieceAssets/bN.png",
                "knight", false, false, new int[][]{
                        {-2, -1}, {-2, 1},
                        {2, -1}, {2, 1},
                        {-1, -2}, {-1, 2},
                        {1, -2}, {1, 2}
                }, null
        );
        board.addPiece(7, 0, "/com/example/demo/pieceAssets/bR.png",
                "rook", false, true, new int[][]{{-1,0},{0,-1},{1,0},{0,1}}, null
        );
        Scene scene = new Scene(board);
        board.setStyle("-fx-background-color: #252D38;");
        stage.setTitle("Chess Engine");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
    @Override
    public void stop() {
        Platform.exit();
    }
}