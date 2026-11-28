package Ap.Sut.model.minigames.WallnutBowling;

import Ap.Sut.model.minigames.MiniGame;
import Ap.Sut.model.zombies.Zombie;
import Ap.Sut.model.zombies.ZombieFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class BowlingGame extends MiniGame {

    private List<BowlingNut> bowlingNuts;
    private List<Zombie> zombies;
    private List<String> availableNuts;
    private Random random;
    private int rows;
    private int playArea;
    private boolean isGameOver;
    private boolean isWin;
    private int score;

    public BowlingGame() {
        super("Wallnut Bowling", 3);
        this.bowlingNuts = new ArrayList<>();
        this.zombies = new ArrayList<>();
        this.availableNuts = new ArrayList<>();
        this.random = new Random();
        this.rows = 5;
        this.playArea = 9;
        this.isGameOver = false;
        this.isWin = false;
        this.score = 0;
        initializeNuts();
    }

    private void initializeNuts() {
        availableNuts.add("BowlingNut");
        availableNuts.add("BowlingNut");
        availableNuts.add("ExplodeONut");
        availableNuts.add("BowlingNut");
        availableNuts.add("GiantNut");
    }

    public void spawnZombies(int count) {
        for (int i = 0; i < count; i++) {
            Zombie zombie = ZombieFactory.createZombie("BasicZombie");
            if (zombie != null) {
                int lane = random.nextInt(rows);
                zombie.setPosition(8 + random.nextDouble(), lane);
                zombies.add(zombie);
                System.out.println("Zombie spawned at lane " + lane);
            }
        }
    }

    public void rollNut(String nutType, int lane) {
        if (lane < 0 || lane >= rows) {
            System.out.println("Invalid lane!");
            return;
        }

        if (!availableNuts.contains(nutType)) {
            System.out.println("No " + nutType + " available!");
            return;
        }

        availableNuts.remove(nutType);
        BowlingNut nut = createNut(nutType);
        nut.setLane(lane);
        bowlingNuts.add(nut);
        System.out.println("Rolled " + nutType + " in lane " + lane + "!");
    }

    private BowlingNut createNut(String type) {
        return switch (type) {
            case "BowlingNut" -> new BowlingNut();
            case "ExplodeONut" -> new ExplodeONut();
            case "GiantNut" -> new GiantNut();
            default -> new BowlingNut();
        };
    }

    public void update() {
        for (BowlingNut nut : bowlingNuts) {
            if (!nut.isUsed()) {
                nut.move();
                for (Zombie zombie : zombies) {
                    if (zombie.isAlive() && Math.abs(zombie.getPositionX() - nut.getX()) < 0.5
                            && zombie.getLane() == nut.getLane()) {
                        nut.hitZombie();
                        zombie.takeDamage(nut.getDamage());
                        score += 10;
                        System.out.println("Hit zombie! Score: " + score);
                    }
                }
            }
        }

        bowlingNuts.removeIf(BowlingNut::isUsed);
        zombies.removeIf(z -> !z.isAlive());

        if (zombies.stream().allMatch(z -> !z.isAlive()) && !zombies.isEmpty()) {
            isWin = true;
            isGameOver = true;
            System.out.println("All zombies defeated! You win!");
        }

        for (Zombie zombie : zombies) {
            if (zombie.isAlive() && zombie.getPositionX() <= 0) {
                isGameOver = true;
                System.out.println("Zombie reached the end! Game Over!");
            }
        }
    }

    public void addNut(String type) {
        availableNuts.add(type);
    }

    // ========== متدهای جدید برای پشتیبانی از دستورات ==========
    public void handleCommand(String input) {
        String[] parts = input.trim().split("\\s+");
        if (parts.length == 0) return;
        String command = parts[0].toLowerCase();

        switch (command) {
            case "roll":
                if (parts.length >= 3) {
                    String nutType = parts[1];
                    int lane;
                    try {
                        lane = Integer.parseInt(parts[2]);
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid lane number.");
                        return;
                    }
                    rollNut(nutType, lane);
                } else {
                    System.out.println("Usage: roll <nut_type> <lane>");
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
                System.out.println("Unknown command. Available: roll, status, advance");
        }
    }

    public void advanceTime(int ticks) {
        for (int t = 0; t < ticks; t++) {
            update();
            if (isGameOver) break;
        }
    }

    public boolean isGameOver() {
        return isGameOver;
    }

    public boolean isWin() {
        return isWin;
    }
    // =====================================================

    @Override
    public void start() {
        System.out.println("Wallnut Bowling started!");
        System.out.println("Available nuts: " + availableNuts);
        spawnZombies(5);
        System.out.println("Use: roll <nut_type> <lane> | status | advance time -t <ticks>");
    }

    @Override
    public String getStatus() {
        return "Bowling - Level " + currentLevel + "/" + maxLevel +
                " | Score: " + score +
                " | Zombies: " + zombies.size() +
                " | Nuts: " + bowlingNuts.size();
    }
}
