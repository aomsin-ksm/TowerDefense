package td.effect;

import td.enemy.Enemy;

/** ชะลอความเร็ว เช่น 0.4 = ช้าลง 40% */
public class SlowEffect implements StatusEffect {

    public static final String NAME = "slow";

    private final double slowFraction;
    private double remaining;

    public SlowEffect(double slowFraction, double duration) {
        this.slowFraction = slowFraction;
        this.remaining = duration;
    }

    @Override public String getName() { return NAME; }
    @Override public void update(Enemy target, double dt) { remaining -= dt; }
    @Override public boolean isExpired() { return remaining <= 0; }

    @Override public void merge(StatusEffect incoming) {
        if (incoming instanceof SlowEffect other) {
            remaining = Math.max(remaining, other.remaining);   // ไม่ซ้อนกัน แค่ต่อเวลา
        }
    }

    @Override public double speedMultiplier() { return 1.0 - slowFraction; }
}
