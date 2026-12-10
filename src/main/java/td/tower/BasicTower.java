package td.tower;

import java.util.List;

import td.core.DamageType;
import td.core.GameConstants;
import td.enemy.Enemy;

/** ป้อมพื้นฐาน: ยิงระเบิด ดาเมจโดนศัตรูรอบจุดตกด้วย และวิวัฒนาการเป็นธีมอื่นได้ */
public class BasicTower extends Tower implements Evolvable {

    private static final double SPLASH_RADIUS = 0.75 * GameConstants.TILE;

    public BasicTower(double x, double y) {
        super(TowerCatalog.BASIC, x, y);
    }

    @Override
    protected void attack(Enemy target) {
        if (dodges(target)) return;
        for (Enemy e : getWorld().enemiesInRange(target.getX(), target.getY(), SPLASH_RADIUS)) {
            e.takeDamage(getDamage(), DamageType.PHYSICAL);
        }
    }

    @Override public List<ElementType> evolutionOptions() { return List.of(ElementType.values()); }

    @Override
    public int evolutionCost(ElementType target) {
        return TowerCatalog.of(target).price() - TowerCatalog.BASIC.price();
    }

    @Override
    public Tower evolveTo(ElementType target) {
        return TowerFactory.create(target, getX(), getY());
    }

    @Override public String getSpriteKey() { return "tower_basic"; }
}
