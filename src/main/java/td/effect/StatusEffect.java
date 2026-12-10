package td.effect;

import td.enemy.Enemy;

/**
 * สถานะที่ติดกับศัตรู (ติดไฟ ชะลอ พิษ สาป)
 * ป้อมใหม่ ๆ เพิ่มสถานะใหม่ได้โดยไม่ต้องแก้คลาสศัตรู
 * ตัวคูณทั้งสามมีค่าเริ่มต้นเป็น 1 คลาสที่ใช้ override เฉพาะตัวที่เกี่ยวข้อง
 */
public interface StatusEffect {

    String getName();

    /** เรียกทุกเฟรมโดย Enemy */
    void update(Enemy target, double dt);

    boolean isExpired();

    /** ถูกติดซ้ำ: แต่ละสถานะตัดสินเองว่าจะรีเซ็ตเวลาหรือสะสมชั้น */
    void merge(StatusEffect incoming);

    default double speedMultiplier() { return 1.0; }
    default double damageTakenMultiplier() { return 1.0; }
    default double rewardMultiplier() { return 1.0; }
}
