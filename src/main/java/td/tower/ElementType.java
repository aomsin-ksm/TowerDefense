package td.tower;

/** ธีมที่ป้อมพื้นฐานวิวัฒนาการไปได้ */
public enum ElementType {
    FIRE("Fire"), WIND("Wind"), DARK("Dark"), ICE("Ice"), POISON("Poison");

    private final String displayName;

    ElementType(String displayName) { this.displayName = displayName; }

    public String getDisplayName() { return displayName; }
}
