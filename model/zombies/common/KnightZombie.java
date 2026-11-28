package Ap.Sut.model.zombies.common;

import Ap.Sut.model.zombies.Armor;
import Ap.Sut.model.zombies.ArmorType;
import Ap.Sut.model.zombies.Zombie;

public class KnightZombie extends Zombie {

    public KnightZombie() {
        super("Knight", 100, 0.4, 15, 250);
        addArmor(new Armor(ArmorType.CROWN, 1600));
        addArmor(new Armor(ArmorType.SHOULDER_ARMOR, 1600));
    }

    @Override
    public void onSpawn() {
        System.out.println("KnightZombie spawned with armor!");
    }

    @Override
    public void onTick() {
        // Moves slowly
    }

    @Override
    public void onAttack() {
        System.out.println("KnightZombie attacking!");
    }

    @Override
    public void onDeath() {
        System.out.println("KnightZombie died!");
    }
}
