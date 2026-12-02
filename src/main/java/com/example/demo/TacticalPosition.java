package com.example.demo;

import java.util.ArrayList;
import java.util.List;

/** Shared, JavaFX-independent movement and tactical analysis. Coordinates are x,y. */
public final class TacticalPosition {
    public record Square(int x, int y) {
        public String notation() { return "" + (char) ('a' + x) + (8 - y); }
    }
    public record Threat(Square from, Square to, boolean white) {}
    public record Analysis(int[][] whiteControl, int[][] blackControl, List<Threat> threats) {}

    private final Piece[][] pieces;
    private final int size;

    public TacticalPosition(int size) {
        this.size = size;
        pieces = new Piece[size][size];
    }

    private TacticalPosition(TacticalPosition source) {
        this(source.size);
        for (int y = 0; y < size; y++)
            System.arraycopy(source.pieces[y], 0, pieces[y], 0, size);
    }

    public boolean contains(Square square) {
        return square != null && square.x >= 0 && square.y >= 0
                && square.x < size && square.y < size;
    }

    public Piece at(Square square) { return contains(square) ? pieces[square.y][square.x] : null; }
    public void put(Square square, Piece piece) { pieces[square.y][square.x] = piece; }

    /** Geometric attacks include defended friendly pieces and pinned pieces. */
    public List<Square> attacksFrom(Square from) {
        Piece piece = at(from);
        if (piece == null) return List.of();
        int[][] vectors = piece.killMoves != null ? piece.killMoves : piece.generalMoves;
        List<Square> result = new ArrayList<>();
        if (vectors == null) return result;
        for (int[] vector : vectors) {
            if (vector[0] == 0 && vector[1] == 0) continue;
            Square to = new Square(from.x + vector[0], from.y + vector[1]);
            while (contains(to)) {
                if (!result.contains(to)) result.add(to);
                if (!piece.getSlide() || at(to) != null) break;
                to = new Square(to.x + vector[0], to.y + vector[1]);
            }
        }
        return result;
    }

    public boolean isAttacked(Square square, boolean byWhite) {
        for (int y = 0; y < size; y++) for (int x = 0; x < size; x++) {
            Square from = new Square(x, y);
            Piece piece = at(from);
            if (piece != null && piece.getWhite() == byWhite && attacksFrom(from).contains(square))
                return true;
        }
        return false;
    }

    public boolean inCheck(boolean white) {
        for (int y = 0; y < size; y++) for (int x = 0; x < size; x++) {
            Square square = new Square(x, y);
            Piece piece = at(square);
            if (piece != null && piece.getWhite() == white && "king".equals(piece.getName()))
                return isAttacked(square, !white);
        }
        return false;
    }

    private boolean followsVector(Square from, Square to, int[][] vectors, boolean slide) {
        if (vectors == null) return false;
        for (int[] vector : vectors) {
            if (vector[0] == 0 && vector[1] == 0) continue;
            Square step = new Square(from.x + vector[0], from.y + vector[1]);
            while (contains(step)) {
                if (step.equals(to)) return true;
                if (!slide || at(step) != null) break;
                step = new Square(step.x + vector[0], step.y + vector[1]);
            }
        }
        return false;
    }

    public boolean isLegal(Square from, Square to, boolean whiteTurn) {
        if (!contains(from) || !contains(to) || from.equals(to)) return false;
        Piece mover = at(from), target = at(to);
        if (mover == null || mover.getWhite() != whiteTurn) return false;
        if (target != null && (target.getWhite() == whiteTurn || "king".equals(target.getName())))
            return false;
        int[][] vectors = target != null && mover.killMoves != null ? mover.killMoves : mover.generalMoves;
        if (!followsVector(from, to, vectors, mover.getSlide())) return false;
        if ("pawn".equals(mover.getName()) && Math.abs(to.y - from.y) == 2) {
            if (from.y != (whiteTurn ? size - 2 : 1) || at(new Square(from.x, (from.y + to.y) / 2)) != null)
                return false;
        }
        return !after(from, to).inCheck(whiteTurn);
    }

    public List<Square> legalMoves(Square from, boolean whiteTurn) {
        List<Square> result = new ArrayList<>();
        for (int y = 0; y < size; y++) for (int x = 0; x < size; x++) {
            Square to = new Square(x, y);
            if (isLegal(from, to, whiteTurn)) result.add(to);
        }
        return List.copyOf(result);
    }

    /** A shallow board copy is enough: analysis never mutates Piece objects. */
    public TacticalPosition after(Square from, Square to) {
        TacticalPosition result = new TacticalPosition(this);
        result.put(to, at(from));
        result.put(from, null);
        return result;
    }

    public boolean play(Square from, Square to, boolean whiteTurn) {
        if (!isLegal(from, to, whiteTurn)) return false;
        Piece mover = at(from);
        put(to, mover);
        put(from, null);
        return true;
    }

    public Analysis analyze() {
        int[][] white = new int[size][size], black = new int[size][size];
        List<Threat> threats = new ArrayList<>();
        for (int y = 0; y < size; y++) for (int x = 0; x < size; x++) {
            Square from = new Square(x, y);
            Piece piece = at(from);
            if (piece == null) continue;
            int[][] control = piece.getWhite() ? white : black;
            for (Square to : attacksFrom(from)) {
                control[to.y][to.x]++;
                Piece target = at(to);
                if (target != null && target.getWhite() != piece.getWhite())
                    threats.add(new Threat(from, to, piece.getWhite()));
            }
        }
        return new Analysis(white, black, List.copyOf(threats));
    }
}
