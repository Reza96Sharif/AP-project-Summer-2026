package Ap.Sut.vasebreaker;

import Ap.Sut.entities.ZombieInstance;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import pvz.libpvz.pam.PamPlayer;

import java.util.ArrayList;
import java.util.List;

import Ap.Sut.util.Constants;
import Ap.Sut.util.TileUtils;

public class MegagatlingPlant implements Plant {
    private int col, row;
    private float x, y;
    private boolean dead;
    private float health = Constants.MEGAGATLING_HEALTH;
    private float stateTime;
    private float shootTimer;
    private float shootInterval = Constants.MEGAGATLING_ACTION_INTERVAL;
    private String pamPath = Constants.MEGAGATLING_PAM;
    private PamPlayer pamPlayer;
    private EffectAdder effectAdder;

    private List<ZombieInstance> basicZombies;
    private List<GargantuarZombie> gargantuars;
    private List<ImpZombie> imps;

    // سیستم حمله عادی (۴ تیر سریع)
    private boolean isAttacking = false;
    private float attackStateTime = 0;
    private int shotsFired = 0;

    // سیستم پلنت‌فود (رگبار + ۴ تیر غول‌پیکر)
    private boolean hasPlantFood = false;
    private float plantFoodTimer = 0;
    private float plantFoodShootTimer = 0;
    private int giantShotsFired = 0;
    private static final float PLANTFOOD_SHOOT_INTERVAL = 0.05f;
    private static final float PLANTFOOD_DURATION = 2.0f;

    private List<MegagatlingProjectile> activeProjectiles = new ArrayList<>();

    public MegagatlingPlant(int col, int row, PamPlayer pamPlayer, EffectAdder effectAdder,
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

        // ===== پلنت‌فود =====
        if (hasPlantFood) {
            plantFoodTimer += delta;
            plantFoodShootTimer += delta;

            // شلیک رگباری
            if (plantFoodShootTimer >= PLANTFOOD_SHOOT_INTERVAL) {
                fireProjectile(false);
                plantFoodShootTimer = 0;
            }

            // شلیک ۴ تیر غول‌پیکر در ثانیه‌ی 0.07
            if (giantShotsFired < 4 && plantFoodTimer >= Constants.MEGAGATLING_PLANTFOOD_TIME + giantShotsFired * 0.1f) {
                fireProjectile(true);
                giantShotsFired++;
            }

            // پایان پلنت‌فود
            if (plantFoodTimer >= PLANTFOOD_DURATION) {
                hasPlantFood = false;
                plantFoodTimer = 0;
                plantFoodShootTimer = 0;
                giantShotsFired = 0;
            }
        }

        // ===== تایمر شلیک عادی =====
        if (!hasPlantFood) {
            shootTimer += delta;
        }

        // ===== حمله عادی: ۴ تیر سریع =====
        if (isAttacking) {
            attackStateTime += delta;

            // در هر 0.1 ثانیه یک تیر (۴ تیر در 0.53 ثانیه)
            if (shotsFired < 4 && attackStateTime >= Constants.MEGAGATLING_PLANTFOOD_TIME + shotsFired * 0.1f) {
                fireProjectile(false);
                shotsFired++;
            }

            if (shotsFired >= 4) {
                isAttacking = false;
                attackStateTime = 0;
                shotsFired = 0;
            }
        }

        // ===== شروع حمله عادی =====
        if (!isAttacking && !hasPlantFood && shootTimer >= shootInterval && hasZombiesInLane()) {
            shootTimer = 0;
            isAttacking = true;
            attackStateTime = 0;
            shotsFired = 0;
        }

        // ===== به‌روزرسانی پرتابه‌ها =====
        for (int i = activeProjectiles.size() - 1; i >= 0; i--) {
            MegagatlingProjectile p = activeProjectiles.get(i);
            p.update(delta);
            if (p.isFinished()) activeProjectiles.remove(i);
        }
    }

    private void fireProjectile(boolean isGiant) {
        float offsetX = isGiant ? Constants.MEGAGATLING_PF_OFFSET_X : Constants.MEGAGATLING_ATTACK_OFFSET_X;
        float offsetY = isGiant ? Constants.MEGAGATLING_PF_OFFSET_Y : Constants.MEGAGATLING_ATTACK_OFFSET_Y;
        float damage = isGiant ? Constants.MEGAGATLING_PLANTFOOD_DAMAGE : Constants.MEGAGATLING_DAMAGE;

        float startX = x + offsetX;
        float startY = y + offsetY;
        MegagatlingProjectile proj = new MegagatlingProjectile(startX, startY, row, damage, isGiant,
                basicZombies, gargantuars, imps, pamPlayer, effectAdder);
        activeProjectiles.add(proj);
    }

    @Override
    public void render(SpriteBatch batch) {
        if (dead) return;
        String clip;
        if (hasPlantFood) clip = "plantfood";
        else if (isAttacking) clip = "attack";
        else clip = "idle";

        float clipStateTime = isAttacking ? attackStateTime : (hasPlantFood ? plantFoodTimer : stateTime);
        pamPlayer.draw(batch, pamPath, clip, clipStateTime, x + 5, y - 86f, true, null);

        for (MegagatlingProjectile p : activeProjectiles) p.render(batch);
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
        plantFoodShootTimer = 0;
        giantShotsFired = 0;
        isAttacking = false;
        effectAdder.addEffect(x, y, Constants.PLANTFOOD_FX_PAM, "plantfood");
    }
}