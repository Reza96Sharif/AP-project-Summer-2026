package Ap.Sut.vasebreaker;

import Ap.Sut.entities.ZombieInstance;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import pvz.libpvz.pam.PamPlayer;

import java.util.ArrayList;
import java.util.List;

import Ap.Sut.util.Constants;
import Ap.Sut.util.TileUtils;

public class FirePeashooterPlant implements Plant {
    private int col, row;
    private float x, y;
    private boolean dead;
    private float health = Constants.FIREPEASHOOTER_HEALTH;
    private float stateTime;
    private float shootTimer;
    private float shootInterval = Constants.FIREPEASHOOTER_ACTION_INTERVAL;
    private String pamPath = Constants.FIREPEASHOOTER_PAM;
    private PamPlayer pamPlayer;
    private EffectAdder effectAdder;

    private List<ZombieInstance> basicZombies;
    private List<GargantuarZombie> gargantuars;
    private List<ImpZombie> imps;

    private List<LineEffect> lineEffects = new ArrayList<>();

    private boolean isAttacking = false;
    private float attackStateTime = 0;

    private boolean hasPlantFood = false;
    private float plantFoodTimer = 0;
    private float plantFoodShootTimer = 0;
    private static final float PLANTFOOD_SHOOT_INTERVAL = 0.08f;
    private static final float PLANTFOOD_DURATION = 2.0f;

    private List<FirePeaProjectile> activeProjectiles = new ArrayList<>();

    public FirePeashooterPlant(int col, int row, PamPlayer pamPlayer, EffectAdder effectAdder,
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

    private void addFireEffect() {
        float startX = TileUtils.getTileX(Constants.VASE_START_COL);
        float width = Constants.FIREPEASHOOTER_FIRE_WIDTH;
        float height = Constants.FIREPEASHOOTER_FIRE_HEIGHT;
        float effectY = y + Constants.FIREPEASHOOTER_FIRE_Y_OFFSET;

        // استفاده از سازنده تک‌فاز با کلیپ "idle"
        LineEffect effect = new LineEffect(startX, effectY, width, height,
                Constants.FIREPEASHOOTER_FIRE_PAM, pamPlayer,
                "idle", "idle");
        lineEffects.add(effect);
    }

    @Override
    public void update(float delta) {
        if (dead) return;
        stateTime += delta;

        if (hasPlantFood) {
            plantFoodTimer += delta;
            plantFoodShootTimer += delta;

            if (plantFoodShootTimer >= PLANTFOOD_SHOOT_INTERVAL) {
                fireProjectile(Constants.FIREPEASHOOTER_PF_OFFSET_X, Constants.FIREPEASHOOTER_PF_OFFSET_Y, true);
                plantFoodShootTimer = 0;
            }

            if (plantFoodTimer >= PLANTFOOD_DURATION) {
                hasPlantFood = false;
                plantFoodTimer = 0;
                plantFoodShootTimer = 0;
            }
        }

        if (!hasPlantFood) {
            shootTimer += delta;
        }

        if (isAttacking) {
            attackStateTime += delta;
            if (attackStateTime >= Constants.FIREPEASHOOTER_ATTACK_TIME) {
                fireProjectile(Constants.FIREPEASHOOTER_ATTACK_OFFSET_X, Constants.FIREPEASHOOTER_ATTACK_OFFSET_Y, false);
                addFireEffect();
                isAttacking = false;
                attackStateTime = 0;
            }
        }

        if (!isAttacking && !hasPlantFood && shootTimer >= shootInterval && hasZombiesInLane()) {
            shootTimer = 0;
            isAttacking = true;
            attackStateTime = 0;
        }

        for (int i = lineEffects.size() - 1; i >= 0; i--) {
            LineEffect e = lineEffects.get(i);
            e.update(delta);
            if (e.isFinished()) lineEffects.remove(i);
        }
        for (int i = activeProjectiles.size() - 1; i >= 0; i--) {
            FirePeaProjectile p = activeProjectiles.get(i);
            p.update(delta);
            if (p.isFinished()) activeProjectiles.remove(i);
        }
    }

    private void fireProjectile(float offsetX, float offsetY, boolean isPlantFood) {
        float startX = x + offsetX;
        float startY = y + offsetY;
        float dmg = isPlantFood ? Constants.FIREPEASHOOTER_PLANTFOOD_DAMAGE : Constants.FIREPEASHOOTER_DAMAGE;
        FirePeaProjectile proj = new FirePeaProjectile(startX, startY, row, dmg, basicZombies, gargantuars, imps, pamPlayer, effectAdder);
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

        for (LineEffect e : lineEffects) e.render(batch);
        for (FirePeaProjectile p : activeProjectiles) p.render(batch);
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
        isAttacking = false;
        effectAdder.addEffect(x, y, Constants.PLANTFOOD_FX_PAM, "plantfood");
        addFireEffect();
    }
}