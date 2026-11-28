package Ap.Sut.entities;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import pvz.libpvz.pam.PamPlayer;

import static Ap.Sut.util.Constants.*;

public class WallNutBowling extends BowlingNut {
    private float angle = 0;
    private int bounceCount = 0;
    private float dx, dy;
    private static final int MAX_BOUNCES = 3;
    private boolean isExiting = false;

    public WallNutBowling(Texture tex, PamPlayer player) {
        this.name = "BowlingNut";
        this.damage = 190;
        this.texture = tex;
        this.angle = 0;
        this.dx = speed;
        this.dy = 0;
    }

    @Override
    public void update(float delta) {
        if (!isActive) return;
        x += dx * delta * 60;
        y += dy * delta * 60;

        if (isExiting) {
            if (x > 992 || x < 254) {
                isActive = false;
            }
            return;
        }

        if (y <= TOP_BOUND) {
            y = TOP_BOUND;
            bounce();
        } else if (y >= BOTTOM_BOUND) {
            y = BOTTOM_BOUND;
            bounce();
        }

        if (x > 992 || x < 254) {
            startExit();
        }
    }

    public void bounce() {
        if (bounceCount >= MAX_BOUNCES) {
            startExit();
            return;
        }
        if (bounceCount == 0) {
            angle += 45;
        } else {
            angle += 90;
        }
        bounceCount++;
        float rad = (float) Math.toRadians(angle);
        dx = speed * (float) Math.cos(rad);
        dy = speed * (float) Math.sin(rad);
    }

    private void startExit() {
        isExiting = true;
    }

    @Override
    public void render(SpriteBatch batch) {
        if (!isActive || texture == null) return;
        batch.draw(texture, x - texture.getWidth() / 2f, y - texture.getHeight() / 2f);
    }

    @Override
    public void setPosition(float x, float y) {
        super.setPosition(x, y);
        float rad = (float) Math.toRadians(angle);
        dx = speed * (float) Math.cos(rad);
        dy = speed * (float) Math.sin(rad);
    }
}