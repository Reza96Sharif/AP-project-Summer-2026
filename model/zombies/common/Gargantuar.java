package Ap.Sut.model.zombies.common;


import Ap.Sut.model.zombies.Zombie;
import Ap.Sut.model.zombies.special.Imp;

public class Gargantuar extends Zombie {

    private Imp imp;
    private boolean hasThrownImp;

    public Gargantuar() {
        super("Gargantuar", 3000, 0.2, 50, 500);
        this.hasThrownImp = false;
        this.imp = new Imp();
    }

    @Override
    public void onSpawn() {
        System.out.println("Gargantuar spawned! Run!");
    }

    @Override
    public void onTick() {
        // Check if health is below half
        if (!hasThrownImp && health <= maxHealth / 2) {
            throwImp();
        }
    }

    private void throwImp() {
        hasThrownImp = true;
        imp.setPosition(positionX - 2, positionY);
        System.out.println("Gargantuar threw an Imp to column 3!");
    }

    @Override
    public void onAttack() {
        System.out.println("Gargantuar smashed a plant!");
    }

    @Override
    public void onDeath() {
        System.out.println("Gargantuar fell!");
    }

    public Imp getImp() {
        return imp;
    }

    public boolean hasThrownImp() {
        return hasThrownImp;
    }
}
