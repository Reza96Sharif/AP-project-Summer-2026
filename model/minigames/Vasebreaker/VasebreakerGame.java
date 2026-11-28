package Ap.Sut.model.minigames.Vasebreaker;

import Ap.Sut.model.minigames.MiniGame;
import Ap.Sut.model.plants.Plant;
import Ap.Sut.model.plants.PlantFactory;
import Ap.Sut.model.zombies.Zombie;
import Ap.Sut.model.zombies.ZombieFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class VasebreakerGame extends MiniGame {

    private Vase[][] grid;
    private List<Plant> availablePlants;
    private List<Zombie> activeZombies;
    private Random random;
    private int rows;
    private int cols;
    private boolean isGameOver;
    private boolean isWin;

    public VasebreakerGame() {
        super("Vasebreaker", 3);
        this.rows = 4;
        this.cols = 5;
        this.grid = new Vase[rows][cols];
        this.availablePlants = new ArrayList<>();
        this.activeZombies = new ArrayList<>();
        this.random = new Random();
        this.isGameOver = false;
        this.isWin = false;
        initializeGrid();
    }

    private void initializeGrid() {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                VaseType type = selectRandomVaseType();
                grid[r][c] = new Vase(r, c, type);
            }
        }
    }

    private VaseType selectRandomVaseType() {
        int roll = random.nextInt(100);
        if (roll < 60) {
            return VaseType.EMPTY;
        } else if (roll < 85) {
            return VaseType.ZOMBIE;
        } else if (roll < 95) {
            return VaseType.SEED;
        } else {
            return roll < 98 ? VaseType.PLANT_VASE : VaseType.GIANT_VASE;
        }
    }

    public void smashVase(int x, int y) {
        if (isGameOver) return;

        Vase vase = grid[y][x];
        if (vase == null || vase.isSmashed()) {
            System.out.println("Vase already smashed!");
            return;
        }

        vase.smash();
        System.out.println("Smashed vase at (" + x + ", " + y + ")");

        switch (vase.getType()) {
            case EMPTY:
                System.out.println("It was empty!");
                break;

            case ZOMBIE:
                Zombie zombie = ZombieFactory.createZombie("BasicZombie");
                if (zombie != null) {
                    zombie.setPosition(x, y);
                    activeZombies.add(zombie);
                    System.out.println("A zombie appeared!");
                }
                break;

            case SEED:
                String[] plantTypes = {"Peashooter", "WallNut", "SnowPea"};
                String type = plantTypes[random.nextInt(plantTypes.length)];
                Plant plant = PlantFactory.createPlant(type);
                if (plant != null) {
                    availablePlants.add(plant);
                    System.out.println("Seed packet dropped: " + type);
                }
                break;

            case PLANT_VASE:
                Plant plantVase = PlantFactory.createPlant("Peashooter");
                if (plantVase != null) {
                    availablePlants.add(plantVase);
                    System.out.println("Plant vase! Guaranteed seed packet!");
                }
                break;

            case GIANT_VASE:
                Zombie giant = ZombieFactory.createZombie("Gargantuar");
                if (giant != null) {
                    giant.setPosition(x, y);
                    activeZombies.add(giant);
                    System.out.println("GIANT VASE! A Gargantuar appeared!");
                }
                break;
        }

        checkWinCondition();
    }

    public void plantSeed(String plantType, int x, int y) {
        Plant toRemove = null;
        for (Plant p : availablePlants) {
            if (p.getName().equals(plantType)) {
                toRemove = p;
                break;
            }
        }

        if (toRemove == null) {
            System.out.println("No seed packet for " + plantType);
            return;
        }

        availablePlants.remove(toRemove);
        Plant plant = PlantFactory.createPlant(plantType);
        if (plant != null) {
            plant.plant(x, y);
            System.out.println("Planted " + plantType + " at (" + x + ", " + y + ")");
        }
    }

    private void checkWinCondition() {
        boolean allSmashed = true;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (grid[r][c] != null && !grid[r][c].isSmashed()) {
                    allSmashed = false;
                    break;
                }
            }
        }

        if (allSmashed && activeZombies.stream().noneMatch(Zombie::isAlive)) {
            isWin = true;
            isGameOver = true;
            System.out.println("You cleared all vases! Victory!");
        }
    }

    public void updateZombies() {
        for (Zombie zombie : activeZombies) {
            if (zombie.isAlive()) {
                zombie.move();
                if (zombie.getPositionX() <= 0) {
                    isGameOver = true;
                    System.out.println("Zombie reached your brain! Game Over!");
                }
            }
        }
        activeZombies.removeIf(z -> !z.isAlive());
    }

    // ========== متدهای جدید برای پشتیبانی از دستورات ==========
    public void handleCommand(String input) {
        String[] parts = input.trim().split("\\s+");
        if (parts.length == 0) return;
        String command = parts[0].toLowerCase();

        switch (command) {
            case "smash":
                if (parts.length >= 3) {
                    try {
                        int x = Integer.parseInt(parts[1]);
                        int y = Integer.parseInt(parts[2]);
                        smashVase(x, y);
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid coordinates. Use: smash <x> <y>");
                    }
                } else {
                    System.out.println("Usage: smash <x> <y>");
                }
                break;
            case "plant":
                if (parts.length >= 4) {
                    String type = parts[1];
                    try {
                        int x = Integer.parseInt(parts[2]);
                        int y = Integer.parseInt(parts[3]);
                        plantSeed(type, x, y);
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid coordinates. Use: plant <type> <x> <y>");
                    }
                } else {
                    System.out.println("Usage: plant <type> <x> <y>");
                }
                break;
            case "status":
                System.out.println(getStatus());
                break;
            case "advance":
                if (parts.length >= 3 && parts[1].equals("time") && parts[2].equals("-t")) {
                    try {
                        int ticks = Integer.parseInt(parts[3]);
                        advanceTime(ticks);
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid ticks.");
                    }
                } else {
                    System.out.println("Usage: advance time -t <ticks>");
                }
                break;
            case "back":
                // handled by TravelLogMenu
                break;
            default:
                System.out.println("Unknown command. Available: smash, plant, status, advance");
        }
    }

    public void advanceTime(int ticks) {
        for (int t = 0; t < ticks; t++) {
            updateZombies();
            if (isGameOver) break;
        }
    }

    public boolean isGameOver() {
        return isGameOver;
    }

    public boolean isWin() {
        return isWin;
    }
    // ============================================================

    @Override
    public void start() {
        System.out.println("Vasebreaker started! Break all vases!");
        System.out.println("Use: smash <x> <y> | plant <type> <x> <y> | status | advance time -t <ticks>");
    }

    @Override
    public void update() {
        updateZombies();
    }

    @Override
    public String getStatus() {
        StringBuilder sb = new StringBuilder();
        sb.append("Vasebreaker - Level ").append(currentLevel).append("/").append(maxLevel).append("\n");
        sb.append("Available seed packets: ").append(availablePlants.size()).append("\n");
        sb.append("Active zombies: ").append(activeZombies.size()).append("\n");
        sb.append("Grid:\n");
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                Vase vase = grid[r][c];
                if (vase == null || vase.isSmashed()) {
                    sb.append("[ ]");
                } else {
                    sb.append("[?]");
                }
            }
            sb.append("\n");
        }
        return sb.toString();
    }
}
