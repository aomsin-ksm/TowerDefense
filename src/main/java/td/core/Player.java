package td.core;

/** เงินและหัวใจของผู้เล่น (ส่วนบน HUD ของหน้าเกม) */
public class Player {

    private int coins;
    private int lives;
    private final int maxLives;

    public Player(int coins, int lives) {
        this.coins = coins;
        this.lives = lives;
        this.maxLives = lives;
    }

    public boolean canAfford(int cost) { return coins >= cost; }

    /** หักเงิน คืน false ถ้าเงินไม่พอ (ไม่หักอะไรเลย) */
    public boolean spend(int cost) {
        if (cost < 0 || !canAfford(cost)) return false;
        coins -= cost;
        return true;
    }

    public void earn(int amount) {
        if (amount > 0) coins += amount;
    }

    public void loseLives(int amount) {
        if (amount > 0) lives = Math.max(0, lives - amount);
    }

    public boolean isDefeated() { return lives <= 0; }

    public int getCoins() { return coins; }
    public int getLives() { return lives; }
    public int getMaxLives() { return maxLives; }
}
