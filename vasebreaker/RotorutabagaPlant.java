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

public class RotorutabagaPlant implements Plant {
    private int col, row;
    private float x, y;
    private boolean dead;
    private float health = Constants.ROTORUTABAGA_HEALTH;
    private float stateTime;
    private float shootTimer;
    private float shootInterval = Constants.ROTORUTABAGA_ACTION_INTERVAL;
    private String pamPath = Constants.ROTORUTABAGA_PAM;
    private PamPlayer pamPlayer;
    private EffectAdder effectAdder;
    private Random random = new Random();

    private List<ZombieInstance> basicZombies;
    private List<GargantuarZombie> gargantuars;
    private List<ImpZombie> imps;

    // ===== اضافه شده: ذخیره‌ی لیست هدف از shoot() =====
    private List<? extends Object> normalTargets;
    private PamPlayer normalPamPlayer;
    private List<? extends Object> plantFoodTargets;
    private PamPlayer plantFoodPamPlayer;

    private boolean hasPlantFood;
    private float plantFoodTimer;
    private boolean plantFoodInitialFired = false;
    private static final float PLANTFOOD_DURATION = 2.0f;
    private float plantFoodShootTimer;
    private static final float PLANTFOOD_SHOOT_INTERVAL = 0.1f;

    private boolean isAttacking;
    private float attackStateTime;

    private List<RotorutabagaProjectile> activeProjectiles = new ArrayList<>();

    public RotorutabagaPlant(int col, int row, PamPlayer pamPlayer, EffectAdder effectAdder,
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

            if (!plantFoodInitialFired && plantFoodTimer >= Constants.ROTORUTABAGA_PLANTFOOD_FRAME_TIME) {
                firePlantFoodProjectiles();
                plantFoodInitialFired = true;
                plantFoodShootTimer = 0;
            }

            if (plantFoodInitialFired) {
                plantFoodShootTimer += delta;
                if (plantFoodShootTimer >= PLANTFOOD_SHOOT_INTERVAL) {
                    firePlantFoodProjectiles();
                    plantFoodShootTimer = 0;
                }
            }

            if (plantFoodTimer >= Constants.ROTORUTABAGA_PLANTFOOD_DURATION) {
                hasPlantFood = false;
                plantFoodTimer = 0;
                plantFoodInitialFired = false;
                plantFoodShootTimer = 0;
                plantFoodTargets = null;
                plantFoodPamPlayer = null;
            }
        }

        if (!hasPlantFood) {
            shootTimer += delta;
        }

        if (isAttacking) {
            attackStateTime += delta;
            if (attackStateTime >= Constants.ROTORUTABAGA_ATTACK_FRAME_TIME) {
                fireNormalProjectiles();
                isAttacking = false;
                attackStateTime = 0;
            }
        }

        for (int i = activeProjectiles.size() - 1; i >= 0; i--) {
            RotorutabagaProjectile p = activeProjectiles.get(i);
            p.update(delta);
            if (p.isFinished()) {
                activeProjectiles.remove(i);
            }
        }
    }

    @Override
    public void render(SpriteBatch batch) {
        if (dead) return;
        String clip;
        if (hasPlantFood) {
            clip = "plantfood_on";
        } else if (isAttacking) {
            clip = "attack";
        } else {
            clip = "idle";
        }

        float clipStateTime;
        if (hasPlantFood) {
            clipStateTime = plantFoodTimer;
        } else if (isAttacking) {
            clipStateTime = attackStateTime;
        } else {
            clipStateTime = stateTime;
        }

        pamPlayer.draw(batch, pamPath, clip, clipStateTime, x + 5, y - 86f, true, null);

        for (RotorutabagaProjectile p : activeProjectiles) {
            p.render(batch);
        }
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
            // ===== ذخیره‌ی لیست هدف =====
            normalTargets = targets;
            normalPamPlayer = pamPlayer;
        }
    }

    @Override
    public void applyPlantFood(List<? extends Object> targets, PamPlayer pamPlayer) {
        if (dead || hasPlantFood) return;
        hasPlantFood = true;
        plantFoodTimer = 0;
        plantFoodInitialFired = false;
        plantFoodShootTimer = 0;
        plantFoodTargets = targets;
        plantFoodPamPlayer = pamPlayer;
        effectAdder.addEffect(x, y, Constants.PLANTFOOD_FX_PAM, "plantfood");
    }

    // ===== استفاده از normalTargets اگر موجود باشد =====
    private List<Object> getAllTargets() {
        // اولویت با لیستی که از shoot() آمده
        if (normalTargets != null && !normalTargets.isEmpty()) {
            return new ArrayList<>(normalTargets);
        }
        // در غیر این صورت از لیست‌های داخلی استفاده کن
        List<Object> targets = new ArrayList<>();
        targets.addAll(basicZombies);
        targets.addAll(gargantuars);
        targets.addAll(imps);
        return targets;
    }

    private void fireNormalProjectiles() {
        List<? extends Object> targets = getAllTargets();
        createProjectile(Constants.RR_OFFSET_NE_X, Constants.RR_OFFSET_NE_Y, Constants.RR_SLOPE_NE, false, targets);
        createProjectile(Constants.RR_OFFSET_NW_X, Constants.RR_OFFSET_NW_Y, Constants.RR_SLOPE_NW, false, targets);
        createProjectile(Constants.RR_OFFSET_SE_X, Constants.RR_OFFSET_SE_Y, Constants.RR_SLOPE_SE, false, targets);
        createProjectile(Constants.RR_OFFSET_SW_X, Constants.RR_OFFSET_SW_Y, Constants.RR_SLOPE_SW, false, targets);
    }

    private void firePlantFoodProjectiles() {
        List<? extends Object> targets = (plantFoodTargets != null) ? plantFoodTargets : getAllTargets();
        createProjectile(Constants.RR_PF_OFFSET_NE_X, Constants.RR_PF_OFFSET_NE_Y, Constants.RR_PF_SLOPE_NE, true, targets);
        createProjectile(Constants.RR_PF_OFFSET_NW_X, Constants.RR_PF_OFFSET_NW_Y, Constants.RR_PF_SLOPE_NW, true, targets);
        createProjectile(Constants.RR_PF_OFFSET_SE_X, Constants.RR_PF_OFFSET_SE_Y, Constants.RR_PF_SLOPE_SE, true, targets);
        createProjectile(Constants.RR_PF_OFFSET_SW_X, Constants.RR_PF_OFFSET_SW_Y, Constants.RR_PF_SLOPE_SW, true, targets);
    }

    private void createProjectile(float offsetX, float offsetY, float slope, boolean isPlantFood, List<? extends Object> targets) {
        float startX = x + offsetX;
        float startY = TileUtils.getTileCenterY(row) - 45;
        float dxSign = (offsetX > 0) ? 1 : -1;

        RotorutabagaProjectile proj = new RotorutabagaProjectile(
                startX, startY, slope, isPlantFood,
                targets,
                pamPlayer, effectAdder, dxSign
        );
        activeProjectiles.add(proj);
    }
}