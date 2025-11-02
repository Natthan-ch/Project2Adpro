package se233.project2.model;

import se233.project2.utils.Constants;

/**
 * Minion enemy that appears before boss fights
 */
public class Minion extends Character {
    private MinionType type;
    private double moveSpeed;
    private int attackCooldown;
    private int currentCooldown;
    private double targetX;
    private int scoreValue;
    private MinionState state;

    public enum MinionType {
        SOLDIER,    // Ground enemy that walks
        FLYER,      // Flying enemy
        TURRET      // Stationary shooting enemy
    }

    public enum MinionState {
        SPAWNING,
        MOVING,
        ATTACKING,
        DEAD
    }

    public Minion(double x, double y, MinionType type) {
        super(x, y, 30, 30, 1); // Minions die in one hit
        this.type = type;
        this.state = MinionState.SPAWNING;
        this.currentCooldown = 0;
        this.scoreValue = 50;

        // Set properties based on type
        switch (type) {
            case SOLDIER:
                this.moveSpeed = 2.0;
                this.attackCooldown = 250; // 1.5 seconds
                this.width = 50;
                this.height = 50;
                break;

            case FLYER:
                this.moveSpeed = 3.0;
                this.attackCooldown = 250; // 1 second
                this.width = 30;
                this.height = 30;
                this.y = 150 + Math.random() * 200; // Flies at medium height
                break;

            case TURRET:
                this.moveSpeed = 0;
                this.attackCooldown = 250; // 0.75 seconds
                this.width = 35;
                this.height = 35;
                break;
        }

        this.targetX = 200 + Math.random() * 400; // Move to random position
        this.spriteSheet = "minion_" + type.name().toLowerCase() + ".png";
    }

    @Override
    public void update() {
        if (!alive) {
            state = MinionState.DEAD;
            return;
        }

        // Update cooldown
        if (currentCooldown > 0) {
            currentCooldown--;
        }

        // Update based on type
        switch (type) {
            case SOLDIER:
                updateSoldier();
                break;
            case FLYER:
                updateFlyer();
                break;
            case TURRET:
                updateTurret();
                break;
        }

        // Apply movement
        x += velocityX;
        y += velocityY;

        // Keep on screen
        if (x < 0) x = 0;
        if (x > Constants.SCREEN_WIDTH - width) x = Constants.SCREEN_WIDTH - width;
    }

    /**
     * Update soldier minion (walks on ground)
     */
    private void updateSoldier() {
        // Move on ground
        if (y < Constants.GROUND_Y) {
            velocityY = 2; // Fall to ground
        } else {
            y = Constants.GROUND_Y;
            velocityY = 0;
        }

        // Move towards target position
        if (state == MinionState.SPAWNING) {
            if (Math.abs(x - targetX) > 5) {
                velocityX = x < targetX ? moveSpeed : -moveSpeed;
                state = MinionState.MOVING;
            } else {
                velocityX = 0;
                state = MinionState.ATTACKING;
            }
        } else if (state == MinionState.MOVING) {
            if (Math.abs(x - targetX) < 5) {
                velocityX = 0;
                state = MinionState.ATTACKING;
            }
        } else {
            velocityX = 0;
        }
    }

    /**
     * Update flyer minion (moves in air)
     */
    private void updateFlyer() {
        // Sine wave movement
        double time = System.currentTimeMillis() / 1000.0;
        velocityY = Math.sin(time * 2) * 1.0;

        // Move left slowly
        velocityX = -1.5;

        state = MinionState.ATTACKING;
    }

    /**
     * Update turret minion (stationary)
     */
    private void updateTurret() {
        // Stay on ground
        if (y < Constants.GROUND_Y - height) {
            velocityY = 2;
        } else {
            y = Constants.GROUND_Y - height;
            velocityY = 0;
        }

        velocityX = 0;
        state = MinionState.ATTACKING;
    }

    /**
     * Attack - return bullet if ready
     */
    public Bullet attack(Player player) {
        if (currentCooldown > 0 || state != MinionState.ATTACKING) {
            return null;
        }

        currentCooldown = attackCooldown;

        // Calculate direction to player
        double dx = player.getCenterX() - getCenterX();
        double dy = player.getCenterY() - getCenterY();
        double distance = Math.sqrt(dx * dx + dy * dy);

        if (distance > 0) {
            dx /= distance;
            dy /= distance;
        }

        double bulletSpeed = 3.0;

        return new Bullet(
                getCenterX(),
                getCenterY(),
                dx * bulletSpeed,
                dy * bulletSpeed,
                false
        );
    }

    /**
     * Check if minion should be removed (off screen or dead)
     */
    public boolean shouldRemove() {
        return !alive || x < -100 || x > Constants.SCREEN_WIDTH + 100;
    }

    // Getters
    public MinionType getType() { return type; }
    public MinionState getState() { return state; }
    public int getScoreValue() { return scoreValue; }
}
