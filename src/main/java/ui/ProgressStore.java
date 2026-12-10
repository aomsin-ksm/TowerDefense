package ui;

import java.util.ArrayList;
import java.util.List;
import java.util.prefs.Preferences;

import td.tower.ElementType;
import wave.Stage;

/**
 * จำจำนวนด่านที่ชนะแล้วไว้ในเครื่อง (java.util.prefs)
 * ชนะด่านที่ n = ปลดล็อกด่านถัดไป และปลดล็อกป้อมธีมของด่านที่ n ให้ซื้อในร้านค้า
 * ถ้าเขียน/อ่านไม่ได้จะเก็บไว้ในหน่วยความจำอย่างเดียว
 */
public final class ProgressStore {

    private static final String KEY = "clearedStages";
    private static int fallback = 0;

    private ProgressStore() {}

    /** จำนวนด่านที่ชนะแล้ว (0..5) */
    public static int clearedCount() {
        try {
            int n = Preferences.userNodeForPackage(ProgressStore.class).getInt(KEY, 0);
            return Math.max(0, Math.min(Stage.values().length, n));
        } catch (RuntimeException e) {
            return fallback;
        }
    }

    /** จำนวนด่านที่เล่นได้ (1..5) */
    public static int unlockedCount() {
        return Math.min(Stage.values().length, clearedCount() + 1);
    }

    public static boolean isUnlocked(Stage stage) {
        return stage.ordinal() < unlockedCount();
    }

    /** ป้อมธีมที่ปลดล็อกแล้ว (ธีมของด่านที่ชนะแล้ว) ป้อมพื้นฐานมีให้เสมอจึงไม่อยู่ในรายการนี้ */
    public static List<ElementType> unlockedTowers() {
        List<ElementType> list = new ArrayList<>();
        for (int i = 0; i < clearedCount(); i++) list.add(elementOf(Stage.values()[i]));
        return list;
    }

    public static ElementType elementOf(Stage stage) {
        return ElementType.valueOf(stage.name());   // ชื่อด่านกับชื่อธีมตรงกัน (FIRE, WIND, ICE, POISON, DARK)
    }

    /** เรียกเมื่อชนะด่านนี้ */
    public static void markCleared(Stage stage) {
        int wanted = stage.ordinal() + 1;
        if (wanted <= clearedCount()) return;
        fallback = wanted;
        try {
            Preferences.userNodeForPackage(ProgressStore.class).putInt(KEY, wanted);
        } catch (RuntimeException ignored) {
            // เก็บไว้ในหน่วยความจำอย่างเดียวพอ
        }
    }
}
