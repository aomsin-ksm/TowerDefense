package ui;

import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/** สลับหน้าจอใน Scene เดียวกัน (ขนาดหน้าต่างคงที่ 1024 x 736) */
public class ScreenManager {

    public static final int WIDTH = 1024;
    public static final int HEIGHT = 736;

    private final Scene scene;
    private Screen current;

    public ScreenManager(Stage window) {
        scene = new Scene(new StackPane(), WIDTH, HEIGHT);
        window.setScene(scene);
        window.setResizable(false);
        window.setTitle(Theme.GAME_TITLE);
    }

    public void show(Screen next) {
        if (current != null) current.onHide();
        current = next;
        scene.setRoot(next.getRoot());
        next.onShow();
    }

    public void showMainMenu() { show(new MainMenuScreen(this)); }

    public void showLevelSelect() { show(new LevelSelectScreen(this)); }

    public void startGame(wave.Stage stage) { show(new GameScreen(this, stage)); }
}
