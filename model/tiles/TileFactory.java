package Ap.Sut.model.tiles;


import java.util.Random;

public class TileFactory {

    private static Random random = new Random();

    public static Tile createTile(int x, int y, TileType type) {
        return switch (type) {
            case NORMAL -> new  NormalTile(x, y);
            case GRAVE -> new GraveTile(x, y);
            case ICE -> new IceTile(x, y);
            case SLIPPERY_UP -> new  SlipperyTile(x, y, SlipperyTile.Direction.UP);
            case SLIPPERY_DOWN -> new  SlipperyTile(x, y, SlipperyTile.Direction.DOWN);
            case WATER -> new WaterTile(x, y);
            case NECROMANCY -> new NecromancyTile(x, y);
            case FROZEN -> new IceTile(x, y);
            default -> new NormalTile(x, y);
        };
    }

    public static Tile createRandomTile(int x, int y) {
        TileType[] types = TileType.values();
        double roll = random.nextDouble();

        if (roll < 0.05) {
            return createTile(x, y, TileType.GRAVE);
        } else if (roll < 0.08) {
            return createTile(x, y, TileType.ICE);
        } else if (roll < 0.10) {
            SlipperyTile.Direction dir = random.nextBoolean() ?
                    SlipperyTile.Direction.UP : SlipperyTile.Direction.DOWN;
            return new SlipperyTile(x, y, dir);
        } else if (roll < 0.12) {
            return createTile(x, y, TileType.WATER);
        } else if (roll < 0.14) {
            return createTile(x, y, TileType.NECROMANCY);
        } else {
            return createTile(x, y, TileType.NORMAL);
        }
    }
}
