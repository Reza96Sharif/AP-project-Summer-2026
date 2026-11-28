package Ap.Sut.model.tiles;

public class IceTile extends Tile {

    private int health;
    private int maxHealth;
    private boolean hasPlantInside;
    private boolean hasZombieInside;
    private static final int ICE_HEALTH = 600;

    public IceTile(int x, int y) {
        super(x, y, TileType.ICE);
        this.isPlantable = false;
        this.health = ICE_HEALTH;
        this.maxHealth = ICE_HEALTH;
        this.hasPlantInside = false;
        this.hasZombieInside = false;
    }

    @Override
    public void onTick() {
        // Ice slowly melts if fire plant nearby
    }

    @Override
    public String getDisplayChar() {
        if (health <= 0) {
            return "·";
        }
        if (hasPlantInside) {
            return "P❄";
        }
        if (hasZombieInside) {
            return "Z❄";
        }
        return "❄";
    }

    public void takeDamage(int damage) {
        health -= damage;
        if (health <= 0) {
            health = 0;
            this.type = TileType.NORMAL;
            this.isPlantable = true;
            System.out.println("Ice at (" + x + ", " + y + ") melted!");
            if (hasPlantInside) {
                System.out.println("Plant freed from ice!");
            }
            if (hasZombieInside) {
                System.out.println("Zombie freed from ice!");
            }
        }
    }

    public void meltByFire() {
        health -= 60; // 60 health per second
        if (health <= 0) {
            health = 0;
            this.type = TileType.NORMAL;
            this.isPlantable = true;
            System.out.println("Ice at (" + x + ", " + y + ") melted by fire!");
        }
    }

    public void setHasPlantInside(boolean hasPlant) {
        this.hasPlantInside = hasPlant;
    }

    public void setHasZombieInside(boolean hasZombie) {
        this.hasZombieInside = hasZombie;
    }

    public int getHealth() { return health; }
    public int getMaxHealth() { return maxHealth; }
    public boolean isMelted() { return health <= 0; }
}
