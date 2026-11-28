package Ap.Sut.entities;

import com.badlogic.gdx.graphics.Texture;

public class GiantNut extends BowlingNut {
    public GiantNut(Texture tex) {
        this.name = "GiantNut";
        this.damage = 9999;
        this.speed = 4.0f;
        this.texture = tex;
    }
}