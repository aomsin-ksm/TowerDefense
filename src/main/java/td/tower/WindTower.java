package td.tower;

import td.core.DamageType;
import td.enemy.Enemy;

/** ป้อมลม: โจมตีมอนสเตอร์ทุกตัวในระยะ (ดาเมจกว้าง จึงหลบไม่ได้) */
public class WindTower extends Tower {

    public WindTower(double x, double y) { super(TowerCatalog.WIND, x, y); }

    @Override
    protected void attack(Enemy target) {
        for (Enemy e : getWorld().enemiesInRange(getX(), getY(), getRangePixels())) {
            if (canTarget(e)) e.takeDamage(getDamage(), DamageType.WIND);
        }
    }

    @Override public String getSpriteKey() { return "tower_wind"; }
}
