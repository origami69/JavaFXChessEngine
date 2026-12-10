package com.example.demo;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.geometry.Pos;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import javafx.scene.media.AudioClip;


public class PieceView extends StackPane {

    private static final Map<String, Image> IMAGE_CACHE =  new HashMap<>();
    // Load from resource or file path
    private int x;
    private int y;

    private double mouseX;
    private double mouseY;
    boolean isFlipped = false;
    private PieceListener listener;
    private final ImageView imageView = new ImageView();
    public PieceView(int x, int y, String asset, int tileSize) {

        this.x = x;
        this.y = y;

        imageView.setImage(loadImage(asset, 68));
        imageView.setPreserveRatio(true);
        imageView.setFitWidth(68);
        imageView.setFitHeight(68);

        // Invisible but clickable hitbox
        Rectangle hitbox = new Rectangle(tileSize, tileSize);
        hitbox.setFill(Color.TRANSPARENT);

        getChildren().addAll(hitbox, imageView);

        setPrefSize(tileSize, tileSize);
        setMinSize(tileSize, tileSize);
        setMaxSize(tileSize, tileSize);

        setAlignment(Pos.CENTER);

        setOnMousePressed(event -> {

            if (event.getButton() == MouseButton.PRIMARY) {
                mouseX = event.getSceneX();
                mouseY = event.getSceneY();

                if (listener != null) {
                    listener.onPieceClicked(this.x, this.y);
                }
            }
        });

        setOnMouseDragged(event -> {

            double deltaX = event.getSceneX() - mouseX;
            double deltaY = event.getSceneY() - mouseY;

            if (isFlipped) {
                deltaX = -deltaX;
                deltaY = -deltaY;
            }

            setTranslateX(getTranslateX() + deltaX);
            setTranslateY(getTranslateY() + deltaY);

            toFront();

            mouseX = event.getSceneX();
            mouseY = event.getSceneY();
        });

        setOnMouseReleased(event -> {

            if (event.getButton() == MouseButton.PRIMARY) {

                if (listener != null) {
                    boolean accepted = listener.setOnMouseReleased(
                            event.getSceneX(),
                            event.getSceneY()
                    );

                    if (!accepted) {
                        setTranslateX(0);
                        setTranslateY(0);
                    }
                }
            }else{
                setTranslateX(0);
                setTranslateY(0);
            }
        });
    }

    public void setFlipped() {
        isFlipped = !isFlipped;
    }

    public void setPieceInputListener(PieceListener listener) {
        this.listener = listener;
    }

    public void setBoardPosition(int x, int y) {
        this.x = x;
        this.y = y;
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
}