package td.tower;

import td.core.DamageType;
import td.effect.CurseEffect;
import td.enemy.Enemy;

/** ป้อมมืด: สาปศัตรู รับดาเมจจากทุกป้อมเพิ่ม 25% และได้เงินเพิ่ม 50% เมื่อตาย */
public class DarkTower extends Tower {

    private static final double CURSE_SECONDS = 4.0;

    public DarkTower(double x, double y) { super(TowerCatalog.DARK, x, y); }

    @Override
    protected void attack(Enemy target) {
        if (dodges(target)) return;
        target.takeDamage(getDamage(), DamageType.DARK);
        target.addEffect(new CurseEffect(CURSE_SECONDS));
    }

    @Override public String getSpriteKey() { return "tower_dark"; }
}
