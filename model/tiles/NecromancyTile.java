package Ap.Sut.model.tiles;

public class NecromancyTile extends Tile {

    private boolean hasGrave;
    private int spawnTimer;
    private static final int SPAWN_INTERVAL = 100; // 10 seconds

    public NecromancyTile(int x, int y) {
        super(x, y, TileType.NECROMANCY);
        this.isPlantable = false;
        this.hasGrave = false;
        this.spawnTimer = 0;
    }

    @Override
    public void onTick() {
        if (hasGrave) {
            spawnTimer++;
            if (spawnTimer >= SPAWN_INTERVAL) {
                spawnTimer = 0;
                spawnZombie();
            }
        }
    }

    private void spawnZombie() {
        System.out.println("A zombie emerged from necromancy tile at (" + x + ", " + y + ")!");
        // In real game, spawn a zombie here
    }

    @Override
    public String getDisplayChar() {
        if (hasGrave) {
            return "☠";
        }
        return "☥";
    }

    public void placeGrave() {
        this.hasGrave = true;
        System.out.println("Grave appeared at necromancy tile (" + x + ", " + y + ")");
    }

    public void removeGrave() {
        this.hasGrave = false;
        this.spawnTimer = 0;
    }

    public boolean hasGrave() { return hasGrave; }
}
