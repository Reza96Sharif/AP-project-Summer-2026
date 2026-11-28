package Ap.Sut.entities;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

import static Ap.Sut.util.Constants.*;

public class BowlingNut {
    protected String name = "BowlingNut";
    public float x, y;          // تغییر به public
    public int lane;            // تغییر به public
    protected float speed = 3.0f;
    protected int damage = 190;
    protected boolean isActive = true;
    protected float stateTime = 0;
    protected Texture texture;

    public void setLane(int lane) { this.lane = lane; }
    public void setPosition(float x, float y) { this.x = x; this.y = y; }
    public void update(float delta) {
        if (!isActive) return;
        stateTime += delta;
        x += speed * delta * 60;
        if (x > WORLD_WIDTH + 100) isActive = false;
    }
    public void render(SpriteBatch batch) {
        if (!isActive || texture == null) return;
        batch.draw(texture, x - texture.getWidth() / 2f, y - texture.getHeight() / 2f);
    }
    public void hitZombie() { isActive = false; }
    public String getName() { return name; }
    public float getX() { return x; }
    public float getY() { return y; }
    public int getDamage() { return damage; }
    public boolean isActive() { return isActive; }
}