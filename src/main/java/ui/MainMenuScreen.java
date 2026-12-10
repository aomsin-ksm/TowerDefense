package ui;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import wave.Stage;

/** หน้าเมนูหลัก: Play (ด่านล่าสุดที่ปลดล็อก) / Map (เลือกด่าน) / Exit และปุ่มเสียงมุมขวาบน */
public class MainMenuScreen implements Screen {

    private final StackPane root = new StackPane();

    public MainMenuScreen(ScreenManager sm) {
        Button play = Theme.button("Play");
        Button levels = Theme.button("Map");
        Button exit = Theme.button("Exit");
        for (Button b : new Button[] {play, levels, exit}) b.setPrefWidth(260);

        play.setOnAction(e -> sm.startGame(Stage.values()[ProgressStore.unlockedCount() - 1]));
        levels.setOnAction(e -> sm.showLevelSelect());
        exit.setOnAction(e -> Platform.exit());

        VBox box = new VBox(16,
                Theme.label(Theme.GAME_TITLE, 48, true, Color.WHITE),
                Theme.label("Defend your base through 10 waves in 5 stages", 18, false, Color.web("#b8c4d6")),
                play, levels, exit);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(40));
        VBox.setMargin(play, new Insets(30, 0, 0, 0));

        Button sound = Theme.soundButton();
        StackPane.setAlignment(sound, Pos.TOP_RIGHT);
        StackPane.setMargin(sound, new Insets(12));

        root.setStyle(Theme.BG_DARK);
        root.getChildren().addAll(box, sound);
        root.setPrefSize(ScreenManager.WIDTH, ScreenManager.HEIGHT);
    }

    @Override public Parent getRoot() { return root; }

    @Override public void onShow() { SoundManager.get().startMusic(); }
}
