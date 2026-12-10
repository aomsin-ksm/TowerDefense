package ui;

import javafx.application.Application;

/**
 * จุดเริ่มโปรแกรมสำหรับ jar (java -jar ...)
 * ต้องแยกจาก Main เพราะคลาสที่ extends Application เป็น main ตรงๆ ใน jar ธรรมดาไม่ได้
 */
public final class Launcher {
    private Launcher() {}

    public static void main(String[] args) {
        Application.launch(Main.class, args);
    }
}
