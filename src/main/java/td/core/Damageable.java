package td.core;

/** สิ่งที่รับดาเมจได้ */
public interface Damageable {
    void takeDamage(double amount, DamageType type);
    boolean isDead();
}
