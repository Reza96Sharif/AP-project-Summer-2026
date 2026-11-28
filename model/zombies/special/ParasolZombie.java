package Ap.Sut.model.zombies.special;


import Ap.Sut.model.zombies.Zombie;

public class ParasolZombie extends Zombie {

    public ParasolZombie() {
        super("Parasol", 100, 0.4, 10, 150);
    }

    @Override
    public void onSpawn() {
        System.out.println("ParasolZombie spawned with parasol!");
    }

    @Override
    public void onTick() {
        // Moves with parasol protection
    }

    @Override
    public void onAttack() {
        System.out.println("ParasolZombie attacking!");
    }

    @Override
    public void onDeath() {
        System.out.println("ParasolZombie died!");
    }

    public boolean canBlockLobberProjectiles() {
        return true;
    }
}
