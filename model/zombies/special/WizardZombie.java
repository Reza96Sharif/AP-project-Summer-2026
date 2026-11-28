package Ap.Sut.model.zombies.special;

import Ap.Sut.model.zombies.Zombie;

public class WizardZombie extends Zombie {
    private int transformTimer = 0;
    private static final int TRANSFORM_INTERVAL = 60; // هر ۶ ثانیه

    public WizardZombie() {
        super("Wizard", 100, 0.12, 10, 800);
    }

    @Override
    public void onSpawn() {
        System.out.println("🧙 Wizard Zombie spawned! It will turn plants into sheep!");
    }

    @Override
    public void onTick() {
        transformTimer++;
        if (transformTimer >= TRANSFORM_INTERVAL) {
            transformTimer = 0;
            System.out.println("🐑 Wizard turned a plant into a sheep at lane " + lane + "!");
            // در Game باید نزدیک‌ترین گیاه این لاین را غیرفعال کند
        }
    }

    @Override
    public void onAttack() {
        // جادوگر حمله نمی‌کند، بلکه تبدیل می‌کند
    }

    @Override
    public void onDeath() {
        System.out.println("💀 Wizard Zombie died! Plants return to normal!");
    }
}
