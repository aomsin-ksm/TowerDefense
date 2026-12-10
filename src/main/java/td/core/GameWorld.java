package td.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import td.enemy.Enemy;
import td.tower.Evolvable;
import td.tower.ElementType;
import td.tower.Tower;

/**
 * โลกของเกมหนึ่งด่าน เก็บรายการป้อมกับศัตรู และประสานงานกันทุกเฟรม
 * GUI อ่านสถานะผ่าน getter ส่วนการเปลี่ยนแปลงทำผ่านเมธอดของคลาสนี้เท่านั้น
 */
public class GameWorld {

    private final PathTrack track;
    private final Player player;
    private final Random random;
    private final List<Enemy> enemies = new ArrayList<>();
    private final List<Enemy> pendingSpawns = new ArrayList<>();   // กันแก้ลิสต์ระหว่างวน
    private final List<Tower> towers = new ArrayList<>();

    public GameWorld(PathTrack track, Player player, Random random) {
        this.track = track;
        this.player = player;
        this.random = random;
    }

    // ------------------------------------------------------------ คำสั่งจากผู้เล่นและ WaveManager

    public void spawnEnemy(Enemy enemy) { pendingSpawns.add(enemy); }

    /** วางป้อมพื้นฐานหรือป้อมอื่นจากร้านค้า คืน false ถ้าเงินไม่พอ */
    public boolean placeTower(Tower tower) {
        if (!player.spend(tower.getPrice())) return false;
        towers.add(tower);
        tower.setWorld(this);
        return true;
    }

    /** วิวัฒนาการป้อมพื้นฐานเป็นธีมที่เลือก (หักเฉพาะค่าวิวัฒนาการ) */
    public boolean evolveTower(Tower tower, ElementType target) {
        if (!(tower instanceof Evolvable evolvable)) return false;
        int index = towers.indexOf(tower);
        if (index < 0 || !player.spend(evolvable.evolutionCost(target))) return false;
        Tower upgraded = evolvable.evolveTo(target);
        upgraded.setWorld(this);
        towers.set(index, upgraded);
        return true;
    }

    public boolean sellTower(Tower tower) {
        if (!towers.remove(tower)) return false;
        player.earn(tower.getSellValue());
        return true;
    }

    // ------------------------------------------------------------ game loop

    public void update(double dt) {
        enemies.addAll(pendingSpawns);
        pendingSpawns.clear();

        for (Tower t : towers) t.update(dt);

        for (var it = enemies.iterator(); it.hasNext(); ) {
            Enemy e = it.next();
            e.update(dt);
            if (e.isDead()) {
                player.earn(e.getReward());
                e.onDeath(this);            // polymorphism: เมือกแตกตัว ฯลฯ
                it.remove();
            } else if (e.hasReachedBase()) {
                player.loseLives(e.getLivesCost());
                it.remove();
            }
        }
    }

    // ------------------------------------------------------------ ข้อมูลให้ป้อมและ GUI

    public List<Enemy> enemiesInRange(double x, double y, double radius) {
        List<Enemy> result = new ArrayList<>();
        for (Enemy e : enemies) {
            if (!e.isDead() && Math.hypot(e.getX() - x, e.getY() - y) <= radius) result.add(e);
        }
        return result;
    }

    /** ศัตรูที่ยังอยู่ รวมตัวที่รอเข้าฉาก (WaveManager ใช้เช็กว่ารอบจบหรือยัง) */
    public int aliveEnemyCount() { return enemies.size() + pendingSpawns.size(); }

    public List<Enemy> getEnemies() { return Collections.unmodifiableList(enemies); }
    public List<Tower> getTowers() { return Collections.unmodifiableList(towers); }
    public Player getPlayer() { return player; }
    public PathTrack getTrack() { return track; }
    public Random getRandom() { return random; }
}
