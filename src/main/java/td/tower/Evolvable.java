package td.tower;

import java.util.List;

/** ป้อมที่วิวัฒนาการเป็นป้อมธีมอื่นได้ (ตอนนี้มีแค่ป้อมพื้นฐาน) */
public interface Evolvable {
    List<ElementType> evolutionOptions();

    /** ค่าวิวัฒนาการ = ราคารวมของธีม - ราคาป้อมพื้นฐาน */
    int evolutionCost(ElementType target);

    /** สร้างป้อมใหม่ที่ตำแหน่งเดิม (ยังไม่หักเงิน GameWorld เป็นคนหัก) */
    Tower evolveTo(ElementType target);
}
