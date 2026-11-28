package Ap.Sut.model.tiles;

import Ap.Sut.model.tiles.Tile;
import Ap.Sut.model.tiles.TileType;

public class NormalTile extends Tile {

    public NormalTile(int x, int y) {
        super(x, y, TileType.NORMAL);
        this.isPlantable = true;
    }

    @Override
    public void onTick() {
        // Normal tile does nothing special
    }

    @Override
    public String getDisplayChar() {
        if (plant != null) {
            return "P";
        }
        if (hasZombie()) {
            return "Z";
        }
        return "·";
    }
}
