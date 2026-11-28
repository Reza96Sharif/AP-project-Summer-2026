package Ap.Sut.model.zombies.special;


import Ap.Sut.model.zombies.Armor;
import Ap.Sut.model.zombies.ArmorType;
import Ap.Sut.model.zombies.Zombie;

public class ArcadeZombie extends Zombie {

    public ArcadeZombie() {
        super("Arcade", 100, 0.4, 10, 250);
        addArmor(new Armor(ArmorType.BARREL, 1100));
    }

    @Override
    public void onSpawn() {
        System.out.println("ArcadeZombie pushing arcade machine!");
    }

    @Override
    public void onTick() {
        // Pushes machine forward
    }

    @Override
    public void onAttack() {
        System.out.println("ArcadeZombie crushed a plant with arcade machine!");
    }

    @Override
    public void onDeath() {
        System.out.println("ArcadeZombie died!");
    }
}
