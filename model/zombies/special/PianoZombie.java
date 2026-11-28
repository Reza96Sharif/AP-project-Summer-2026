package Ap.Sut.model.zombies.special;

import Ap.Sut.model.zombies.Zombie;
import Ap.Sut.model.game.Game;

import java.util.Random;

public class PianoZombie extends Zombie {

    private int pianoTimer;
    private static final int PIANO_INTERVAL = 50; // ← از ۱۰۰ به ۵۰ کاهش دادم تا سریع‌تر ببینیم
    private Random random;
    private Game gameRef;

    public PianoZombie() {
        super("Piano", 840, 0.12, 100, 450);
        this.pianoTimer = 0;
        this.random = new Random();
        this.gameRef = null;
    }

    public void setGameRef(Game game) {
        this.gameRef = game;
        System.out.println("🎹 PianoZombie: GameRef set!"); // ← برای دیباگ
    }

    @Override
    public void onSpawn() {
        System.out.println("🎹 Pianist Zombie spawned with a piano!");
    }

    @Override
    public void onTick() {
        // ========== دیباگ: چاپ وضعیت هر تیک ==========
        if (!isAlive() || gameRef == null) {
            System.out.println("🎹 PianoZombie: onTick skipped (alive=" + isAlive() + ", gameRef=" + (gameRef != null) + ")");
            return;
        }

        pianoTimer++;
        if (pianoTimer >= PIANO_INTERVAL) {
            pianoTimer = 0;
            shuffleZombies();
        }
    }

    private void shuffleZombies() {
        int currentLane = getLane();
        int targetLane = currentLane + (random.nextBoolean() ? 1 : -1);
        if (targetLane < 0) targetLane = 1;
        if (targetLane >= 5) targetLane = 3;

        System.out.println("🎹 Piano played! Moving zombies from lane " + currentLane + " to lane " + targetLane);

        for (Zombie zombie : gameRef.getActiveZombies()) {
            if (zombie == this || !zombie.isAlive()) continue;
            if (zombie.getLane() == currentLane) {
                zombie.setPosition(zombie.getPositionX(), targetLane);
                System.out.println("🔄 Moved " + zombie.getName() + " to lane " + targetLane);
            }
        }
    }

    @Override
    public void onAttack() {
        System.out.println("🎹 Pianist Zombie attacked a plant!");
    }

    @Override
    public void onDeath() {
        System.out.println("💀 Pianist Zombie died!");
    }
}
