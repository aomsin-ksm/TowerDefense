package td.tower;

import td.core.DamageType;
import td.effect.BurnEffect;
import td.enemy.Enemy;

/** ป้อมไฟ: ดาเมจ + ติดไฟ (ดาเมจต่อเนื่อง 3 วินาที) */
public class FireTower extends Tower {

    private static final double BURN_DPS = 3.0;
    private static final double BURN_SECONDS = 3.0;

    public FireTower(double x, double y) { super(TowerCatalog.FIRE, x, y); }

    @Override
    protected void attack(Enemy target) {
        if (dodges(target)) return;
        target.takeDamage(getDamage(), DamageType.FIRE);
        target.addEffect(new BurnEffect(BURN_DPS, BURN_SECONDS));
    }

    @Override public String getSpriteKey() { return "tower_fire"; }
}
