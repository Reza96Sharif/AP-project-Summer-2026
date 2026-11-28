package Ap.Sut.vasebreaker;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import pvz.libpvz.pam.PamPlayer;

import Ap.Sut.entities.ZombieInstance;
import Ap.Sut.util.Constants;
import Ap.Sut.util.TileUtils;

import java.util.HashMap;
import java.util.Map;

public class ZombieNewspaper extends ZombieInstance {
    private float newspaperHealth = 460;
    private boolean newspaperDestroyed = false;
    private float speed = 0.22f * 60f;
    private float stateTime = 0;
    private boolean isEating = false;
    private String pamPath = "768/FULL/ZOMBIE/ZOMBIE_MODERN_NEWSPAPER/ZOMBIE_MODERN_NEWSPAPER.PAM";
    private PamPlayer pamPlayer;

    // ===== فیلد جدید برای متوقف شدن بعد از خوردن مغز =====
    public boolean isStopped = false;

    // نقشه برای مخفی کردن بخش روزنامه
    private Map<String, Boolean> visibilityMap = new HashMap<>();

    public ZombieNewspaper(int lane, PamPlayer pamPlayer) {
        super(false, lane, pamPlayer);
        this.lane = lane;
        this.x = Constants.WORLD_WIDTH + 50;
        this.y = TileUtils.getTileCenterY(lane) - 45;
        this.pamPlayer = pamPlayer;
        this.health = 460;
        this.maxHealth = 460;
        pamPlayer.loadSync(pamPath);
    }

    public void setPosition(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public boolean isNewspaperDestroyed() {
        return newspaperDestroyed;
    }

    @Override
    public void update(float delta, boolean eating) {
        if (isDead) return;
        if (isDying) {
            deathTimer += delta;
            if (deathTimer > 0.5f) isDead = true;
            return;
        }
        // اگر متوقف شده باشد، حرکت نکند
        if (isStopped) return;

        stateTime += delta;
        this.isEating = eating;
        if (!eating) {
            float currentSpeed = newspaperDestroyed ? speed * 1.5f : speed;
            x -= currentSpeed * delta;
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
        boolean moving = (x > 0 && !isStopped);

        // پاک کردن نقشه در هر فریم
        visibilityMap.clear();

        if (isStopped) {
            // حالت ایستاده بعد از خوردن مغز
            clip = "idle_newspaper";
            if (newspaperDestroyed) {
                // مخفی کردن بخش روزنامه
                visibilityMap.put("_zombie_newspaper", false);
            }
        } else if (isEating) {
            clip = newspaperDestroyed ? "eat" : "eat_newspaper";
        } else if (newspaperDestroyed) {
            clip = moving ? "walk" : "walk";
        } else {
            clip = moving ? "walk_newspaper" : "idle_newspaper";
        }

        pamPlayer.draw(batch, pamPath, clip, stateTime, x - 40, y - 20, true, visibilityMap);
    }

    @Override
    public void takeDamage(float dmg) {
        if (isDead || isDying) return;
        if (!newspaperDestroyed) {
            newspaperHealth -= dmg;
            if (newspaperHealth <= 0) {
                newspaperHealth = 0;
                newspaperDestroyed = true;
                speed *= 1.5f;
            }
        } else {
            health -= dmg;
            if (health <= 0) {
                health = 0;
                isDying = true;
                deathTimer = 0;
            }
        }
    }
}