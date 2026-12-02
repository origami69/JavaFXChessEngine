package com.example.demo;

import java.util.List;
import com.example.demo.TacticalPosition.Square;

public class GameEngine implements PieceListener {
    private final ChessBoard board;
    private final TacticalPosition position;
    private boolean whiteTurn = true;
    private Square selected;
    private Square hovered;
    private List<Square> legal = List.of();

    public GameEngine(ChessBoard board) {
        this.board = board;
        position = new TacticalPosition(board.SIZE);
    }

    @Override
    public void addPiece(int x, int y, Piece piece) {
        position.put(new Square(x, y), piece);
    }

    public void refreshTactics() {
        boolean preview = board.isLivePreviewEnabled() && hovered != null && legal.contains(hovered);
        TacticalPosition displayed = preview ? position.after(selected, hovered) : position;
        board.showTactics(displayed.analyze(), selected, hovered, legal, preview,
                whiteTurn, displayed.inCheck(true), displayed.inCheck(false),
                preview && position.at(hovered) != null);
    }

    @Override
    public void onPieceClicked(int x, int y) {
        Square from = new Square(x, y);
        Piece piece = position.at(from);
        selected = piece != null && piece.getWhite() == whiteTurn ? from : null;
        hovered = null;
        legal = selected == null ? List.of() : position.legalMoves(selected, whiteTurn);
        refreshTactics();
    }

    @Override
    public void onPieceDragged(double sceneX, double sceneY) {
        if (selected == null) return;
        Square next = squareAt(sceneX, sceneY);
        if (java.util.Objects.equals(next, hovered)) return;
        hovered = next;
        refreshTactics();
    }

    private Square squareAt(double sceneX, double sceneY) {
        Tile tile = board.getTileAt(sceneX, sceneY);
        return tile == null ? null : new Square(tile.getX(), tile.getY());
    }

    @Override
    public Boolean setOnMouseReleased(double sceneX, double sceneY) {
        Square to = squareAt(sceneX, sceneY);
        boolean accepted = selected != null && position.play(selected, to, whiteTurn);
        if (accepted) {
            board.movePiece(selected.y(), selected.x(), to.y(), to.x());
            whiteTurn = !whiteTurn;
            board.flipScreen(whiteTurn);
        }
        selected = null;
        hovered = null;
        legal = List.of();
        refreshTactics();
        return accepted;
    }

    public boolean isKingSafe(int x, int y, boolean white) {
        return !position.isAttacked(new Square(x, y), !white);
    }
}
