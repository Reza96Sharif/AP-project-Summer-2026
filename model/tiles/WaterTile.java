package Ap.Sut.model.tiles;

import Ap.Sut.model.plants.Plant;
import Ap.Sut.model.plants.PlantTag;

public class WaterTile extends Tile {

    private boolean hasLilyPad;
    private boolean isShallow;

    public WaterTile(int x, int y) {
        super(x, y, TileType.WATER);
        this.isPlantable = false;
        this.hasLilyPad = false;
        this.isShallow = false;
    }

    public WaterTile(int x, int y, boolean isShallow) {
        this(x, y);
        this.isShallow = isShallow;
    }

    @Override
    public void onTick() {
        // Water does nothing special
    }

    @Override
    public String getDisplayChar() {
        if (hasLilyPad && plant != null) {
            return "P";
        }
        if (hasLilyPad) {
            return "☂";
        }
        if (hasZombie()) {
            return "Z";
        }
        return "~";
    }

    public void placeLilyPad() {
        this.hasLilyPad = true;
        this.isPlantable = true;
        System.out.println("LilyPad placed at (" + x + ", " + y + ")");
    }

    public boolean canPlantOnWater(Plant plant) {
        return hasLilyPad || (plant != null && plant.hasTag(PlantTag.AQUATIC));
    }

    public boolean hasLilyPad() { return hasLilyPad; }
    public boolean isShallow() { return isShallow; }
}
