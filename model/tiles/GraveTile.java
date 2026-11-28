package Ap.Sut.model.tiles;

public class GraveTile extends Tile {

    private int health;
    private int maxHealth;
    private static final int GRAVE_HEALTH = 700;

    public GraveTile(int x, int y) {
        super(x, y, TileType.GRAVE);
        this.isPlantable = false;
        this.health = GRAVE_HEALTH;
        this.maxHealth = GRAVE_HEALTH;
    }

    @Override
    public void onTick() {
        // Grave does nothing special
    }

    @Override
    public String getDisplayChar() {
        if (health <= 0) {
            return "·";
        }
        if (plant != null) {
            return "P";
        }
        if (hasZombie()) {
            return "Z";
        }
        return "☠";
    }

    public void takeDamage(int damage) {
        health -= damage;
        if (health <= 0) {
            health = 0;
            // Grave destroyed - convert to normal tile
            this.type = TileType.NORMAL;
            this.isPlantable = true;
            System.out.println("Grave at (" + x + ", " + y + ") destroyed!");
        }
    }

    public int getHealth() { return health; }
    public int getMaxHealth() { return maxHealth; }
    public boolean isDestroyed() { return health <= 0; }
}
