package Ap.Sut.vasebreaker;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import pvz.libpvz.pam.PamPlayer;

import Ap.Sut.entities.ZombieInstance;
import Ap.Sut.util.Constants;
import Ap.Sut.util.TileUtils;

public class ZombieDarkArmor3 extends ZombieInstance {
    private float armorHealth = 1600;
    private boolean armorDestroyed = false;
    private float speed = 0.185f * 60f;
    private float stateTime = 0;
    private boolean isEating = false;
    private String pamPath = "768/FULL/ZOMBIE/ZOMBIE_DARK_BASIC/ZOMBIE_DARK_BASIC.PAM";

    public boolean isStopped = false;

    public ZombieDarkArmor3(int lane, PamPlayer pamPlayer) {
        super(false, lane, pamPlayer);
        this.lane = lane;
        this.x = Constants.WORLD_WIDTH + 50;
        this.y = TileUtils.getTileCenterY(lane) - 45;
        this.pamPlayer = pamPlayer;
        this.health = 190;
        this.maxHealth = 190;

        // --- تغییر مهم اینجاست ---
        // باید حتما گروه اصلی کلاه‌خود را هم روشن کنیم
        visibilityMap.put("_zombie_armor_crown_states", true);
        visibilityMap.put("zombie_armor_crown_norm", true);
        visibilityMap.put("zombie_armor_crown_damage_01", false);
        visibilityMap.put("zombie_armor_crown_damage_02", false);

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

        // بروزرسانی visibilityMap بدنه (از والد)
        updateVisibility();

        // بروزرسانی visibilityMap کلاه‌خود
        if (!armorDestroyed) {
            float p = armorHealth / 1600f;

            // --- تغییر مهم ---
            // روشن نگه‌داشتن گروه والد
            visibilityMap.put("_zombie_armor_crown_states", true);

            visibilityMap.put("zombie_armor_crown_norm", p > 0.6f);
            visibilityMap.put("zombie_armor_crown_damage_01", p > 0.3f && p <= 0.6f);
            visibilityMap.put("zombie_armor_crown_damage_02", p > 0f && p <= 0.3f);
        } else {
            // --- تغییر مهم ---
            // خاموش کردن کامل گروه والد وقتی کلاه‌خود افتاد
            visibilityMap.put("_zombie_armor_crown_states", false);

            visibilityMap.put("zombie_armor_crown_norm", false);
            visibilityMap.put("zombie_armor_crown_damage_01", false);
            visibilityMap.put("zombie_armor_crown_damage_02", false);
        }

        String clip;
        if (isStopped) {
            clip = "idle";
        } else if (isEating) {
            clip = "eat";
        } else {
            clip = "walk";
            if (!moving()) clip = "idle";
        }

        // یک بار draw با همان visibilityMap
        pamPlayer.draw(batch, pamPath, clip, stateTime, x - 40, y - 20, true, visibilityMap);
    }

    private boolean moving() {
        return x > 0 && !isStopped;
    }

    @Override
    public void takeDamage(float dmg) {
        if (isDead || isDying) return;
        if (!armorDestroyed) {
            armorHealth -= dmg;
            if (armorHealth <= 0) {
                armorHealth = 0;
                armorDestroyed = true;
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