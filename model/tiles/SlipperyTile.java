package Ap.Sut.model.tiles;

public class SlipperyTile extends Tile {

    private Direction direction;

    public enum Direction {
        UP,
        DOWN
    }

    public SlipperyTile(int x, int y, Direction direction) {
        super(x, y, direction == Direction.UP ? TileType.SLIPPERY_UP : TileType.SLIPPERY_DOWN);
        this.isPlantable = false;
        this.direction = direction;
    }

    @Override
    public void onTick() {
        // Slippery tile doesn't do anything on tick
        // Zombies slide when stepping on it
    }

    @Override
    public String getDisplayChar() {
        if (plant != null) {
            return "P";
        }
        if (hasZombie()) {
            return direction == Direction.UP ? "Z↑" : "Z↓";
        }
        return direction == Direction.UP ? "↑" : "↓";
    }

    public Direction getDirection() {
        return direction;
    }

    public int getTargetRow() {
        if (direction == Direction.UP) {
            return Math.max(0, y - 1);
        } else {
            return Math.min(4, y + 1);
        }
    }
}
