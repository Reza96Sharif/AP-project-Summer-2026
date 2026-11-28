package Ap.Sut.vasebreaker;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import pvz.libpvz.pam.PamPlayer;

import Ap.Sut.entities.ZombieInstance;
import Ap.Sut.util.Constants;
import Ap.Sut.util.TileUtils;

public class ZombieModernAllStar extends ZombieInstance {
    private float health = 1100;
    private float speed = 0.16f * 60f;
    private float stateTime = 0;
    private boolean isEating = false;
    private boolean isRunning = true;
    private String pamPath = "768/FULL/ZOMBIE/ZOMBIE_MODERN_ALLSTAR/ZOMBIE_MODERN_ALLSTAR.PAM";

    // فیلد جدید برای توقف بعد از خوردن مغز
    public boolean isStopped = false;

    public ZombieModernAllStar(int lane, PamPlayer pamPlayer) {
        super(false, lane, pamPlayer);
        this.lane = lane;
        this.x = Constants.WORLD_WIDTH + 50;
        this.y = TileUtils.getTileCenterY(lane) - 45;
        this.pamPlayer = pamPlayer;
        pamPlayer.loadSync(pamPath);
    }

    public void setPosition(float x, float y) {
        this.x = x;
        this.y = y;
    }

    @Override
    public void update(float delta, boolean eating) {
        if (isDead) return;
        if (isDying) {
            deathTimer += delta;
            if (deathTimer > 0.5f) isDead = true;
            return;
        }

        // اگر متوقف شده باشد (بعد از خوردن مغز)، هیچ حرکتی انجام نده
        if (isStopped) {
            isRunning = false;
            isEating = false;
            return;
        }

        stateTime += delta;
        this.isEating = eating;
        if (eating) {
            isRunning = false;
        } else if (isRunning) {
            x -= speed * delta * 2; // دویدن سریع
        } else {
            x -= speed * delta; // حرکت آرام بعد از خوردن
        }
    }

    @Override
    public void render(SpriteBatch batch) {
        if (isDead) return;
        if (isDying) {
            pamPlayer.draw(batch, pamPath, "die", deathTimer, x - 40, y - 20, false, null);
            pamPlayer.draw(batch, pamPath, "particles", deathTimer, x - 40, y - 20, false, null);
            return;
        }

        String clip;
        if (isStopped) {
            clip = "idle"; // در حالت توقف بعد از خوردن مغز
        } else if (isEating) {
            clip = "kick"; // به جای eat، انیمیشن kick برای حمله به گیاه
        } else if (isRunning) {
            clip = "run";
        } else {
            clip = "walk"; // بعد از خوردن گیاه، راه می‌رود
        }

        pamPlayer.draw(batch, pamPath, clip, stateTime, x - 40, y - 20, true, null);
    }

    @Override
    public void takeDamage(float dmg) {
        if (isDead || isDying) return;
        health -= dmg;
        if (health <= 0) {
            health = 0;
            isDying = true;
            deathTimer = 0;
        }
    }
}