package se233.project2.model;

import se233.project2.utils.Constants;

import java.util.ArrayList;
import java.util.List;

/**
 * Player character class
 */
public class Player extends Character {
    private static final double MOVE_SPEED = 5.0;
    private static final double JUMP_FORCE = -15.0;
    private static final double GRAVITY = 0.8;
    private static final double GROUND_Y = Constants.GROUND_Y;

    private boolean jumping;
    private boolean prone;
    private boolean facingRight;
    private boolean moving; // ✅ เพิ่มตัวแปรใหม่

    private Weapon weapon;
    private double spawnX;
    private double spawnY;

    public Player(double x, double y) {
        super(x, y, 40, 50, 1); // Player dies in one hit
        this.spawnX = x;
        this.spawnY = y;
        this.jumping = false;
        this.prone = false;
        this.facingRight = true;
        this.moving = false; // ✅ เริ่มต้นนิ่ง
        this.weapon = new Weapon();
        this.spriteSheet = "player_sprite.png";
    }

    @Override
    public void update() {
        // Apply gravity
        velocityY += GRAVITY;
        y += velocityY;

        // Check if player has landed on the ground
        if (y >= GROUND_Y) {
            y = GROUND_Y;
            velocityY = 0;
            jumping = false;
        } else {
            jumping = true;
        }

        // Clamp horizontal position to screen bounds
        if (x < 0) x = 0;
        if (x > Constants.SCREEN_WIDTH - width) x = Constants.SCREEN_WIDTH - width;

        // Update height based on prone state
        height = prone ? 25 : 50;
    }

    // ========================================
    // การเคลื่อนไหว
    // ========================================

    /** Move player left */
    public void moveLeft() {
        x -= MOVE_SPEED;
        facingRight = false;
        moving = true; // ✅ ตอนนี้ถือว่ากำลังเดิน
    }

    /** Move player right */
    public void moveRight() {
        x += MOVE_SPEED;
        facingRight = true;
        moving = true; // ✅ ตอนนี้ถือว่ากำลังเดิน
    }

    /** Stop moving */
    public void stopMoving() {
        moving = false; // ✅ หยุดเดิน
    }

    /** Make player jump */
    public void jump() {
        if (!jumping && !prone) {
            velocityY = JUMP_FORCE;
            jumping = true;
        }
    }

    // ========================================
    // การยิง
    // ========================================
    public Bullet shoot(List<Minion> minions, Boss boss) {
        double bulletX = x + width / 2;
        double bulletY = prone ? y + height / 2 : y + height / 3;

        Character target = null;
        double minDistance = Double.MAX_VALUE;

        // หา Minion ใกล้ที่สุด
        for (Minion m : minions) {
            if (!m.isAlive()) continue;
            double dx = m.getCenterX() - bulletX;
            double dy = m.getCenterY() - bulletY;
            double dist = Math.sqrt(dx*dx + dy*dy);
            if (dist < minDistance) {
                minDistance = dist;
                target = m;
            }
        }

        // ตรวจ Boss
        if (boss != null && boss.isAlive()) {
            double dx = boss.getCenterX() - bulletX;
            double dy = boss.getCenterY() - bulletY;
            double dist = Math.sqrt(dx*dx + dy*dy);
            if (dist < minDistance) {
                minDistance = dist;
                target = boss;
            }
        }

        double vx = 0;
        double vy = 0;
        double speed = 10.0;

        if (target != null) {
            // ยิงไปยังเป้าหมายใกล้ที่สุด
            double dx = target.getCenterX() - bulletX;
            double dy = target.getCenterY() - bulletY;
            double distance = Math.sqrt(dx*dx + dy*dy);
            if (distance > 0) {
                dx /= distance;
                dy /= distance;
            }
            vx = dx * speed;
            vy = dy * speed;
        } else {
            // ยิงตรงถ้าไม่มีเป้าหมาย
            vx = facingRight ? speed : -speed;
            vy = 0;
        }

        Bullet bullet = new Bullet(bulletX, bulletY, vx, vy, true);
        bullet.setDamage(3);
        return bullet;
    }


    // ========================================
    // การรีเซ็ต / อาวุธ
    // ========================================

    public void respawn() {
        x = spawnX;
        y = spawnY;
        velocityX = 0;
        velocityY = 0;
        alive = true;
        health = maxHealth;
        jumping = false;
        prone = false;
        moving = false; // ✅ reset ให้หยุดเดิน
    }

    public void upgradeToSpreadShot() {
        weapon.setWeaponType(Weapon.WeaponType.SPREAD);
    }

    public void upgradeToLaser() {
        weapon.setWeaponType(Weapon.WeaponType.LASER);
    }

    public void resetWeapon() {
        weapon.setWeaponType(Weapon.WeaponType.NORMAL);
    }

    // ========================================
    // Getters & Setters
    // ========================================

    public boolean isJumping() { return jumping; }
    public void setJumping(boolean jumping) { this.jumping = jumping; }

    public boolean isProne() { return prone; }
    public void setProne(boolean prone) { this.prone = prone; }

    public boolean isFacingRight() { return facingRight; }
    public void setFacingRight(boolean facingRight) { this.facingRight = facingRight; }

    public boolean isMoving() { return moving; } // ✅ สำหรับ GameView เรียกใช้
    public void setMoving(boolean moving) { this.moving = moving; }

    public Weapon getWeapon() { return weapon; }

    public List<Bullet> specialShoot(List<Minion> minions, Boss boss) {
        List<Bullet> bullets = new ArrayList<>();

        // จุดเริ่มยิง
        double bulletX = x + width / 2;
        double bulletY = prone ? y + height / 2 : y + height / 3;

        double speed = 10.0;
        double[] angles = {-15, 0, 15}; // spread angles

        for (double angle : angles) {
            double rad = Math.toRadians(angle);
            double vx = speed * Math.cos(rad) * (facingRight ? 1 : -1);
            double vy = speed * Math.sin(rad);
            Bullet bullet = new Bullet(bulletX, bulletY, vx, vy, true);
            bullet.setDamage(3);
            bullets.add(bullet);
        }

        return bullets;
    }

}