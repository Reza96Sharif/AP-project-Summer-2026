package Ap.Sut.entities;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Rectangle;

public class PlantCard {
    public String name;
    public Texture icon;
    public boolean available;
    public Rectangle bounds;

    public PlantCard(String name, Texture icon) {
        this.name = name;
        this.icon = icon;
        this.available = true;
        this.bounds = new Rectangle();
    }
}