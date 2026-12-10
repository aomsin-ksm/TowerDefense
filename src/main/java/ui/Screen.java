package ui;

import javafx.scene.Parent;

/** หน้าจอหนึ่งหน้าของเกม (เมนู, เลือกด่าน, เล่นเกม) */
public interface Screen {
    Parent getRoot();

    default void onShow() {}

    default void onHide() {}
}
