package Ap.Sut.entities;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import pvz.libpvz.pam.PamPlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

import static Ap.Sut.util.Constants.*;
import static Ap.Sut.util.TileUtils.getTileCenterY;

public class ZombieInstance {
    public float x, y;
    public boolean isDead = false;
    public boolean isDying = false;
    public float slowTimer = 0;
    public float deathTimer = 0;          // تغییر: protected به public
    protected int deathStage = 0;
    public int lane;
    protected float health = 190, maxHealth = 190;
    protected float speed = 0.185f * 60f;
    protected float stateTime = 0;
    public boolean isEating = false;

    // ===== فیلد جدید برای متوقف شدن بعد از خوردن مغز =====
    public boolean isStopped = false;

    protected boolean isCone, isConeDestroyed = true;
    protected float coneHealth = 0, maxConeHealth = 0;
    protected Map<String, Boolean> visibilityMap;
    protected PamPlayer pamPlayer;
    private Random random = new Random();

    public ZombieInstance(boolean isCone, int lane, PamPlayer player) {
        this.pamPlayer = player;
        this.isCone = isCone;
        this.lane = lane;
        this.x = WORLD_WIDTH + 50 + random.nextFloat() * 100;
        this.y = getTileCenterY(lane) - 45;
        if (isCone) {
            this.isConeDestroyed = false;
            this.coneHealth = 370;
            this.maxConeHealth = 370;
        }
        visibilityMap = new HashMap<>();
        visibilityMap.put(BODY_UNDAMAGED, false);
        visibilityMap.put(BODY_DAMAGED_1, false);
        visibilityMap.put(BODY_DAMAGED_2, false);
        visibilityMap.put(CONE_UNDAMAGED, false);
        visibilityMap.put(CONE_DAMAGED_1, false);
        visibilityMap.put(CONE_DAMAGED_2, false);
        pamPlayer.loadSync(BASIC_ZOMBIE_PAM);
    }

    // (متد getDeathTimer اختیاری است)
    public float getDeathTimer() {
        return deathTimer;
    }

    public void update(float delta, boolean eating) {
        if (isDead) return;
        if (isDying) {
            deathTimer += delta;
            if (deathTimer > 1.5f) {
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
        if (stateTime > 10) stateTime = 0;
        this.isEating = eating;
        if (!isEating) {
            if (slowTimer > 0) {
                slowTimer -= delta;
                x -= (speed / 2) * delta;
            } else {
                x -= speed * delta;
            }
            if (x < -50) {
                isDead = true;
            }
        }
    }

    public void updateDeath(float delta) {
        update(delta, false);
    }

    public void render(SpriteBatch batch) {
        if (isDead) return;
        if (isDying) {
            pamPlayer.draw(batch, BASIC_ZOMBIE_PAM, "die", deathTimer, x - 40, y - 20, false, null);
            pamPlayer.draw(batch, BASIC_ZOMBIE_PAM, "particles", deathTimer, x - 40, y - 20, false, null);
            return;
        }

        // اگر متوقف شده باشد، انیمیشن idle نمایش داده شود
        if (isStopped) {
            pamPlayer.draw(batch, BASIC_ZOMBIE_PAM, "idle", stateTime, x - 40, y - 20, true, visibilityMap);
            return;
        }

        updateVisibility();
        String clip = isEating ? "eat" : "walk";
        pamPlayer.draw(batch, BASIC_ZOMBIE_PAM, clip, stateTime, x - 40, y - 20, true, visibilityMap);
    }

    protected void updateVisibility() {
        visibilityMap.put(BODY_UNDAMAGED, false);
        visibilityMap.put(BODY_DAMAGED_1, false);
        visibilityMap.put(BODY_DAMAGED_2, false);
        visibilityMap.put(CONE_UNDAMAGED, false);
        visibilityMap.put(CONE_DAMAGED_1, false);
        visibilityMap.put(CONE_DAMAGED_2, false);

        if (!isConeDestroyed && isCone) {
            float p = coneHealth / maxConeHealth;
            if (p > 0.6f) visibilityMap.put(CONE_UNDAMAGED, true);
            else if (p > 0.3f) visibilityMap.put(CONE_DAMAGED_1, true);
            else if (p > 0) visibilityMap.put(CONE_DAMAGED_2, true);
        }

        float p = health / maxHealth;
        if (p > 0.7f) visibilityMap.put(BODY_UNDAMAGED, true);
        else if (p > 0.4f) visibilityMap.put(BODY_DAMAGED_1, true);
        else if (p > 0) visibilityMap.put(BODY_DAMAGED_2, true);
    }

    public void takeDamage(float dmg) {
        if (isDead || isDying) return;
        if (isCone && !isConeDestroyed) {
            coneHealth -= dmg;
            if (coneHealth <= 0) {
                coneHealth = 0;
                isConeDestroyed = true;
            }
            return;
        }
        health -= dmg;
        if (health <= 0) {
            health = 0;
            isDying = true;
            deathTimer = 0;
            deathStage = 0;
        }
    }
}