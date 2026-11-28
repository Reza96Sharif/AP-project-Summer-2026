package Ap.Sut.model.zombies.common;


import Ap.Sut.model.zombies.Armor;
import Ap.Sut.model.zombies.ArmorType;
import Ap.Sut.model.zombies.Zombie;

public class ConeHeadZombie extends Zombie {

    public ConeHeadZombie() {
        super("ConeHead", 100, 0.5, 10, 100);
        addArmor(new Armor(ArmorType.CONE, 370));
    }

    @Override
    public void onSpawn() {
        System.out.println("ConeHeadZombie spawned with cone!");
    }

    @Override
    public void onTick() {
        // Moves normally
    }

    @Override
    public void onAttack() {
        System.out.println("ConeHeadZombie attacking!");
    }

    @Override
    public void onDeath() {
        System.out.println("ConeHeadZombie died!");
    }
}
