package Ap.Sut.vasebreaker;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import pvz.libpvz.pam.PamPlayer;

public class Effect {
    private float x, y;
    private String pamPath;
    private String clipName; // نام کلیپ
    private float stateTime;
    private boolean finished;
    private PamPlayer pamPlayer;

    public Effect(float x, float y, String pamPath, String clipName, PamPlayer pamPlayer) {
        this.x = x;
        this.y = y;
        this.pamPath = pamPath;
        this.clipName = clipName;
        this.pamPlayer = pamPlayer;
        this.stateTime = 0;
        this.finished = false;
        
        try {
            pamPlayer.loadSync(pamPath);
        } catch (Exception e) {
            System.err.println("⚠️ هشدار: فایل PAM پیدا نشد: " + pamPath);
            this.finished = true;
        }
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
        pamPlayer.draw(batch, pamPath, clipName, stateTime, x+5 , y , false, null);
    }

    public boolean isFinished() {
        return finished;
    }
}