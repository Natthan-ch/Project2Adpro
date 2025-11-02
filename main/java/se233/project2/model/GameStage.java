package se233.project2.model;

import se233.project2.utils.Constants;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a single boss fight stage
 */
public class GameStage {
    private int stageNumber;
    private String stageName;
    private Player player;
    private Boss currentBoss;
    private List<Minion> minions;
    private boolean initialized;
    private int stageWidth;
    private int stageHeight;
    private boolean minionsCleared;
    private int totalMinions;
    private int minionsDefeated;


    public GameStage(int stageNumber, String stageName) {
        this.stageNumber = stageNumber;
        this.stageName = stageName;
        this.initialized = false;
        this.minionsCleared = false;
        this.minions = new ArrayList<>();
        this.minionsDefeated = 0;

        // ใช้ขนาด stage ที่เหมาะสม = 3 เท่าของหน้าจอ
        this.stageWidth = Constants.SCREEN_WIDTH * 3; // 2400px
        this.stageHeight = Constants.SCREEN_HEIGHT;
    }

    /**
     * Initialize the stage (create player and boss)
     */
    public void initialize() {
        // Player spawn ทางซ้าย
        player = new Player(100, Constants.GROUND_Y);

        spawnMinions();
        // Boss spawn: ใกล้ๆ เพื่อทดสอบว่าเห็นบอสไหม
        int bossX = 600; // ห่างแค่ 500px เท่านั้น - เดินไปเห็นทันที!

        switch (stageNumber) {
            case 1:
                currentBoss = new Boss1();
                currentBoss.setX(bossX);
                currentBoss.setY(Constants.GROUND_Y - currentBoss.getHeight());
                break;
            case 2:
                currentBoss = new Boss2(player);
                currentBoss.setX(bossX);
                currentBoss.setY(Constants.GROUND_Y - currentBoss.getHeight());
                break;
            case 3:
                currentBoss = new Boss3();
                currentBoss.setX(bossX);
                currentBoss.setY(Constants.GROUND_Y - currentBoss.getHeight());
                break;
            default:
                currentBoss = new Boss1();
                currentBoss.setX(bossX);
                currentBoss.setY(Constants.GROUND_Y - currentBoss.getHeight());
        }

        initialized = true;

        // Debug log
        System.out.println("=== Stage " + stageNumber + " Initialized ===");
        System.out.println("Player X: " + player.getX() + ", Y: " + player.getY());
        System.out.println("Boss X: " + currentBoss.getX() + ", Y: " + currentBoss.getY());
        System.out.println("Boss Size: " + currentBoss.getWidth() + "x" + currentBoss.getHeight());
        System.out.println("Distance: " + (currentBoss.getX() - player.getX()) + "px");
        System.out.println("Stage Width: " + stageWidth);
        System.out.println("Ground Y: " + Constants.GROUND_Y);
    }

    /**
     * Spawn minions for this stage
     */
    private void spawnMinions() {
        minions.clear();

        switch (stageNumber) {
            case 1:
                // Stage 1: 3 soldiers, 2 flyers
                totalMinions = 2;
                spawnSoldier(800, Constants.GROUND_Y);
                spawnSoldier(700, Constants.GROUND_Y);
                spawnSoldier(500, Constants.GROUND_Y);
                spawnSoldier(900, Constants.GROUND_Y);
                break;

            case 2:
                // Stage 2: 2 turrets, 3 flyers, 2 soldiers
                totalMinions = 2;
                spawnSoldier(650, Constants.GROUND_Y);
                spawnSoldier(750, Constants.GROUND_Y);
                spawnSoldier(950, Constants.GROUND_Y);
                spawnSoldier(850, Constants.GROUND_Y);
                break;

            case 3:
                // Stage 3: 4 soldiers, 4 flyers, 2 turrets
                totalMinions = 2;
                spawnSoldier(550, Constants.GROUND_Y);
                spawnSoldier(650, Constants.GROUND_Y);
                spawnSoldier(850, Constants.GROUND_Y);
                spawnSoldier(950, Constants.GROUND_Y);
                break;

            default:
                // Default: simple wave
                totalMinions = 2;
                spawnSoldier(600, Constants.GROUND_Y);
                spawnSoldier(700, Constants.GROUND_Y);
                spawnFlyer(650, 200);
                spawnSoldier(800, Constants.GROUND_Y);
                spawnSoldier(900, Constants.GROUND_Y);
                spawnFlyer(650, 200);
        }
    }

    /**
     * Spawn a soldier minion
     */
    private void spawnSoldier(double x, double y) {
        minions.add(new Minion(x, y, Minion.MinionType.SOLDIER));
    }

    /**
     * Spawn a flyer minion
     */
    private void spawnFlyer(double x, double y) {
        minions.add(new Minion(x, y, Minion.MinionType.FLYER));
    }

    /**
     * Spawn a turret minion
     */
    private void spawnTurret(double x, double y) {
        minions.add(new Minion(x, y, Minion.MinionType.TURRET));
    }

    /**
     * Update stage - check if minions cleared and spawn boss
     */
    public void update() {
        // Check if all minions defeated
        if (!minionsCleared && minions.isEmpty()) {
            minionsCleared = true;
            spawnBoss();
        }
    }

    /**
     * Spawn the boss for this stage
     */
    private void spawnBoss() {
        switch (stageNumber) {
            case 1:
                currentBoss = new Boss1();
                break;
            case 2:
                currentBoss = new Boss2(player);
                break;
            case 3:
                currentBoss = new Boss3();
                break;
            default:
                currentBoss = new Boss1(); // Fallback
        }
    }

    /**
     * Remove a minion (when killed)
     */
    public void removeMinion(Minion minion) {
        minions.remove(minion);
        minionsDefeated++;
    }


    /**
     * Check if stage is completed (boss defeated)
     */
    public boolean isCompleted() {
        return minionsCleared && currentBoss != null && !currentBoss.isAlive();
    }

    /**
     * Check if minions are cleared
     */
    public boolean areMinionsCleared() {
        return minionsCleared;
    }

    // Getters
    public int getStageNumber() { return stageNumber; }
    public String getStageName() { return stageName; }
    public Player getPlayer() { return player; }
    public Boss getCurrentBoss() { return currentBoss; }
    public List<Minion> getMinions() { return minions; }
    public boolean isInitialized() { return initialized; }
    public int getStageWidth() { return stageWidth; }
    public int getStageHeight() { return stageHeight; }
    public int getMinionsDefeated() { return minionsDefeated; }
    public int getMinionsRemaining() { return minions.size(); }
}