package Ap.Sut.entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import pvz.libpvz.pam.PamPlayer;
import static Ap.Sut.util.Constants.*;
import java.util.HashMap;
import java.util.Map;

// ===== ایمپورت‌های حیاتی که قبلاً جا افتاده بود =====
import static Ap.Sut.util.Constants.*; // این خط باعث می‌شه متغیرهای ARMOR_... شناخته بشن
import Ap.Sut.util.TileUtils;          // برای دسترسی به متدهای getTileCenterX و Y
// ===================================================

public class PlantedPlant {
    public int col, row;
    public float x, y;
    public float health = 4000;
    public boolean isDead = false;
    public boolean hasArmor = false;
    public float armorHealth = 0;
    public boolean isArmorExploded = false;
    public boolean isPlantExploded = false;
    public boolean isExplosionPlaying = false;
    public float explosionTimer = 0;
    public String currentExplosionPam = "";
    public float stateTime = 0;
    private Map<String, Boolean> visibilityMap;
    private PamPlayer pamPlayer;

    public PlantedPlant(int col, int row, PamPlayer player) {
        this.pamPlayer = player;
        this.col = col;
        this.row = row;
        this.x = TileUtils.getTileCenterX(col);
        this.y = TileUtils.getTileCenterY(row) - 65;
        
        visibilityMap = new HashMap<>();
        // الان دیگه این خطوط بدون خطا کار می‌کنن
        visibilityMap.put(ARMOR_UNDAMAGED_1, false);
        visibilityMap.put(ARMOR_UNDAMAGED_2, false);
        visibilityMap.put(ARMOR_DAMAGED_1, false);
        visibilityMap.put(ARMOR_DAMAGED_2, false);
        visibilityMap.put(ARMOR_HEAVY_DAMAGED_1, false);
        visibilityMap.put(ARMOR_HEAVY_DAMAGED_2, false);
        
        pamPlayer.loadSync(EXPLODEONUT_PAM);
    }

    public void render(SpriteBatch batch) {
        if (isDead) return;
        stateTime += Gdx.graphics.getDeltaTime();

        if (isExplosionPlaying) {
            pamPlayer.draw(batch, currentExplosionPam, "animation", stateTime, x - 40, y - 40, true, null);
            explosionTimer += Gdx.graphics.getDeltaTime();
            if (explosionTimer > 2.0f) { 
                isExplosionPlaying = false; 
                isDead = true; 
            }
            return;
        }
        
        if (isPlantExploded) return;
        
        updateArmorVisibility();
        String clip = hasArmor ? "plantfood" : "idle";
        pamPlayer.draw(batch, EXPLODEONUT_PAM, clip, stateTime, x - 40, y - 40, true, visibilityMap);
    }

    private void updateArmorVisibility() {
        visibilityMap.put(ARMOR_UNDAMAGED_1, false);
        visibilityMap.put(ARMOR_UNDAMAGED_2, false);
        visibilityMap.put(ARMOR_DAMAGED_1, false);
        visibilityMap.put(ARMOR_DAMAGED_2, false);
        visibilityMap.put(ARMOR_HEAVY_DAMAGED_1, false);
        visibilityMap.put(ARMOR_HEAVY_DAMAGED_2, false);
        
        if (!hasArmor || isArmorExploded) return;
        
        float p = armorHealth / 1000;
        if (p > 0.6f) { 
            visibilityMap.put(ARMOR_UNDAMAGED_1, true); 
            visibilityMap.put(ARMOR_UNDAMAGED_2, true); 
        } else if (p > 0.3f) { 
            visibilityMap.put(ARMOR_DAMAGED_1, true); 
            visibilityMap.put(ARMOR_DAMAGED_2, true); 
        } else if (p > 0) { 
            visibilityMap.put(ARMOR_HEAVY_DAMAGED_1, true); 
            visibilityMap.put(ARMOR_HEAVY_DAMAGED_2, true); 
        }
    }

    public void takeDamage(float dmg) {
        if (isDead || isPlantExploded) return;
        
        if (hasArmor && !isArmorExploded) {
            armorHealth -= dmg;
            if (armorHealth <= 0) {
                armorHealth = 0; 
                isArmorExploded = true; 
                hasArmor = false;
                isExplosionPlaying = true; 
                currentExplosionPam = ARMOR_EXPLOSION_PAM;
                pamPlayer.loadSync(currentExplosionPam); 
                explosionTimer = 0;
            }
            return;
        }
        
        health -= dmg;
        if (health <= 0) {
            isPlantExploded = true;
            isExplosionPlaying = true; 
            currentExplosionPam = PLANT_EXPLOSION_PAM;
            pamPlayer.loadSync(currentExplosionPam); 
            explosionTimer = 0;
        }
    }

    public void applyPlantFood() {
        if (hasArmor || isArmorExploded) return;
        hasArmor = true; 
        armorHealth = 1000;
    }
}