package td.game;

import java.util.Random;

import td.core.GameConstants;
import td.core.GameWorld;
import td.core.Player;
import td.enemy.EnemyFactory;
import td.map.StageMap;
import td.map.StageMaps;
import td.tower.BasicTower;
import td.tower.ElementType;
import td.tower.Tower;
import td.tower.TowerFactory;
import td.tower.TowerCatalog;
import wave.EnemyType;
import wave.Stage;
import wave.WaveManager;

/**
 * เกมหนึ่งด่านตั้งแต่เริ่มจนจบ รวม map + world + wave + player ไว้ที่เดียว
 * ไม่พึ่ง JavaFX จึงทดสอบด้วย JUnit ได้ ส่วน GUI เรียก update(dt) ทุกเฟรมแล้วอ่านค่าไปวาด
 */
public class GameSession {

    public enum State { RUNNING, PAUSED, WON, LOST }

    public static final int START_COINS = 200;
    public static final int START_LIVES = 20;

    private final Stage stage;
    private final StageMap map;
    private final GameWorld world;
    private final WaveManager waves = new WaveManager();
    private State state = State.RUNNING;

    public GameSession(Stage stage, Random random) {
        this(stage, new Player(START_COINS, START_LIVES), random);
    }

    public GameSession(Stage stage, Player player, Random random) {
        this.stage = stage;
        this.map = StageMaps.of(stage);
        this.world = new GameWorld(map.toTrack(), player, random);
    }

    /** เดินเกมไป dt วินาที (ไม่ทำอะไรถ้าหยุดชั่วคราวหรือจบแล้ว) */
    public void update(double dt) {
        if (state != State.RUNNING) return;
        for (EnemyType type : waves.update(dt, world.aliveEnemyCount())) {
            world.spawnEnemy(EnemyFactory.create(type, stage, world.getTrack()));
        }
        world.update(dt);
        if (world.getPlayer().isDefeated()) {
            state = State.LOST;
        } else if (waves.isFinished()) {
            state = State.WON;
        }
    }

    // ------------------------------------------------------------ คำสั่งผู้เล่น

    public void pause() { if (state == State.RUNNING) state = State.PAUSED; }

    public void resume() { if (state == State.PAUSED) state = State.RUNNING; }

    /** ปุ่ม Start Wave / ข้ามเวลารอ */
    public boolean skipWait() { return state == State.RUNNING && waves.startNextWave(); }

    /** วางป้อมพื้นฐานที่จุดวางป้อม คืน false ถ้าจุดไม่ว่าง เงินไม่พอ หรือ index ผิด */
    public boolean placeBasicAt(int spotIndex) {
        return placeAt(spotIndex, null);
    }

    /** ซื้อและวางป้อมตามธีมที่จุดวางป้อม (type = null คือป้อมพื้นฐาน) จ่ายเต็มราคาป้อมนั้น */
    public boolean placeAt(int spotIndex, ElementType type) {
        if (state != State.RUNNING && state != State.PAUSED) return false;
        if (spotIndex < 0 || spotIndex >= map.getSpotCount() || towerAtSpot(spotIndex) != null) return false;
        int[] s = map.getSpot(spotIndex);
        double x = centerX(s[0]);
        double y = centerY(s[1]);
        return world.placeTower(type == null ? new BasicTower(x, y) : TowerFactory.create(type, x, y));
    }

    public boolean evolve(Tower tower, ElementType target) { return world.evolveTower(tower, target); }

    public boolean sell(Tower tower) { return world.sellTower(tower); }

    /** ป้อมที่ตั้งอยู่ที่จุดนี้ หรือ null */
    public Tower towerAtSpot(int spotIndex) {
        int[] s = map.getSpot(spotIndex);
        for (Tower t : world.getTowers()) {
            if (t.getX() == centerX(s[0]) && t.getY() == centerY(s[1])) return t;
        }
        return null;
    }

    private static double centerX(int col) { return col * GameConstants.TILE + GameConstants.TILE / 2.0; }
    private static double centerY(int row) { return row * GameConstants.TILE + GameConstants.TILE / 2.0; }

    // ------------------------------------------------------------ ข้อมูลให้ UI

    public Stage getStage() { return stage; }
    public StageMap getMap() { return map; }
    public GameWorld getWorld() { return world; }
    public WaveManager getWaves() { return waves; }
    public Player getPlayer() { return world.getPlayer(); }
    public State getState() { return state; }
    public int getBasicTowerPrice() { return TowerCatalog.BASIC.price(); }
}
