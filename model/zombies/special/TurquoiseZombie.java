package Ap.Sut.model.zombies.special;

import Ap.Sut.model.zombies.Zombie;
import Ap.Sut.model.game.Game;
import Ap.Sut.model.game.SunManager;
import Ap.Sut.model.plants.Plant;

public class TurquoiseZombie extends Zombie {

    private int stealTimer;
    private int laserTimer;
    private boolean isStealing;
    private int stolenSun;
    private Game gameRef;

    private static final int STEAL_INTERVAL = 10;  // هر ۱ ثانیه
    private static final int LASER_DELAY = 50;     // ۵ ثانیه
    private static final int STEAL_RANGE = 4;      // شعاع ۴ خانه
    private static final int SUN_PER_STEAL = 25;

    public TurquoiseZombie() {
        super("Turquoise", 250, 0.185, 100, 500);
        this.stealTimer = 0;
        this.laserTimer = 0;
        this.isStealing = false;
        this.stolenSun = 0;
        this.gameRef = null;
    }

    public void setGameRef(Game game) {
        this.gameRef = game;
    }

    @Override
    public void onSpawn() {
        System.out.println("🔮 Turquoise Zombie spawned!");
    }

    @Override
    public void onTick() {
        if (!isAlive() || gameRef == null) return;

        int lane = getLane();
        double posX = getPositionX();

        // ========== چک کردن وجود گیاه در شعاع ۴ خانه ==========
        boolean plantInRange = false;
        for (Plant plant : gameRef.getPlants()) {
            if (!plant.isAlive()) continue;
            if (plant.getY() != lane) continue;
            double dist = posX - plant.getX();
            if (dist > 0 && dist <= STEAL_RANGE) {
                plantInRange = true;
                break;
            }
        }

        if (plantInRange) {
            // ========== شروع دزدی ==========
            if (!isStealing) {
                isStealing = true;
                stealTimer = 0;
                laserTimer = 0;
                System.out.println("🔮 Turquoise Zombie is stealing sun!");
            }

            stealTimer++;
            if (stealTimer >= STEAL_INTERVAL) {
                stealTimer = 0;
                // دزدیدن خورشید از بازیکن
                if (gameRef.getSunManager().getCurrentSun() >= SUN_PER_STEAL) {
                    gameRef.getSunManager().spendSun(SUN_PER_STEAL);
                    stolenSun += SUN_PER_STEAL;
                    System.out.println("☀️ Turquoise Zombie stole " + SUN_PER_STEAL + " sun! (Total stolen: " + stolenSun + ")");
                } else {
                    // اگر خورشید کافی نبود، هرچی هست می‌دزدد
                    int remaining = gameRef.getSunManager().getCurrentSun();
                    if (remaining > 0) {
                        gameRef.getSunManager().spendSun(remaining);
                        stolenSun += remaining;
                        System.out.println("☀️ Turquoise Zombie stole " + remaining + " sun! (Total stolen: " + stolenSun + ")");
                    }
                }
            }

            // ========== شمارش برای لیزر ==========
            laserTimer++;
            if (laserTimer >= LASER_DELAY) {
                fireLaser();
                // بعد از لیزر، دزدی متوقف می‌شود
                isStealing = false;
                stealTimer = 0;
                laserTimer = 0;
            }

        } else {
            // اگر گیاهی در شعاع نبود، دزدی متوقف می‌شود
            isStealing = false;
            stealTimer = 0;
            laserTimer = 0;
        }
    }

    private void fireLaser() {
        System.out.println("🔫 Turquoise Zombie fired a laser! Destroyed plants in 4 tiles!");

        int lane = getLane();
        double posX = getPositionX();
        int startX = (int) Math.floor(posX) - 1;

        // نابودی گیاهان در ۴ خانه جلویی
        for (int i = 0; i < 4; i++) {
            int x = startX - i;
            if (x < 0) break;
            Plant plant = gameRef.getGrid()[lane][x].getPlant();
            if (plant != null && plant.isAlive()) {
                plant.takeDamage(9999);
                System.out.println("💥 Laser destroyed " + plant.getName() + " at (" + x + ", " + lane + ")!");
                gameRef.getGrid()[lane][x].setPlant(null);
            }
        }
    }

    @Override
    public void onAttack() {
        // Turquoise معمولاً حمله نمی‌کند، فقط دزدی و لیزر
    }

    @Override
    public void onDeath() {
        // ========== ریختن نصف خورشیدهای دزدیده‌شده ==========
        if (stolenSun > 0 && gameRef != null) {
            int dropped = stolenSun / 2;
            gameRef.getSunManager().addSun(dropped);
            System.out.println("💀 Turquoise Zombie died! Dropped " + dropped + " sun!");
        } else {
            System.out.println("💀 Turquoise Zombie died! Dropped 0 sun!");
        }
    }
}
