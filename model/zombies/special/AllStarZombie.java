package Ap.Sut.model.zombies.special;


import Ap.Sut.model.zombies.Zombie;

public class AllStarZombie extends Zombie {

    private boolean hasCharged;
    private static final double CHARGE_SPEED = 2.0;
    private static final double NORMAL_SPEED = 0.2;

    public AllStarZombie() {
        super("AllStar", 100, CHARGE_SPEED, 20, 200);
        this.hasCharged = false;
    }

    @Override
    public void onSpawn() {
        System.out.println("AllStarZombie charging in!");
    }

    @Override
    public void onTick() {
        if (!hasCharged) {
            // First plant hit stops the charge
            speed = NORMAL_SPEED;
            hasCharged = true;
        }
    }

    @Override
    public void onAttack() {
        System.out.println("AllStarZombie tackled a plant!");
    }

    @Override
    public void onDeath() {
        System.out.println("AllStarZombie died!");
    }
}
