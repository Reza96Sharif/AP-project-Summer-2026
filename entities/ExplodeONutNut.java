package Ap.Sut.entities;

import com.badlogic.gdx.graphics.Texture;

public class ExplodeONutNut extends BowlingNut {
    public ExplodeONutNut(Texture tex) {
        this.name = "ExplodeONut";
        this.damage = 1800;
        this.texture = tex;
    }
    @Override
    public void hitZombie() { isActive = false; }
}