package Ap.Sut.model.zombies.special;


import Ap.Sut.model.zombies.Armor;
import Ap.Sut.model.zombies.ArmorType;
import Ap.Sut.model.zombies.Zombie;

public class NewspaperZombie extends Zombie {

    private boolean isAngry;

    public NewspaperZombie() {
        super("Newspaper", 100, 0.4, 10, 150);
        addArmor(new Armor(ArmorType.NEWSPAPER, 100));
        this.isAngry = false;
    }

    @Override
    public void onSpawn() {
        System.out.println("NewspaperZombie spawned!");
    }

    @Override
    public void onTick() {
        if (!isAngry && isNewspaperDestroyed()) {
            isAngry = true;
            this.speed = 1.5;
            this.damage = 20;
            System.out.println("NewspaperZombie is ANGRY!");
        }
    }

    private boolean isNewspaperDestroyed() {
        return armors.stream()
                .filter(a -> a.getType() == ArmorType.NEWSPAPER)
                .allMatch(Armor::isDestroyed);
    }

    @Override
    public void onAttack() {
        System.out.println("NewspaperZombie attacking" + (isAngry ? " angrily!" : "!"));
    }

    @Override
    public void onDeath() {
        System.out.println("NewspaperZombie died!");
    }
}
