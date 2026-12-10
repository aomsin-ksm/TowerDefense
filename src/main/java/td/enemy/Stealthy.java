package td.enemy;

/** ความสามารถ "ล่องหน" ป้อมจะเล็งได้ก็ต่อเมื่อมองเห็น */
public interface Stealthy {
    /**
     * @param distance       ระยะจากป้อมถึงศัตรู (พิกเซล)
     * @param towerRangePx   ระยะยิงของป้อม (พิกเซล)
     */
    boolean isVisibleAt(double distance, double towerRangePx);
}
