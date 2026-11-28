package Ap.Sut.model.minigames.IZombie;

import Ap.Sut.model.minigames.MiniGame;
import Ap.Sut.model.plants.Plant;
import Ap.Sut.model.plants.PlantFactory;
import Ap.Sut.model.zombies.Zombie;
import Ap.Sut.model.zombies.ZombieFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class IZombieGame extends MiniGame {

    private List<Plant> plants;
    private List<Zombie> playerZombies;
    private List<IZombieBrain> brains;
    private int sunAmount;
    private Random random;
    private boolean isGameOver;
    private boolean isWin;
    private int rows;
    private int plantShootTimer;
    private static final int PLANT_SHOOT_INTERVAL = 5; // هر ۵ تیک یک بار

    public IZombieGame() {
        super("I, Zombie", 3);
        this.rows = 5;
        this.random = new Random();
        resetGame();
    }

    // ========== متد ریست کامل برای شروع بازی جدید ==========
    private void resetGame() {
        this.currentLevel = 1; // شروع از مرحله اول
        setupLevel();
    }

    // ========== متد آماده‌سازی هر مرحله ==========
    private void setupLevel() {
        this.plants = new ArrayList<>();
        this.playerZombies = new ArrayList<>();
        this.brains = new ArrayList<>();
        // هر مرحله که بالاتر میره، مقداری سان بیشتر برای سختیِ احتمالی میده
        this.sunAmount = 150 + ((currentLevel - 1) * 50);
        this.isGameOver = false;
        this.isWin = false;
        this.plantShootTimer = 0;
        initializePlants();
        initializeBrains();
    }

    private void initializePlants() {
        String[] plantTypes = {"Peashooter", "WallNut", "SnowPea"};
        // در مراحل بالاتر، گیاهان بیشتری کاشته میشن
        double plantChance = 0.4 + (currentLevel * 0.1);

        for (int r = 0; r < rows; r++) {
            // گیاهان معمولا در ستون‌های اول تا وسط قرار میگیرن (1 تا 4)
            for (int c = 1; c <= 4; c++) {
                if (random.nextDouble() < plantChance) {
                    String type = plantTypes[random.nextInt(plantTypes.length)];
                    Plant plant = PlantFactory.createPlant(type);
                    if (plant != null) {
                        plant.plant(c, r);
                        plants.add(plant);
                    }
                }
            }
        }
    }

    private void initializeBrains() {
        for (int r = 0; r < rows; r++) {
            brains.add(new IZombieBrain(r));
        }
    }

    // ========== منطق حمله‌ی گیاهان به زامبی‌ها ==========
    private void plantsAttack() {
        plantShootTimer++;
        if (plantShootTimer < PLANT_SHOOT_INTERVAL) return;
        plantShootTimer = 0;

        for (Plant plant : plants) {
            if (!plant.isAlive()) continue;

            Zombie target = null;
            double minDistance = Double.MAX_VALUE;
            for (Zombie zombie : playerZombies) {
                if (!zombie.isAlive()) continue;
                if (zombie.getLane() != plant.getY()) continue;

                double distance = zombie.getPositionX() - plant.getX();
                if (distance > 0 && distance < minDistance) {
                    minDistance = distance;
                    target = zombie;
                }
            }

            if (target != null) {
                int damage = plant.getDamage();
                target.takeDamage(damage);
                System.out.println("🎯 Plant " + plant.getName() + " shot " + target.getName() + " for " + damage + " damage.");
                if (!target.isAlive()) {
                    System.out.println("💀 Zombie " + target.getName() + " was killed by a plant.");
                }
            }
        }
    }

    // ========== منطق حمله‌ی زامبی‌ها به گیاهان ==========
    private void zombiesAttack() {
        for (Zombie zombie : playerZombies) {
            if (!zombie.isAlive()) continue;

            Plant target = null;
            for (Plant plant : plants) {
                if (!plant.isAlive()) continue;
                if (plant.getY() != zombie.getLane()) continue;

                // چک کردن فاصله با کمی انعطاف (0.6) تا باگ رد شدن پیش نیاد
                if (Math.abs(zombie.getPositionX() - plant.getX()) <= 0.6) {
                    target = plant;
                    break;
                }
            }

            if (target != null) {
                zombie.onAttack();
                target.takeDamage(zombie.getDamage());
                System.out.println("🧟 " + zombie.getName() + " attacked " + target.getName() + "!");
                if (!target.isAlive()) {
                    System.out.println("🥀 Plant " + target.getName() + " at (" + target.getX() + ", " + target.getY() + ") destroyed.");
                }
                continue; // تا زمانی که گیاه جلوشه، حرکت نمیکنه
            }

            // اگر جلویش گیاهی نباشد، حرکت می‌کند
            zombie.move();
        }
    }

    public void placeZombie(String type, int lane) {
        if (isGameOver) {
            System.out.println("❌ Game already finished. Start a new game.");
            return;
        }

        if (lane < 0 || lane >= rows) {
            System.out.println("❌ Invalid lane!");
            return;
        }

        Zombie zombie = ZombieFactory.createZombie(type);
        if (zombie == null) {
            System.out.println("❌ Invalid zombie type!");
            return;
        }

        int cost = zombie.getWaveCost();
        if (sunAmount < cost) {
            System.out.println("❌ Not enough sun! Need " + cost);
            return;
        }

        if (type.equals("SunProducer")) {
            System.out.println("❌ Cannot place SunProducer zombie!");
            return;
        }

        sunAmount -= cost;
        zombie.setPosition(8, lane);
        playerZombies.add(zombie);
        System.out.println("✅ Placed " + type + " in lane " + lane + " for " + cost + " sun. Remaining Sun: " + sunAmount);
    }

    public void update() {
        if (isGameOver) return;

        // 1. حمله‌ی گیاهان
        plantsAttack();

        // 2. حمله‌ی زامبی‌ها و حرکت
        zombiesAttack();

        // 3. بررسی رسیدن به مغزها (اصلاح شده)
        for (Zombie zombie : playerZombies) {
            if (zombie.isAlive() && zombie.getPositionX() <= 0) {
                IZombieBrain brain = brains.get(zombie.getLane());
                if (!brain.isEaten()) {
                    brain.eat();
                    System.out.println("🧠 Brain eaten in lane " + zombie.getLane() + "!");
                }
                // نکته کلیدی: وقتی زامبی مغز رو خورد، کارش تموم شده و باید حذف بشه تا بازی گیر نکنه!
                zombie.takeDamage(10000);
            }
        }

        // 4. پاک‌سازی قبل از چک کردن شرایط برد و باخت
        plants.removeIf(p -> !p.isAlive());
        playerZombies.removeIf(z -> !z.isAlive());

        // 5. بررسی شرط پیروزی (رفتن به مرحله بعد)
        boolean allBrainsEaten = brains.stream().allMatch(IZombieBrain::isEaten);
        if (allBrainsEaten) {
            System.out.println("🎉 All brains eaten in Level " + currentLevel + "!");
            nextLevel();
            return;
        }

        // 6. بررسی شرط باخت
        if (sunAmount < 50) { // فرض بر این است که ارزان‌ترین زامبی حداقل ۵۰ سان نیاز دارد
            boolean hasActiveZombies = !playerZombies.isEmpty(); // چون زامبی‌های مرده رو بالا حذف کردیم
            if (!hasActiveZombies) {
                isGameOver = true;
                isWin = false;
                System.out.println("💀 No sun and no zombies left! You lose!");
                return;
            }
        }
    }

    // ========== متد رفتن به مرحله بعد ==========
    public void nextLevel() {
        if (currentLevel < maxLevel) {
            currentLevel++;
            System.out.println("🚀 Moving to Level " + currentLevel + "...");
            setupLevel(); // چیدن زمین جدید
        } else {
            isWin = true;
            isGameOver = true;
            System.out.println("🏆 Congratulations! You have completed all levels of I, Zombie!");
        }
    }

    // ========== متدهای پشتیبانی ==========
    public void handleCommand(String input) {
        if (isGameOver) {
            System.out.println("Game already finished. Start a new game with 'start'.");
            return;
        }

        String[] parts = input.trim().split("\\s+");
        if (parts.length == 0) return;
        String command = parts[0].toLowerCase();

        switch (command) {
            case "place":
                if (parts.length >= 3) {
                    String type = parts[1];
                    int lane;
                    try {
                        lane = Integer.parseInt(parts[2]);
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid lane number.");
                        return;
                    }
                    placeZombie(type, lane);
                } else {
                    System.out.println("Usage: place <type> <lane>");
                }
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

            case "status":
                System.out.println(getStatus());
                break;

            case "cheat":
                if (parts.length >= 3 && parts[1].equals("add") && parts[2].equals("sun")) {
                    try {
                        int amount = Integer.parseInt(parts[3]);
                        sunAmount += amount;
                        System.out.println("☀️ Cheat: Added " + amount + " sun. Total: " + sunAmount);
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid amount.");
                    }
                } else {
                    System.out.println("Usage: cheat add sun <amount>");
                }
                break;

            case "back":
                break;

            default:
                System.out.println("Unknown command. Available: place, advance, status, cheat");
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

    @Override
    public void start() {
        resetGame();
        System.out.println("🧠 I, Zombie started!");
        System.out.println("Place zombies to eat the brains!");
        System.out.println("Commands: place <type> <lane> | advance time -t <ticks> | status | cheat add sun <amount>");
    }

    @Override
    public String getStatus() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== I, Zombie - Level ").append(currentLevel).append("/").append(maxLevel).append(" ===\n");
        sb.append("☀️ Sun: ").append(sunAmount).append("\n");
        sb.append("🌱 Plants alive: ").append(plants.size()).append("\n");
        sb.append("🧟 Zombies alive: ").append(playerZombies.size()).append("\n");
        sb.append("🧠 Brains eaten: ").append(brains.stream().filter(IZombieBrain::isEaten).count()).append("/").append(rows);
        return sb.toString();
    }
}
