package td.tower;

/**
 * ค่าของป้อม ตรงกับกล่องข้อมูลในหน้าเกม
 *
 * @param name        Name
 * @param price       ราคารวม (ป้อมพื้นฐาน + ค่าวิวัฒนาการ)
 * @param damage      damage
 * @param cooldown    time refresh (วินาที)
 * @param range       radius (ช่อง)
 * @param description description
 */
public record TowerStats(String name, int price, double damage, double cooldown,
                         double range, String description) {}
