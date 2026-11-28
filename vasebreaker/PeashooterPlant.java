package Ap.Sut.vasebreaker;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import pvz.libpvz.pam.PamPlayer;

import java.util.ArrayList;
import java.util.List;

import Ap.Sut.util.Constants;
import Ap.Sut.util.TileUtils;

public class PeashooterPlant implements Plant {
    private int col, row;
    private float x, y;
    private boolean dead;
    private float health = 300, maxHealth = 300;
    private float stateTime;
    private float shootTimer;
    private float shootInterval = 1.5f;
    private String pamPath = Constants.PEASHOOTER_PAM;
    private PamPlayer pamPlayer;
    private EffectAdder effectAdder;

    private boolean hasPlantFood;
    private float plantFoodTimer;
    private static final float PLANTFOOD_DURATION = 2.0f;
    private float plantFoodShootTimer;
    private static final float PLANTFOOD_SHOOT_INTERVAL = 0.15f;
    private List<? extends Object> plantFoodTargets;
    private PamPlayer plantFoodPamPlayer;

    private boolean isAttacking;
    private float attackStateTime;
    private static final float ATTACK_FRAME_TIME = 0.53f;

    private List<PeaProjectile> activeProjectiles = new ArrayList<>();
    private List<? extends Object> normalTargets;
    private PamPlayer normalPamPlayer;

    public PeashooterPlant(int col, int row, PamPlayer pamPlayer, EffectAdder effectAdder) {
        this.col = col; this.row = row;
        this.x = TileUtils.getTileCenterX(col);
        this.y = TileUtils.getTileCenterY(row);
        this.pamPlayer = pamPlayer;
        this.effectAdder = effectAdder;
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
                fireProjectile(true, plantFoodTargets, plantFoodPamPlayer);
                plantFoodShootTimer = 0;
            }
            if (plantFoodTimer >= PLANTFOOD_DURATION) {
                hasPlantFood = false;
                plantFoodTimer = 0; plantFoodShootTimer = 0;
                plantFoodTargets = null; plantFoodPamPlayer = null;
            }
        }

        if (!hasPlantFood) shootTimer += delta;

        if (isAttacking) {
            attackStateTime += delta;
            if (attackStateTime >= ATTACK_FRAME_TIME) {
                fireProjectile(false, normalTargets, normalPamPlayer);
                isAttacking = false; attackStateTime = 0;
                normalTargets = null; normalPamPlayer = null;
            }
        }

        for (int i = activeProjectiles.size() - 1; i >= 0; i--) {
            PeaProjectile p = activeProjectiles.get(i);
            p.update(delta);
            if (p.isFinished()) activeProjectiles.remove(i);
        }
    }

    @Override
    public void render(SpriteBatch batch) {
        if (dead) return;
        String clip;
        if (hasPlantFood) clip = "plantfood";
        else if (isAttacking) clip = "attack";
        else clip = "idle";
        pamPlayer.draw(batch, pamPath, clip, stateTime, x + 5, y - 86f, true, null);
        for (PeaProjectile p : activeProjectiles) p.render(batch);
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
        if (dead || hasPlantFood) return;
        if (shootTimer >= shootInterval && !isAttacking) {
            shootTimer = 0;
            isAttacking = true; attackStateTime = 0;
            normalTargets = targets; normalPamPlayer = pamPlayer;
        }
    }

    @Override
    public void applyPlantFood(List<? extends Object> targets, PamPlayer pamPlayer) {
        if (dead || hasPlantFood) return;
        hasPlantFood = true;
        plantFoodTimer = 0; plantFoodShootTimer = 0;
        plantFoodTargets = targets; plantFoodPamPlayer = pamPlayer;
        // ===== اضافه شدن افکت پلنت فود =====
        effectAdder.addEffect(x, y, Constants.PLANTFOOD_FX_PAM, "plantfood");
    }

    private void fireProjectile(boolean isPlantFood, List<? extends Object> targets, PamPlayer pamPlayer) {
        float startX = x + Constants.PEA_OFFSET_X;
        float startY = y + Constants.PEA_OFFSET_Y;
        PeaProjectile projectile = new PeaProjectile(startX, startY, row, targets, pamPlayer, isPlantFood, effectAdder);
        activeProjectiles.add(projectile);
    }
}