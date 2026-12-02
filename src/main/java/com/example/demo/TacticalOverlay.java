package com.example.demo;

import java.util.List;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import com.example.demo.TacticalPosition.Analysis;
import com.example.demo.TacticalPosition.Square;
import com.example.demo.TacticalPosition.Threat;

/** Two mouse-transparent canvases: square colors below pieces, arrows above. */
final class TacticalOverlay {
    private static final Color WHITE_CONTROL = Color.web("#38bdf8");
    private static final Color BLACK_CONTROL = Color.web("#f87171");
    private static final Color LEGAL = Color.web("#22c55e");
    private static final Color PREVIEW = Color.web("#fbbf24");
    private final Canvas squares, arrows;
    private final int size, tile;

    TacticalOverlay(int size, int tile) {
        this.size = size;
        this.tile = tile;
        squares = new Canvas(size * tile, size * tile);
        arrows = new Canvas(size * tile, size * tile);
        squares.setMouseTransparent(true);
        arrows.setMouseTransparent(true);
    }

    Canvas squares() { return squares; }
    Canvas arrows() { return arrows; }

    void draw(Analysis analysis, Square selected, Square hovered, List<Square> legal,
              boolean preview, boolean heatmap, boolean moves, boolean threats) {
        GraphicsContext below = squares.getGraphicsContext2D();
        GraphicsContext above = arrows.getGraphicsContext2D();
        below.clearRect(0, 0, size * tile, size * tile);
        above.clearRect(0, 0, size * tile, size * tile);
        if (heatmap) {
            for (int y = 0; y < size; y++) for (int x = 0; x < size; x++) {
                int w = analysis.whiteControl()[y][x], b = analysis.blackControl()[y][x];
                if (w > 0 && b > 0) {
                    fill(below, WHITE_CONTROL, w, x * tile, y * tile, tile / 2.0);
                    fill(below, BLACK_CONTROL, b, x * tile + tile / 2.0, y * tile, tile / 2.0);
                } else if (w > 0) fill(below, WHITE_CONTROL, w, x * tile, y * tile, tile);
                else if (b > 0) fill(below, BLACK_CONTROL, b, x * tile, y * tile, tile);
            }
        }
        if (moves && selected != null) {
            outline(above, selected, LEGAL, 3);
            for (Square target : legal) {
                double cx = center(target.x()), cy = center(target.y());
                above.setFill(Color.color(0.08, 0.5, 0.23, 0.85));
                above.fillOval(cx - 8, cy - 8, 16, 16);
                above.setStroke(Color.WHITE);
                above.setLineWidth(1.5);
                above.strokeOval(cx - 8, cy - 8, 16, 16);
            }
        }
        if (threats) {
            for (Threat threat : analysis.threats()) drawArrow(above, threat);
        }
        if (preview) outline(above, hovered, PREVIEW, 4);
        else if (moves && selected != null && hovered != null && !hovered.equals(selected)) {
            outline(above, hovered, legal.contains(hovered) ? LEGAL : Color.web("#f87171"), 3);
        }
    }

    private void fill(GraphicsContext g, Color color, int count, double x, double y, double width) {
        g.setFill(Color.color(color.getRed(), color.getGreen(), color.getBlue(), Math.min(0.16 + count * 0.12, 0.75)));
        g.fillRect(x, y, width, tile);
    }

    private void outline(GraphicsContext g, Square square, Color color, double width) {
        g.setStroke(color);
        g.setLineWidth(width);
        g.strokeRect(square.x() * tile + 4, square.y() * tile + 4, tile - 8, tile - 8);
    }

    private double center(int coordinate) { return (coordinate + 0.5) * tile; }

    private void drawArrow(GraphicsContext g, Threat threat) {
        double x1 = center(threat.from().x()), y1 = center(threat.from().y());
        double x2 = center(threat.to().x()), y2 = center(threat.to().y());
        double length = Math.hypot(x2 - x1, y2 - y1);
        if (length == 0) return;
        double dx = (x2 - x1) / length, dy = (y2 - y1) / length;
        // Offset reciprocal arrows in opposite directions, and leave the piece centers visible.
        x1 += dx * 18 - dy * 6; y1 += dy * 18 + dx * 6;
        x2 -= dx * 23 + dy * 6; y2 -= dy * 23 - dx * 6;
        Color color = threat.white() ? WHITE_CONTROL : BLACK_CONTROL;
        g.setStroke(Color.color(0, 0, 0, 0.65));
        g.setLineWidth(7);
        g.strokeLine(x1, y1, x2, y2);
        g.setStroke(color);
        g.setLineWidth(4);
        g.strokeLine(x1, y1, x2, y2);
        g.setFill(color);
        g.fillPolygon(new double[]{x2 + dx * 7, x2 - dx * 10 - dy * 8, x2 - dx * 10 + dy * 8},
                new double[]{y2 + dy * 7, y2 - dy * 10 + dx * 8, y2 - dy * 10 - dx * 8}, 3);
    }
}
