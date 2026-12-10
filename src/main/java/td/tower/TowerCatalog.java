package td.tower;

/** ค่าของป้อมทุกชนิดตามตารางป้อมในสไลด์ แก้บาลานซ์ที่นี่ที่เดียว */
public final class TowerCatalog {

    public static final TowerStats BASIC  = new TowerStats("Basic Tower", 50, 10, 1.0, 2.5, "Fires an explosive shell that also hurts nearby enemies");
    public static final TowerStats FIRE   = new TowerStats("Fire Tower", 100, 12, 1.0, 2.0, "Sets enemies on fire (damage over time for 3 s)");
    public static final TowerStats WIND   = new TowerStats("Wind Tower", 70, 7, 0.5, 3.0, "Hits every enemy inside its range");
    public static final TowerStats DARK   = new TowerStats("Dark Tower", 110, 10, 1.5, 2.5, "Curses enemies: +25% damage taken and +50% coins when they die");
    public static final TowerStats ICE    = new TowerStats("Ice Tower", 75, 5, 1.0, 2.0, "Slows enemies by 40%");
    public static final TowerStats POISON = new TowerStats("Poison Tower", 85, 4, 1.2, 2.5, "Stacks poison (max 5). Each stack deals 2 damage per second");

    private TowerCatalog() {}

    public static TowerStats of(ElementType type) {
        return switch (type) {
            case FIRE   -> FIRE;
            case WIND   -> WIND;
            case DARK   -> DARK;
            case ICE    -> ICE;
            case POISON -> POISON;
        };
    }
}
