package Ap.Sut.entities;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import pvz.libpvz.pam.PamPlayer;

import java.util.HashMap;
import java.util.Map;

import static Ap.Sut.util.Constants.*;

public class BucketZombie extends ZombieInstance {
    private Map<String, Boolean> bucketVisibilityMap;

    public BucketZombie(int lane, PamPlayer pamPlayer) {
        super(true, lane, pamPlayer);
        this.isCone = true;
        this.isConeDestroyed = false;
        this.coneHealth = 1100;
        this.maxConeHealth = 1100;

        bucketVisibilityMap = new HashMap<>();
        bucketVisibilityMap.put(BUCKET_UNDAMAGED, false);
        bucketVisibilityMap.put(BUCKET_DAMAGED_1, false);
        bucketVisibilityMap.put(BUCKET_DAMAGED_2, false);
    }

    @Override
    public void updateVisibility() {
        // اگر زره هنوز فعال است، وضعیت آن را نشان بده
        if (!isConeDestroyed) {
            float p = coneHealth / maxConeHealth;
            if (p > 0.6f) {
                bucketVisibilityMap.put(BUCKET_UNDAMAGED, true);
                bucketVisibilityMap.put(BUCKET_DAMAGED_1, false);
                bucketVisibilityMap.put(BUCKET_DAMAGED_2, false);
            } else if (p > 0.3f) {
                bucketVisibilityMap.put(BUCKET_UNDAMAGED, false);
                bucketVisibilityMap.put(BUCKET_DAMAGED_1, true);
                bucketVisibilityMap.put(BUCKET_DAMAGED_2, false);
            } else if (p > 0) {
                bucketVisibilityMap.put(BUCKET_UNDAMAGED, false);
                bucketVisibilityMap.put(BUCKET_DAMAGED_1, false);
                bucketVisibilityMap.put(BUCKET_DAMAGED_2, true);
            } else {
                // زره کاملاً از بین رفته
                bucketVisibilityMap.put(BUCKET_UNDAMAGED, false);
                bucketVisibilityMap.put(BUCKET_DAMAGED_1, false);
                bucketVisibilityMap.put(BUCKET_DAMAGED_2, false);
            }
        }
    }

    @Override
    public void render(SpriteBatch batch) {
        if (isDead) return;
        if (isDying) {
            pamPlayer.draw(batch, BASIC_ZOMBIE_PAM, "die", deathTimer, x - 40, y - 20, false, null);
            pamPlayer.draw(batch, BASIC_ZOMBIE_PAM, "particles", deathTimer, x - 40, y - 20, false, null);
            return;
        }
        updateVisibility();
        String clip = isEating ? "eat" : "walk";
        // ترکیب نقشه‌ی دید والد (بدن زامبی) و نقشه‌ی دید سطل‌دار
        Map<String, Boolean> combinedMap = new HashMap<>();
        combinedMap.putAll(visibilityMap);
        combinedMap.putAll(bucketVisibilityMap);
        pamPlayer.draw(batch, BASIC_ZOMBIE_PAM, clip, stateTime, x - 40, y - 20, true, combinedMap);
    }
}