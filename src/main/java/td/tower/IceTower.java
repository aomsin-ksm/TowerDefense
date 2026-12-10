package td.tower;

import td.core.DamageType;
import td.effect.SlowEffect;
import td.enemy.Enemy;

/** ป้อมน้ำแข็ง: ชะลอความเร็ว 40% */
public class IceTower extends Tower {

    private static final double SLOW_FRACTION = 0.40;
    private static final double SLOW_SECONDS = 2.0;

    public IceTower(double x, double y) { super(TowerCatalog.ICE, x, y); }

    @Override
    protected void attack(Enemy target) {
        if (dodges(target)) return;
        target.takeDamage(getDamage(), DamageType.ICE);
        target.addEffect(new SlowEffect(SLOW_FRACTION, SLOW_SECONDS));
    }

    @Override public String getSpriteKey() { return "tower_ice"; }
}
