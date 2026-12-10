package td.core;

/**
 * สิ่งที่ต้องวาดลงจอ ชั้น GUI ใช้แค่ interface นี้ ไม่ต้องรู้ว่าเป็นป้อมหรือศัตรูชนิดไหน
 * (ชั้น logic จึงไม่ผูกกับ JavaFX และเขียน JUnit ได้)
 */
public interface Drawable {
    double getX();
    double getY();
    /** ชื่อกุญแจของภาพ เช่น "tower_fire" ให้ GUI ไปหาภาพจากชื่อนี้ */
    String getSpriteKey();
}
