package td.tower;

import td.core.GameConstants;
import td.core.GameObject;
import td.core.GameWorld;
import td.enemy.Enemy;
import td.enemy.Evasive;
import td.enemy.Stealthy;

/**
 * แม่ของป้อมทุกชนิด
 *
 * <p>Template method: {@link #update} จัดจังหวะ (cooldown, เลือกเป้า) เหมือนกันทุกป้อม
 * ส่วน {@link #attack} เป็น abstract ให้ป้อมแต่ละธีมทำต่างกัน (polymorphism)
 */
public abstract class Tower extends GameObject {

    private final TowerStats stats;
    private double cooldownLeft;
    private GameWorld world;
    private double sinceShot = 99;          // วินาทีนับจากยิงครั้งล่าสุด (ให้ GUI วาดแสงยิง)
    private double lastTargetX;
    private double lastTargetY;

    protected Tower(TowerStats stats, double x, double y) {
        super(x, y);
        this.stats = stats;
    }

    /** GameWorld เรียกตอนวางป้อม */
    public void setWorld(GameWorld world) { this.world = world; }

    @Override
    public void update(double dt) {
        cooldownLeft -= dt;
        sinceShot += dt;
        if (cooldownLeft > 0 || world == null) return;
        Enemy target = findTarget();
        if (target != null) {
            attack(target);
            sinceShot = 0;
            lastTargetX = target.getX();
            lastTargetY = target.getY();
            cooldownLeft = stats.cooldown();
        }
    }

    /** โจมตีเป้าหมาย: ป้อมแต่ละธีมกำหนดเอง */
    protected abstract void attack(Enemy target);

    /** เลือกศัตรูที่เดินไปไกลที่สุดในระยะที่ป้อมมองเห็น */
    protected Enemy findTarget() {
        Enemy best = null;
        for (Enemy e : world.enemiesInRange(getX(), getY(), getRangePixels())) {
            if (canTarget(e) && (best == null || e.getProgress() > best.getProgress())) {
                best = e;
            }
        }
        return best;
    }

    protected boolean canTarget(Enemy e) {
        if (e instanceof Stealthy s) {
            return s.isVisibleAt(distanceTo(e), getRangePixels());
        }
        return true;
    }

    /** ป้อมเป้าเดี่ยวเรียกก่อนทำดาเมจ: true ถ้าเป้าหมายหลบได้ */
    protected final boolean dodges(Enemy e) {
        return e instanceof Evasive ev && world.getRandom().nextDouble() < ev.getDodgeChance();
    }

    protected GameWorld getWorld() { return world; }

    // ------------------------------------------------------------ ข้อมูลสำหรับกล่องข้อมูลและร้านค้า

    public String getName() { return stats.name(); }
    public int getPrice() { return stats.price(); }
    public double getDamage() { return stats.damage(); }
    public double getCooldown() { return stats.cooldown(); }
    public double getRange() { return stats.range(); }
    public String getDescription() { return stats.description(); }
    public double getRangePixels() { return stats.range() * GameConstants.TILE; }

    public double getSecondsSinceShot() { return sinceShot; }
    public double getLastTargetX() { return lastTargetX; }
    public double getLastTargetY() { return lastTargetY; }

    public int getSellValue() { return (int) (stats.price() * GameConstants.SELL_RATIO); }
}
