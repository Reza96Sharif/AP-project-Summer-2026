package Ap.Sut.vasebreaker;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import pvz.libpvz.pam.PamPlayer;

import Ap.Sut.util.Constants;
import Ap.Sut.util.TileUtils;

public class ImpZombie {
    public float x, y;
    public int lane;
    public boolean isDead = false;
    public boolean isDying = false;
    private float health = 190, maxHealth = 190;
    private float speed = 0.22f * 60f;
    private float stateTime = 0;
    public float deathTimer = 0;
    private boolean isEating = false;
    private String pamPath = Constants.IMP_PAM;
    private PamPlayer pamPlayer;

    // ===== فیلد جدید برای توقف بعد از خوردن مغز =====
    public boolean isStopped = false;

    // ===== اضافه شدن فیلد کندکنندگی =====
    public float slowTimer = 0;

    public ImpZombie(int lane, PamPlayer pamPlayer) {
        this.lane = lane;
        this.pamPlayer = pamPlayer;
        this.x = Constants.WORLD_WIDTH + 90;
        this.y = TileUtils.getTileCenterY(lane) - 45f;
        this.stateTime = (float) (Math.random() * 5.0f);
        pamPlayer.loadSync(pamPath);
    }

    public void setPosition(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public void update(float delta, boolean eating) {
        if (isDead) return;
        if (isDying) {
            deathTimer += delta;
            if (deathTimer > 0.5f) {
                isDead = true;
            }
            return;
        }

        // اگر متوقف شده باشد، هیچ حرکتی انجام نده
        if (isStopped) {
            isEating = false;
            return;
        }

        stateTime += delta;
        this.isEating = eating;
        if (!isEating) {
            if (slowTimer > 0) {
                slowTimer -= delta;
                x -= (speed / 2) * delta;
            } else {
                x -= speed * delta;
            }
        }
    }

    public void render(SpriteBatch batch) {
        if (isDead) return;
        if (isDying) {
            pamPlayer.draw(batch, pamPath, "die", deathTimer, x - 40, y - 20, false, null);
            pamPlayer.draw(batch, pamPath, "particles", deathTimer, x - 40, y - 20, false, null);
            return;
        }

        // اگر متوقف شده باشد، انیمیشن idle نمایش داده شود
        if (isStopped) {
            pamPlayer.draw(batch, pamPath, "idle", stateTime, x - 40, y - 20, true, null);
            return;
        }

        String clip = isEating ? "eat" : "walk";
        pamPlayer.draw(batch, pamPath, clip, stateTime, x - 40, y - 20, true, null);
    }

    public void takeDamage(float dmg) {
        if (isDead || isDying) return;
        health -= dmg;
        if (health <= 0) {
            health = 0;
            isDying = true;
            deathTimer = 0;
        }
    }

    public void updateDeath(float delta) {
        update(delta, false);
    }
}