package Ap.Sut.model.zombies.special;

import Ap.Sut.model.zombies.Zombie;

public class ImpDragonZombie extends Zombie {

    public ImpDragonZombie() {
        super("ImpDragon", 190, 0.185, 100, 150); // Hitpoints, Speed, Damage, WaveCost
        this.pamPath = "768/FULL/ZOMBIE/ZOMBIE_DARK_IMP_DRAGON/ZOMBIE_DARK_IMP_DRAGON.PAM";
        this.walkAnimName = "walk";
        this.eatAnimName = "eat";
        this.dieAnimName = "die";
        addDeathAnimation("die");
        addDeathAnimation("particles");
    }

    @Override
    public void onSpawn() {
        System.out.println("🐉 ImpDragon Zombie spawned!");
    }

    @Override
    public void onTick() {
        // رفتار خاصی ندارد
    }

    @Override
    public void onAttack() {
        // خوردن گیاه
    }

    @Override
    public void onDeath() {
        System.out.println("💀 ImpDragon Zombie died!");
    }
}