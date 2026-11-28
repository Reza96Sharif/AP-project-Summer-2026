package Ap.Sut.vasebreaker;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import pvz.libpvz.pam.PamPlayer;

import Ap.Sut.entities.ZombieInstance;
import Ap.Sut.util.Constants;
import Ap.Sut.util.TileUtils;
import java.util.HashMap;
import java.util.Map;

public class ZombieEgyptBasic extends ZombieInstance {
    private float blockHealth = 2200;
    private boolean blockDestroyed = false;
    private float speed = 0.185f * 60f;
    private float stateTime = 0;
    private boolean isEating = false;
    private String pamPath = "768/INITIAL/ZOMBIE/ZOMBIE_EGYPT_BASIC/ZOMBIE_EGYPT_BASIC.PAM";
    private Map<String, Boolean> armorVisibility = new HashMap<>();

    // ===== فیلد جدید برای متوقف شدن بعد از خوردن مغز =====
    public boolean isStopped = false;

    public ZombieEgyptBasic(int lane, PamPlayer pamPlayer) {
        super(false, lane, pamPlayer);
        this.lane = lane;
        this.x = Constants.WORLD_WIDTH + 50;
        this.y = TileUtils.getTileCenterY(lane) - 45;
        this.pamPlayer = pamPlayer;
        this.health = 190;
        this.maxHealth = 190;
        armorVisibility.put("zombie_armor_brick_norm", false);
        armorVisibility.put("zombie_armor_brick_damage_01", false);
        armorVisibility.put("zombie_armor_brick_damage_02", false);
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

        // اگر متوقف شده باشد، هیچ حرکتی انجام نده
        if (isStopped) {
            isEating = false;
            return;
        }

        stateTime += delta;
        this.isEating = eating;
        if (!eating) x -= speed * delta;
    }

    @Override
    public void render(SpriteBatch batch) {
        if (isDead) return;
        if (isDying) {
            pamPlayer.draw(batch, pamPath, "die", deathTimer, x - 40, y - 20, false, null);
            pamPlayer.draw(batch, pamPath, "particles", deathTimer, x - 40, y - 20, false, null);
            return;
        }

        // اگر متوقف شده باشد، از انیمیشن idle استفاده کن
        if (isStopped) {
            String clip = "idle";
            // اگر بلوک از بین رفته باشد، زره را مخفی کن
            if (!blockDestroyed) {
                // همچنان وضعیت زره را بر اساس جان بلوک نمایش بده
                float p = blockHealth / 2200f;
                if (p > 0.6f) {
                    armorVisibility.put("zombie_armor_brick_norm", true);
                    armorVisibility.put("zombie_armor_brick_damage_01", false);
                    armorVisibility.put("zombie_armor_brick_damage_02", false);
                } else if (p > 0.3f) {
                    armorVisibility.put("zombie_armor_brick_norm", false);
                    armorVisibility.put("zombie_armor_brick_damage_01", true);
                    armorVisibility.put("zombie_armor_brick_damage_02", false);
                } else if (p > 0) {
                    armorVisibility.put("zombie_armor_brick_norm", false);
                    armorVisibility.put("zombie_armor_brick_damage_01", false);
                    armorVisibility.put("zombie_armor_brick_damage_02", true);
                } else {
                    // بلوک نابود شده
                    armorVisibility.put("zombie_armor_brick_norm", false);
                    armorVisibility.put("zombie_armor_brick_damage_01", false);
                    armorVisibility.put("zombie_armor_brick_damage_02", false);
                }
            }
            pamPlayer.draw(batch, pamPath, clip, stateTime, x - 40, y - 20, true, armorVisibility);
            return;
        }

        // حالت عادی
        if (!blockDestroyed) {
            float p = blockHealth / 2200f;
            if (p > 0.6f) {
                armorVisibility.put("zombie_armor_brick_norm", true);
                armorVisibility.put("zombie_armor_brick_damage_01", false);
                armorVisibility.put("zombie_armor_brick_damage_02", false);
            } else if (p > 0.3f) {
                armorVisibility.put("zombie_armor_brick_norm", false);
                armorVisibility.put("zombie_armor_brick_damage_01", true);
                armorVisibility.put("zombie_armor_brick_damage_02", false);
            } else if (p > 0) {
                armorVisibility.put("zombie_armor_brick_norm", false);
                armorVisibility.put("zombie_armor_brick_damage_01", false);
                armorVisibility.put("zombie_armor_brick_damage_02", true);
            } else {
                armorVisibility.put("zombie_armor_brick_norm", false);
                armorVisibility.put("zombie_armor_brick_damage_01", false);
                armorVisibility.put("zombie_armor_brick_damage_02", false);
            }
        }
        String clip = isEating ? "eat" : "walk";
        if (!isEating && !moving()) clip = "idle";
        pamPlayer.draw(batch, pamPath, clip, stateTime, x - 40, y - 20, true, armorVisibility);
    }

    private boolean moving() {
        return x > 0 && !isStopped;
    }

    @Override
    public void takeDamage(float dmg) {
        if (isDead || isDying) return;
        if (!blockDestroyed) {
            blockHealth -= dmg;
            if (blockHealth <= 0) {
                blockHealth = 0;
                blockDestroyed = true;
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