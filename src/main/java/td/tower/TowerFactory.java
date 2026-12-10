package td.tower;

/** สร้างป้อมจากธีม จุดเดียวที่รู้ว่าธีมไหนใช้คลาสอะไร */
public final class TowerFactory {

    private TowerFactory() {}

    public static Tower create(ElementType type, double x, double y) {
        return switch (type) {
            case FIRE   -> new FireTower(x, y);
            case WIND   -> new WindTower(x, y);
            case DARK   -> new DarkTower(x, y);
            case ICE    -> new IceTower(x, y);
            case POISON -> new PoisonTower(x, y);
        };
    }
}
