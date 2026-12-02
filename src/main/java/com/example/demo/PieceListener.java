package com.example.demo;

public interface PieceListener {
    void onPieceClicked(int x, int y);
    void onPieceDragged(double sceneX, double sceneY);
    Boolean setOnMouseReleased(double x, double y);
    void addPiece(int x, int y, Piece makePiece);
}
