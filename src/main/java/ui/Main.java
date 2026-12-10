package ui;

import javafx.application.Application;
import javafx.stage.Stage;

/** ไฟล์หลักของเกม (รันด้วย mvn javafx:run หรือรัน jar ผ่าน {@link Launcher}) */
public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        ScreenManager screens = new ScreenManager(primaryStage);
        screens.showMainMenu();
        primaryStage.show();
    }

    @Override
    public void stop() {
        SoundManager.get().stopMusic();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
