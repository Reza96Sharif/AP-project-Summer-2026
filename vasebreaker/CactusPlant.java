package Ap.Sut.vasebreaker;

import Ap.Sut.entities.ZombieInstance;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import pvz.libpvz.pam.PamPlayer;

import java.util.ArrayList;
import java.util.List;

import Ap.Sut.util.Constants;
import Ap.Sut.util.TileUtils;

public class CactusPlant implements Plant {
    private int col, row;
    private float x, y;
    private boolean dead;
    private float health = Constants.CACTUS_HEALTH;
    private float stateTime;
    private float shootTimer;
    private float shootInterval = Constants.CACTUS_ACTION_INTERVAL;
    private String pamPath = Constants.CACTUS_PAM;
    private PamPlayer pamPlayer;
    private EffectAdder effectAdder;

    private List<ZombieInstance> basicZombies;
    private List<GargantuarZombie> gargantuars;
    private List<ImpZombie> imps;

    private boolean isAttacking = false;
    private float attackStateTime = 0;

    // ===== سیستم پلنت فود با دو شلیک =====
    private boolean hasPlantFood = false;
    private float plantFoodTimer = 0;
    private boolean pfFired1 = false;
    private boolean pfFired2 = false;
    private static final float PLANTFOOD_DURATION = 2.0f;

    private List<CactusProjectile> activeProjectiles = new ArrayList<>();

    public CactusPlant(int col, int row, PamPlayer pamPlayer, EffectAdder effectAdder,
                       List<ZombieInstance> basicZombies,
                       List<GargantuarZombie> gargantuars,
                       List<ImpZombie> imps) {
        this.col = col;
        this.row = row;
        this.x = TileUtils.getTileCenterX(col);
        this.y = TileUtils.getTileCenterY(row);
        this.pamPlayer = pamPlayer;
        this.effectAdder = effectAdder;
        this.basicZombies = basicZombies;
        this.gargantuars = gargantuars;
        this.imps = imps;
        this.dead = false;
        pamPlayer.loadSync(pamPath);
    }

    private boolean hasZombiesInLane() {
        for (ZombieInstance z : basicZombies) if (!z.isDead && !z.isDying && z.lane == row) return true;
        for (GargantuarZombie g : gargantuars) if (!g.isDead && !g.isDying && g.lane == row) return true;
        for (ImpZombie imp : imps) if (!imp.isDead && !imp.isDying && imp.lane == row) return true;
        return false;
    }

    @Override
    public void update(float delta) {
        if (dead) return;
        stateTime += delta;

        // ===== مدیریت پلنت فود =====
        if (hasPlantFood) {
            plantFoodTimer += delta;

            // شلیک اول در 0.5
            if (!pfFired1 && plantFoodTimer >= 0.5f) {
                fireProjectile(true);
                pfFired1 = true;
            }

            // شلیک دوم در 1.5 (هماهنگ با انیمیشن دوم)
            if (!pfFired2 && plantFoodTimer >= 1.5f) {
                fireProjectile(true);
                pfFired2 = true;
            }

            // پایان پلنت فود
            if (plantFoodTimer >= PLANTFOOD_DURATION) {
                hasPlantFood = false;
                plantFoodTimer = 0;
                pfFired1 = false;
                pfFired2 = false;
            }
        }

        // ===== تایمر شلیک عادی =====
        if (!hasPlantFood) {
            shootTimer += delta;
        }

        // ===== حمله عادی =====
        if (isAttacking) {
            attackStateTime += delta;
            if (attackStateTime >= Constants.CACTUS_ATTACK_TIME) {
                fireProjectile(false);
                isAttacking = false;
                attackStateTime = 0;
            }
        }

        // ===== شروع حمله عادی =====
        if (!isAttacking && !hasPlantFood && shootTimer >= shootInterval && hasZombiesInLane()) {
            shootTimer = 0;
            isAttacking = true;
            attackStateTime = 0;
        }

        // ===== به‌روزرسانی پرتابه‌ها =====
        for (int i = activeProjectiles.size() - 1; i >= 0; i--) {
            CactusProjectile p = activeProjectiles.get(i);
            p.update(delta);
            if (p.isFinished()) activeProjectiles.remove(i);
        }
    }

    private void fireProjectile(boolean isPlantFood) {
        float startX = x + (isPlantFood ? Constants.CACTUS_PF_OFFSET_X : Constants.CACTUS_ATTACK_OFFSET_X);
        float startY = y + (isPlantFood ? Constants.CACTUS_PF_OFFSET_Y : Constants.CACTUS_ATTACK_OFFSET_Y);
        String pamPath = isPlantFood ? Constants.CACTUS_PROJECTILE_PLANTFOOD_PAM : Constants.CACTUS_PROJECTILE_PAM;
        float damage = isPlantFood ? Constants.CACTUS_PLANTFOOD_DAMAGE : Constants.CACTUS_DAMAGE;

        pamPlayer.loadSync(pamPath);
        CactusProjectile proj = new CactusProjectile(startX, startY, row, damage, isPlantFood, pamPath,
                basicZombies, gargantuars, imps, pamPlayer, effectAdder);
        activeProjectiles.add(proj);
    }

    @Override
    public void render(SpriteBatch batch) {
        if (dead) return;
        String clip;
        if (hasPlantFood) clip = "attack_plantfood";
        else if (isAttacking) clip = "attack";
        else clip = "idle";

        float clipStateTime = isAttacking ? attackStateTime : (hasPlantFood ? plantFoodTimer : stateTime);
        pamPlayer.draw(batch, pamPath, clip, clipStateTime, x + 5, y - 86f, true, null);

        for (CactusProjectile p : activeProjectiles) p.render(batch);
    }

    @Override
    public void takeDamage(float dmg) {
        if (dead) return;
        health -= dmg;
        if (health <= 0) { health = 0; dead = true; }
    }

    @Override
    public boolean isDead() { return dead; }
    @Override
    public int getRow() { return row; }
    @Override
    public int getCol() { return col; }

    @Override
    public void shoot(List<? extends Object> targets, PamPlayer pamPlayer) {
        // این گیاه خودش شلیک می‌کند
    }

    @Override
    public void applyPlantFood(List<? extends Object> targets, PamPlayer pamPlayer) {
        if (dead) return;
        hasPlantFood = true;
        plantFoodTimer = 0;
        pfFired1 = false;
        pfFired2 = false;
        isAttacking = false;
        effectAdder.addEffect(x, y, Constants.PLANTFOOD_FX_PAM, "plantfood");
    }
}