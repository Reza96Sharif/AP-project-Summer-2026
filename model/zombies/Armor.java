package Ap.Sut.model.zombies;

public class Armor {

    private ArmorType type;
    private int health;
    private int maxHealth;
    private boolean isDestroyed;

    public Armor(ArmorType type, int health) {
        this.type = type;
        this.health = health;
        this.maxHealth = health;
        this.isDestroyed = false;
    }

    public void takeDamage(int damage) {
        if (isDestroyed) return;
        health -= damage;
        if (health <= 0) {
            health = 0;
            isDestroyed = true;
        }
    }

    public int getRemainingDamage(int damage) {
        if (isDestroyed) return damage;
        if (damage <= health) return 0;
        return damage - health;
    }

    public ArmorType getType() { return type; }
    public int getHealth() { return health; }
    public int getMaxHealth() { return maxHealth; }
    public boolean isDestroyed() { return isDestroyed; }
}
