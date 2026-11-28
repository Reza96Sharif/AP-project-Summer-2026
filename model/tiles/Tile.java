package Ap.Sut.model.tiles;

import Ap.Sut.model.plants.Plant;
import Ap.Sut.model.zombies.Zombie;

import java.util.ArrayList;
import java.util.List;

public abstract class Tile {

    protected int x;
    protected int y;
    protected TileType type;
    protected Plant plant;
    protected List<Zombie> zombies;
    protected boolean isPlantable;

    public Tile(int x, int y, TileType type) {
        this.x = x;
        this.y = y;
        this.type = type;
        this.plant = null;
        this.zombies = new ArrayList<>();
        this.isPlantable = true;
    }

    public abstract void onTick();
    public abstract String getDisplayChar();

    public boolean canPlant() {
        return isPlantable && plant == null && !hasZombie();
    }

    public boolean hasZombie() {
        return !zombies.isEmpty();
    }

    public void addZombie(Zombie zombie) {
        if (zombie != null && !zombies.contains(zombie)) {
            zombies.add(zombie);
        }
    }

    public void removeZombie(Zombie zombie) {
        zombies.remove(zombie);
    }

    public void setPlant(Plant plant) {
        this.plant = plant;
    }

    public Plant getPlant() {
        return plant;
    }

    public List<Zombie> getZombies() {
        return zombies;
    }

    public int getX() { return x; }
    public int getY() { return y; }
    public TileType getType() { return type; }
    public boolean isPlantable() { return isPlantable; }

    public String getStatus() {
        StringBuilder sb = new StringBuilder();
        sb.append("Tile (").append(x).append(", ").append(y).append("): ");
        sb.append("Type: ").append(type);
        sb.append(" | Plantable: ").append(isPlantable);
        sb.append(" | Plant: ").append(plant != null ? plant.getName() : "None");
        sb.append(" | Zombies: ").append(zombies.size());
        return sb.toString();
    }
}
