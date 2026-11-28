package Ap.Sut.entities;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import pvz.libpvz.pam.PamPlayer;

public class ExplosionEffect {
    private float x, y;
    private float stateTime = 0;
    private String pamPath;
    private boolean finished = false;
    private PamPlayer pamPlayer;

    public ExplosionEffect(float x, float y, String pamPath, PamPlayer player) {
        this.x = x;
        this.y = y;
        this.pamPath = pamPath;
        this.pamPlayer = player;
        pamPlayer.loadSync(pamPath);
    }

    public void update(float delta) {
        if (finished) return;
        stateTime += delta;
        if (stateTime > 1.0f) {
            finished = true;
        }
    }

    public void render(SpriteBatch batch) {
        if (finished) return;
        pamPlayer.draw(batch, pamPath, "animation", stateTime, x - 40, y - 40, true, null);
    }

    public boolean isFinished() {
        return finished;
    }
}