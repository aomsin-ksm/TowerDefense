package ui;

import javafx.event.ActionEvent;
import javafx.geometry.Pos;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Text;
import td.tower.ElementType;
import td.map.StageMap;
import wave.Stage;

/** สี ฟอนต์ และตัวช่วยสร้างปุ่ม/ป้ายให้หน้าตาเหมือนกันทั้งเกม (แก้ธีมที่นี่ที่เดียว) */
public final class Theme {

    public static final String GAME_TITLE = "Tower Defense 5 Elements";   // ใส่ชื่อเกมจริงตรงนี้

    // สีแมพตามที่กำหนด: ทางเดินดำ ช่องว่างขาว จุดวางป้อมเขียว
    public static final Color PATH = Color.BLACK;
    public static final Color EMPTY = Color.WHITE;
    public static final Color SPOT = Color.web("#3cb44b");
    public static final Color SPOT_BORDER = Color.web("#1e7a2c");
    public static final Color GRID = Color.web("#d9d9d9");

    /** ฟอนต์ไทยตัวแรกที่มีในเครื่อง (Windows: Leelawadee UI, Mac: Thonburi) ตัวหนาของ Tahoma บน Mac สระซ้อนผิด */
    public static final String THAI_FAMILY = pickThaiFamily();
    public static final String FONT = "-fx-font-family: '" + THAI_FAMILY + "';";
    public static final String BG_DARK = "-fx-background-color: linear-gradient(to bottom, #1b2430, #0d1218);";

    private static String pickThaiFamily() {
        java.util.List<String> installed = javafx.scene.text.Font.getFamilies();
        for (String name : new String[] {"Leelawadee UI", "Thonburi", "Sukhumvit Set", "Noto Sans Thai",
                "Sarabun", "Tahoma", "Ayuthaya"}) {
            if (installed.contains(name)) return name;
        }
        return javafx.scene.text.Font.getDefault().getFamily();
    }

    /** ฟอนต์สำหรับวาดบน Canvas */
    public static javafx.scene.text.Font font(boolean bold, double size) {
        return javafx.scene.text.Font.font(THAI_FAMILY,
                bold ? javafx.scene.text.FontWeight.BOLD : javafx.scene.text.FontWeight.NORMAL, size);
    }

    private static final String BTN = FONT + "-fx-font-size: 15px; -fx-text-fill: white; -fx-font-weight: bold;"
            + "-fx-background-color: #3b5b8c; -fx-background-radius: 8; -fx-padding: 8 18 8 18; -fx-cursor: hand;";
    private static final String BTN_HOVER = BTN.replace("#3b5b8c", "#4c76b5");
    private static final String BTN_OFF = BTN.replace("#3b5b8c", "#555b66").replace("-fx-cursor: hand;", "");

    private Theme() {}

    public static Color accentOf(Stage stage) {
        return switch (stage) {
            case FIRE -> Color.web("#e65100");
            case WIND -> Color.web("#f9a825");
            case ICE -> Color.web("#0288d1");
            case POISON -> Color.web("#558b2f");
            case DARK -> Color.web("#8e24aa");
        };
    }

    public static String css(Color c) {
        return String.format("#%02x%02x%02x", (int) Math.round(c.getRed() * 255),
                (int) Math.round(c.getGreen() * 255), (int) Math.round(c.getBlue() * 255));
    }

    /** ปุ่มเล็กสำหรับแถบล่าง */
    public static Button smallButton(String text) {
        Button b = new Button(text);
        String normal = BTN.replace("-fx-font-size: 15px", "-fx-font-size: 13px").replace("8 18 8 18", "5 10 5 10");
        String hover = normal.replace("#3b5b8c", "#4c76b5");
        String off = normal.replace("#3b5b8c", "#555b66").replace("-fx-cursor: hand;", "");
        b.setStyle(normal);
        b.setOnMouseEntered(e -> b.setStyle(b.isDisabled() ? off : hover));
        b.setOnMouseExited(e -> b.setStyle(b.isDisabled() ? off : normal));
        b.disabledProperty().addListener((obs, was, now) -> b.setStyle(now ? off : normal));
        b.addEventHandler(ActionEvent.ACTION, e -> SoundManager.get().play("click"));
        return b;
    }

    private static String soundText() {
        return SoundManager.get().isMuted() ? "Sound: OFF" : "Sound: ON";
    }

    /** ปุ่มเปิด/ปิดเสียง วางมุมขวาบนของทุกหน้า */
    public static Button soundButton() {
        Button b = button(soundText());
        b.setOnAction(e -> {
            SoundManager.get().toggleMute();
            b.setText(soundText());
        });
        return b;
    }

    /** สีของป้อมแต่ละธีม (null = ป้อมพื้นฐาน) */
    public static Color towerColor(ElementType type) {
        if (type == null) return Color.web("#78909c");
        return switch (type) {
            case FIRE -> Color.web("#e53935");
            case WIND -> Color.web("#26c6da");
            case DARK -> Color.web("#7b1fa2");
            case ICE -> Color.web("#64b5f6");
            case POISON -> Color.web("#c0ca33");
        };
    }

    /** ไอคอนเหรียญสีทอง */
    public static StackPane coinIcon(double radius) {
        Circle c = new Circle(radius, Color.web("#f2b632"));
        c.setStroke(Color.web("#b8860b"));
        Text t = new Text("$");
        t.setStyle(FONT + "-fx-font-weight: bold; -fx-font-size: " + (int) (radius * 1.3) + "px;");
        t.setFill(Color.web("#7a5200"));
        return new StackPane(c, t);
    }

    public static Button button(String text) {
        Button b = new Button(text);
        styleButton(b);
        b.addEventHandler(ActionEvent.ACTION, e -> SoundManager.get().play("click"));
        return b;
    }

    /** ใส่สไตล์ปุ่ม (และเปลี่ยนสีตอนถูกปิดใช้งานอัตโนมัติ) */
    public static void styleButton(Button b) {
        b.setStyle(b.isDisabled() ? BTN_OFF : BTN);
        b.setOnMouseEntered(e -> b.setStyle(b.isDisabled() ? BTN_OFF : BTN_HOVER));
        b.setOnMouseExited(e -> b.setStyle(b.isDisabled() ? BTN_OFF : BTN));
        b.disabledProperty().addListener((obs, was, now) -> b.setStyle(now ? BTN_OFF : BTN));
    }

    public static Label label(String text, int size, boolean bold, Color color) {
        Label l = new Label(text);
        l.setStyle(FONT + "-fx-font-size: " + size + "px;" + (bold ? "-fx-font-weight: bold;" : "")
                + "-fx-text-fill: " + css(color) + ";");
        l.setAlignment(Pos.CENTER_LEFT);
        return l;
    }

    /** วาดแมพย่อ (ใช้ในหน้าเลือกด่าน) ช่องละ cell พิกเซล */
    public static void drawMini(GraphicsContext g, StageMap map, int cell) {
        g.setFill(EMPTY);
        g.fillRect(0, 0, StageMap.COLS * cell, StageMap.ROWS * cell);
        g.setFill(PATH);
        for (int[] c : map.getPathCells()) g.fillRect(c[0] * cell, c[1] * cell, cell, cell);
        g.setFill(SPOT);
        for (int i = 0; i < map.getSpotCount(); i++) {
            int[] s = map.getSpot(i);
            g.fillRect(s[0] * cell, s[1] * cell, cell, cell);
        }
    }
}
