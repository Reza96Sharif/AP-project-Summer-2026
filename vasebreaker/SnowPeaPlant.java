package Ap.Sut.vasebreaker;

import Ap.Sut.entities.ZombieInstance;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import pvz.libpvz.pam.PamPlayer;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import Ap.Sut.util.Constants;
import Ap.Sut.util.TileUtils;

public class SnowPeaPlant implements Plant {
    private int col, row;
    private float x, y;
    private boolean dead;
    private float health = Constants.SNOWPEA_HEALTH;
    private float stateTime;
    private float shootTimer;
    private float shootInterval = Constants.SNOWPEA_ACTION_INTERVAL;
    private String pamPath = Constants.SNOWPEA_PAM;
    private PamPlayer pamPlayer;
    private EffectAdder effectAdder;
    private Random random = new Random();

    private List<ZombieInstance> basicZombies;
    private List<GargantuarZombie> gargantuars;
    private List<ImpZombie> imps;
    private List<LineEffect> lineEffects = new ArrayList<>();

    private boolean hasPlantFood;
    private float plantFoodTimer;
    private static final float PLANTFOOD_DURATION = 2.0f;
    private float plantFoodShootTimer;
    private static final float PLANTFOOD_SHOOT_INTERVAL = 0.08f;
    private List<? extends Object> plantFoodTargets;
    private PamPlayer plantFoodPamPlayer;

    private boolean isAttacking;
    private float attackStateTime;

    private List<SnowPeaProjectile> activeProjectiles = new ArrayList<>();
    private List<? extends Object> normalTargets;
    private PamPlayer normalPamPlayer;

    public SnowPeaPlant(int col, int row, PamPlayer pamPlayer, EffectAdder effectAdder,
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

    @Override
    public void update(float delta) {
        if (dead) return;
        stateTime += delta;

        if (hasPlantFood) {
            plantFoodTimer += delta;
            plantFoodShootTimer += delta;

            if (plantFoodShootTimer >= PLANTFOOD_SHOOT_INTERVAL) {
                // استفاده از لیست هدف‌های پلنت‌فود اگر موجود باشد
                List<? extends Object> targets = (plantFoodTargets != null) ? plantFoodTargets : getAllTargets();
                fireProjectile(true, targets);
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
            if (attackStateTime >= Constants.SNOWPEA_ATTACK_FRAME_TIME) {
                // استفاده از لیست هدف‌های عادی اگر موجود باشد
                List<? extends Object> targets = (normalTargets != null) ? normalTargets : getAllTargets();
                fireProjectile(false, targets);
                isAttacking = false;
                attackStateTime = 0;
            }
        }

        for (int i = activeProjectiles.size() - 1; i >= 0; i--) {
            SnowPeaProjectile p = activeProjectiles.get(i);
            p.update(delta);
            if (p.isFinished()) {
                activeProjectiles.remove(i);
            }
        }

        for (int i = lineEffects.size() - 1; i >= 0; i--) {
            LineEffect e = lineEffects.get(i);
            e.update(delta);
            if (e.isFinished()) {
                lineEffects.remove(i);
            }
        }
    }

    private void fireProjectile(boolean isPlantFood, List<? extends Object> targets) {
        float offsetX = isPlantFood ? Constants.SNOWPEA_PF_OFFSET_X : Constants.SNOWPEA_ATTACK_OFFSET_X;
        float offsetY = isPlantFood ? Constants.SNOWPEA_PF_OFFSET_Y : Constants.SNOWPEA_ATTACK_OFFSET_Y;
        float startX = x + offsetX;
        float startY = y + offsetY;
        float damage = isPlantFood ? Constants.SNOWPEA_PLANTFOOD_DAMAGE : Constants.SNOWPEA_DAMAGE;
        SnowPeaProjectile proj = new SnowPeaProjectile(startX, startY, row, damage, Constants.SNOWPEA_CHILL_DURATION,
                targets, pamPlayer, effectAdder);
        activeProjectiles.add(proj);
    }

    private List<Object> getAllTargets() {
        List<Object> targets = new ArrayList<>();
        targets.addAll(basicZombies);
        targets.addAll(gargantuars);
        targets.addAll(imps);
        return targets;
    }

    @Override
    public void render(SpriteBatch batch) {
        if (dead) return;
        String clip;
        if (hasPlantFood) {
            clip = "plantfood";
        } else if (isAttacking) {
            clip = "attack";
        } else {
            clip = "idle";
        }
        pamPlayer.draw(batch, pamPath, clip, stateTime, x + 5, y - 86f, true, null);

        for (SnowPeaProjectile p : activeProjectiles) p.render(batch);
        for (LineEffect e : lineEffects) e.render(batch);
    }

    @Override
    public void takeDamage(float dmg) {
        if (dead) return;
        health -= dmg;
        if (health <= 0) {
            health = 0;
            dead = true;
        }
    }

    @Override
    public boolean isDead() { return dead; }
    @Override
    public int getRow() { return row; }
    @Override
    public int getCol() { return col; }

    @Override
    public void shoot(List<? extends Object> targets, PamPlayer pamPlayer) {
        if (dead || hasPlantFood) return;
        if (shootTimer >= shootInterval && !isAttacking) {
            shootTimer = 0;
            isAttacking = true;
            attackStateTime = 0;
            normalTargets = targets;
            normalPamPlayer = pamPlayer;
        }
    }

    @Override
    public void applyPlantFood(List<? extends Object> targets, PamPlayer pamPlayer) {
        if (dead || hasPlantFood) return;
        hasPlantFood = true;
        plantFoodTimer = 0;
        plantFoodShootTimer = 0;
        plantFoodTargets = targets;
        plantFoodPamPlayer = pamPlayer;

        // اعمال کندی به همه‌ی زامبی‌های همان ردیف
        float freezeDuration = Constants.SNOWPEA_CHILL_DURATION * 2.0f;
        for (Object obj : targets) {
            if (obj instanceof ZombieInstance) {
                ZombieInstance z = (ZombieInstance) obj;
                if (!z.isDead && z.lane == row) z.slowTimer = freezeDuration;
            } else if (obj instanceof GargantuarZombie) {
                GargantuarZombie g = (GargantuarZombie) obj;
                if (!g.isDead && g.lane == row) g.slowTimer = freezeDuration;
            } else if (obj instanceof ImpZombie) {
                ImpZombie imp = (ImpZombie) obj;
                if (!imp.isDead && imp.lane == row) imp.slowTimer = freezeDuration;
            }
        }

        // افکت خط یخ
        float startX = TileUtils.getTileX(Constants.VASE_START_COL);
        float width = Constants.SNOWPEA_ICE_WIDTH;
        float height = Constants.SNOWPEA_ICE_HEIGHT;
        float iceY = y + Constants.SNOWPEA_ICE_Y_OFFSET;

        LineEffect lineEffect = new LineEffect(startX, iceY, width, height, Constants.SNOWPEA_PLANTFOOD_PAM, pamPlayer);
        lineEffects.add(lineEffect);

        effectAdder.addEffect(x, y, Constants.PLANTFOOD_FX_PAM, "plantfood");
    }
}