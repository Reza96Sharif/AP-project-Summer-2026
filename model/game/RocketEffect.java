package Ap.Sut.model.game;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class RocketEffect {
    private float x, y;          // موقعیت فعلی موشک
    private float targetX, targetY; // مقصد
    private float startY;        // نقطه شروع (بالای صفحه)
    private float speed = 300f;  // سرعت سقوط
    private boolean active = true;
    private boolean reachedTarget = false;
    private float stateTime = 0;
    private Texture rocketTexture;

    public RocketEffect(float startX, float startY, float targetX, float targetY, Texture rocketTexture) {
        this.x = startX;
        this.y = startY;
        this.targetX = targetX;
        this.targetY = targetY;
        this.startY = startY;
        this.rocketTexture = rocketTexture;
    }

    public void update(float delta) {
        if (!active) return;
        stateTime += delta;

        // حرکت عمودی به سمت پایین
        if (y > targetY) {
            y -= speed * delta;
            if (y <= targetY) {
                y = targetY;
                reachedTarget = true;
                active = false;
            }
        }
    }

    public void render(SpriteBatch batch) {
        if (!active || rocketTexture == null) return;
        float size = 50f;
        batch.draw(rocketTexture, x - size/2, y - size/2, size, size);
    }

    public boolean isReachedTarget() { return reachedTarget; }
    public float getTargetX() { return targetX; }
    public float getTargetY() { return targetY; }
    public boolean isActive() { return active; }
    public void deactivate() { active = false; }
}