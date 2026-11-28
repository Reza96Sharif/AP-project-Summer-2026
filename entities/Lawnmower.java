package Ap.Sut.entities;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

import static Ap.Sut.util.Constants.*;
import static Ap.Sut.util.TileUtils.getTileCenterY;

public class Lawnmower {
    public float x, y;
    public int lane;
    public boolean isActive;
    public boolean isMoving;
    private Texture texture;
    private float speed = 6.0f * 60;

    public Lawnmower(Texture tex, int lane) {
        this.texture = tex;
        this.lane = lane;
        reset();
    }

    public void reset() {
        this.x = GAME_OVER_X - 46;
        this.y = getTileCenterY(lane) - 78;
        this.isActive = true;
        this.isMoving = false;
    }

    public void startMoving() {
        if (!isActive || isMoving) return;
        isMoving = true;
    }

    public void update(float delta) {
        if (!isActive || !isMoving) return;
        x += speed * delta;
        if (x > WORLD_WIDTH + 100) {
            isActive = false;
            isMoving = false; // <--- این خط اضافه شد
        }
    }

    public void render(SpriteBatch batch) {
        if (!isActive) return;
        batch.draw(texture, x - texture.getWidth() / 2f, y - texture.getHeight() / 2f);
    }
}