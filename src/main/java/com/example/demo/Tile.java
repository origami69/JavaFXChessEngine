package com.example.demo;
import javafx.scene.image.Image;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.paint.ImagePattern;
import javafx.scene.shape.Rectangle;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class Tile extends StackPane {

    private final int x;
    private final int y;
    private static final Color LIGHT = Color.web("#F0D9B5");
    private static final Color DARK = Color.web("#B58863");
    private static final Map<String, Image> IMAGE_CACHE = new HashMap<>(4);

    public Tile(int x, int y, String tile1, String tile2, int tileSize) {
        this.x = x;
        this.y = y;
        Rectangle background = new Rectangle();
        if(tile1 == null || tile2 == null){
            background.setFill((x + y) % 2 == 0 ? LIGHT : DARK);
        }else{
            Image lightImage = loadImage(tile1, tileSize);
            Image darkImage = loadImage(tile2, tileSize);
            background.setFill(
                    new ImagePattern((x + y) % 2 == 0 ? lightImage : darkImage)
            );
        }
        background.setMouseTransparent(true);
        background.widthProperty().bind(widthProperty());
        background.heightProperty().bind(heightProperty());
        setPrefSize(tileSize, tileSize);
        setMinSize(0, 0);
        getChildren().addAll(background);
    }
    private static Image loadImage(String path, double size) {
        String key = path + "@" + size;

        return IMAGE_CACHE.computeIfAbsent(key, k -> {
            var url = Objects.requireNonNull(
                    Tile.class.getResource(path),
                    "Image not found: " + path
            );

            return new Image(url.toExternalForm(), size, size, true, true);
        });
    }
    public int getX() {
        return this.x;
    }

    public int getY() {
        return this.y;
    }

}