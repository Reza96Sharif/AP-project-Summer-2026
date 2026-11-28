package Ap.Sut.model.zombies.special;


import Ap.Sut.model.zombies.Zombie;

public class Imp extends Zombie {

    public Imp() {
        super("Imp", 100, 0.8, 15, 75);
    }

    @Override
    public void onSpawn() {
        System.out.println("Imp spawned! It's fast!");
    }

    @Override
    public void onTick() {
        // Moves faster than normal zombies
    }

    @Override
    public void onAttack() {
        System.out.println("Imp attacking quickly!");
    }

    @Override
    public void onDeath() {
        System.out.println("Imp died!");
    }
}
