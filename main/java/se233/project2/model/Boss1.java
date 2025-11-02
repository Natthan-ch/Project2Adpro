package se233.project2.model;

import se233.project2.utils.Constants;

/**
 * Boss 1 - Defense Wall
 * A stationary wall with multiple turrets that shoot in patterns
 */
public class Boss1 extends Boss {
    private static final int MAX_HEALTH = 50;
    private static final int HIT_SCORE = 10;
    private static final int DEFEAT_SCORE = 500;

    // 🔺 ปรับขนาดให้ใหญ่ขึ้น
    private static final double BOSS_WIDTH = 200;
    private static final double BOSS_HEIGHT = 250;

    private int patternIndex;
    private int shotsFired;

    public Boss1() {
        super(
                Constants.SCREEN_WIDTH - BOSS_WIDTH,        // 🟢 ให้อยู่ชิดขวาสุดของจอ
                Constants.GROUND_Y - BOSS_HEIGHT + 80,     // 🔻 ลดลงมา 50 พิกเซลจากเดิม
                BOSS_WIDTH,
                BOSS_HEIGHT,
                MAX_HEALTH,
                HIT_SCORE,
                DEFEAT_SCORE
        );

        this.spriteSheet = "boss1_defense_wall.png";
        this.attackCooldown = 100; // Attack every 0.75 seconds
        this.patternIndex = 0;
        this.shotsFired = 0;
    }

    @Override
    public String getBossName() {
        return "Defense Wall";
    }

    @Override
    protected void updateBehavior() {
        velocityX = 0;
        velocityY = 0;

        // ปรับความเร็วการยิงตาม phase
        switch (phase) {
            case 1 -> attackCooldown = 150;
            case 2 -> attackCooldown = 100;
            case 3 -> {
                attackCooldown = 80;
                if (health < 20) attackCooldown = 100;
            }
        }

        if (state == BossState.HURT) {
            state = BossState.ATTACKING;
        }
    }

    @Override
    public Bullet attack() {
        if (!canAttack()) return null;

        resetCooldown();
        state = BossState.ATTACKING;
        Bullet bullet = null;

        switch (phase) {
            case 1 -> bullet = createBullet(x, y + height / 2, -6, 0); // ยิงตรงเดียว

            case 2 -> { // ยิงสามทิศทาง
                double angleOffset = (shotsFired % 3 - 1) * 15; // -15°, 0°, 15°
                double angle = Math.toRadians(180 + angleOffset);
                bullet = createBullet(
                        x,
                        y + height / 2,
                        Math.cos(angle) * 6,
                        Math.sin(angle) * 6
                );
                shotsFired++;
            }

            case 3 -> { // ยิงแบบ wave
                double waveAngle = Math.toRadians(180 + Math.sin(shotsFired * 0.5) * 30);
                bullet = createBullet(
                        x,
                        y + height / 2,
                        Math.cos(waveAngle) * 7,
                        Math.sin(waveAngle) * 7
                );
                shotsFired++;
            }
        }

        return bullet;
    }

    private Bullet createBullet(double startX, double startY, double vx, double vy) {
        Bullet bullet = new Bullet(startX, startY, vx, vy, false);
        bullet.setDamage(1);
        return bullet;
    }
}
