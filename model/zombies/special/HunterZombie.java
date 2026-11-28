package Ap.Sut.model.zombies.special;

import Ap.Sut.model.zombies.Zombie;

public class HunterZombie extends Zombie {
    private int throwTimer = 0;
    private static final int THROW_INTERVAL = 30; // هر ۳ ثانیه

    public HunterZombie() {
        super("Hunter", 100, 0.12, 10, 500);
    }

    @Override
    public void onSpawn() {
        System.out.println("❄️ Hunter Zombie spawned! It throws ice!");
    }

    @Override
    public void onTick() {
        throwTimer++;
        if (throwTimer >= THROW_INTERVAL) {
            throwTimer = 0;
            System.out.println("🧊 Hunter threw ice at lane " + lane + "! Plant freeze level increased.");
            // در Game باید سطح یخ‌زدگی نزدیک‌ترین گیاه را +1 کند
        }
    }

    @Override
    public void onAttack() {
        // Hunter حمله نمی‌کند، یخ پرت می‌کند
    }

    @Override
    public void onDeath() {
        System.out.println("💀 Hunter Zombie died!");
    }
}
