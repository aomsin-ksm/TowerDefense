package ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import td.map.StageMap;
import td.map.StageMaps;
import wave.Stage;

/** หน้าเลือกด่าน: การ์ด 5 ใบ มีแมพย่อ ด่านที่ยังไม่ปลดล็อกกดไม่ได้ */
public class LevelSelectScreen implements Screen {

    private static final int CELL = 10;

    private final StackPane root = new StackPane();

    public LevelSelectScreen(ScreenManager sm) {
        HBox cards = new HBox(12);
        cards.setAlignment(Pos.CENTER);
        for (Stage stage : Stage.values()) cards.getChildren().add(card(sm, stage));

        Button back = Theme.button("Back");
        back.setOnAction(e -> sm.showMainMenu());

        VBox box = new VBox(26, Theme.label("Select Stage", 40, true, Color.WHITE), cards, back);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(20));

        Button sound = Theme.soundButton();
        StackPane.setAlignment(sound, Pos.TOP_RIGHT);
        StackPane.setMargin(sound, new Insets(12));

        root.setStyle(Theme.BG_DARK);
        root.getChildren().addAll(box, sound);
        root.setPrefSize(ScreenManager.WIDTH, ScreenManager.HEIGHT);
    }

    private VBox card(ScreenManager sm, Stage stage) {
        boolean unlocked = ProgressStore.isUnlocked(stage);
        StageMap map = StageMaps.of(stage);

        Canvas thumb = new Canvas(StageMap.COLS * CELL, StageMap.ROWS * CELL);
        Theme.drawMini(thumb.getGraphicsContext2D(), map, CELL);
        thumb.setOpacity(unlocked ? 1.0 : 0.35);

        Button play = Theme.button(unlocked ? "Play" : "Locked");
        play.setDisable(!unlocked);
        play.setOnAction(e -> sm.startGame(stage));

        VBox card = new VBox(8,
                Theme.label("Stage " + (stage.ordinal() + 1), 22, true, Theme.accentOf(stage).brighter()),
                Theme.label(map.getName(), 15, true, Color.WHITE),
                thumb,
                play);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(12));
        card.setPrefWidth(StageMap.COLS * CELL + 24);
        card.setStyle("-fx-background-color: #232f3e; -fx-background-radius: 12; -fx-border-radius: 12;"
                + "-fx-border-width: 3; -fx-border-color: " + Theme.css(Theme.accentOf(stage)) + ";");
        return card;
    }

    @Override public Parent getRoot() { return root; }
}
