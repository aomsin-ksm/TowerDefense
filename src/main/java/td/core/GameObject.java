package td.core;

/**
 * แม่ของวัตถุที่อยู่บนแผนที่ (ป้อม ศัตรู)
 * เก็บตำแหน่งแบบ private ลูกเปลี่ยนตำแหน่งได้ผ่าน setPosition เท่านั้น
 */
public abstract class GameObject implements Drawable, Updatable {

    private double x;
    private double y;

    protected GameObject(double x, double y) {
        this.x = x;
        this.y = y;
    }

    @Override public double getX() { return x; }
    @Override public double getY() { return y; }

    protected void setPosition(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public double distanceTo(GameObject other) {
        return Math.hypot(x - other.x, y - other.y);
    }
}
