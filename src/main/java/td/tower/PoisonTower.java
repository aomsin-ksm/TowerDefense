package td.tower;

import td.core.DamageType;
import td.effect.PoisonEffect;
import td.enemy.Enemy;

/** ป้อมพิษ: ติดพิษทีละ 1 ชั้น (สูงสุด 5) ชั้นละ 2 ดาเมจ/วินาที */
public class PoisonTower extends Tower {

    public PoisonTower(double x, double y) { super(TowerCatalog.POISON, x, y); }

    @Override
    protected void attack(Enemy target) {
        if (dodges(target)) return;
        target.takeDamage(getDamage(), DamageType.POISON);
        target.addEffect(new PoisonEffect());
    }

    @Override public String getSpriteKey() { return "tower_poison"; }
}
