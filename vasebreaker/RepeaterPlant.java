package Ap.Sut.vasebreaker;

import Ap.Sut.entities.ZombieInstance;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import pvz.libpvz.pam.PamPlayer;

import java.util.ArrayList;
import java.util.List;

import Ap.Sut.util.Constants;
import Ap.Sut.util.TileUtils;

public class RepeaterPlant implements Plant {
    private int col, row;
    private float x, y;
    private boolean dead;
    private float health = Constants.REPEATER_HEALTH;
    private float stateTime;
    private float shootTimer;
    private float shootInterval = Constants.REPEATER_ACTION_INTERVAL;
    private String pamPath = Constants.REPEATER_PAM;
    private PamPlayer pamPlayer;
    private EffectAdder effectAdder;

    // سه لیست جداگانه زامبی
    private List<ZombieInstance> basicZombies;
    private List<GargantuarZombie> gargantuars;
    private List<ImpZombie> imps;

    // سیستم پلنت فود
    private boolean hasPlantFood;
    private float plantFoodTimer;
    private static final float PLANTFOOD_DURATION = 2.0f;
    private float plantFoodShootTimer;
    private static final float PLANTFOOD_SHOOT_INTERVAL = 0.1f;
    private List<? extends Object> plantFoodTargets;
    private PamPlayer plantFoodPamPlayer;

    // سیستم حمله عادی
    private boolean isAttacking;
    private float attackStateTime;
    private static final float ATTACK_FRAME_TIME = Constants.REPEATER_ATTACK_FRAME_TIME;

    // پرتابه‌ها
    private List<PeaProjectile> activeProjectiles = new ArrayList<>();
    private List<GiantPeaProjectile> giantProjectiles = new ArrayList<>();

    // اهداف برای حمله عادی
    private List<? extends Object> normalTargets;
    private PamPlayer normalPamPlayer;

    public RepeaterPlant(int col, int row, PamPlayer pamPlayer, EffectAdder effectAdder,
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
                fireProjectile(true, plantFoodTargets, plantFoodPamPlayer);
                plantFoodShootTimer = 0;
            }

            if (plantFoodTimer >= PLANTFOOD_DURATION) {
                hasPlantFood = false;
                plantFoodTimer = 0;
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
            if (attackStateTime >= ATTACK_FRAME_TIME) {
                fireProjectile(false, normalTargets, normalPamPlayer);
                isAttacking = false;
                attackStateTime = 0;
                normalTargets = null;
                normalPamPlayer = null;
            }
        }

        for (int i = activeProjectiles.size() - 1; i >= 0; i--) {
            PeaProjectile p = activeProjectiles.get(i);
            p.update(delta);
            if (p.isFinished()) {
                activeProjectiles.remove(i);
            }
        }

        for (int i = giantProjectiles.size() - 1; i >= 0; i--) {
            GiantPeaProjectile g = giantProjectiles.get(i);
            g.update(delta);
            if (g.isFinished()) {
                giantProjectiles.remove(i);
            }
        }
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
        float clipStateTime = isAttacking ? attackStateTime : (hasPlantFood ? plantFoodTimer : stateTime);
        pamPlayer.draw(batch, pamPath, clip, clipStateTime, x + 5, y - 86f, true, null);

        for (PeaProjectile p : activeProjectiles) {
            p.render(batch);
        }
        for (GiantPeaProjectile g : giantProjectiles) {
            g.render(batch);
        }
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
        effectAdder.addEffect(x, y, Constants.PLANTFOOD_FX_PAM, "plantfood");
    }

    private void fireProjectile(boolean isPlantFood, List<? extends Object> targets, PamPlayer pamPlayer) {
        // ===== ساخت لیست ترکیبی از همه‌ی زامبی‌ها =====
        List<Object> allTargets = new ArrayList<>();
        if (targets != null) {
            allTargets.addAll(targets);
        } else {
            allTargets.addAll(basicZombies);
            allTargets.addAll(gargantuars);
            allTargets.addAll(imps);
        }

        float startX = x + Constants.REPEATER_PEA_OFFSET_X;
        float startY = y + Constants.REPEATER_PEA_OFFSET_Y;

        PeaProjectile p1 = new PeaProjectile(startX, startY, row, allTargets, pamPlayer, isPlantFood, effectAdder);
        PeaProjectile p2 = new PeaProjectile(startX + 10, startY, row, allTargets, pamPlayer, isPlantFood, effectAdder);
        activeProjectiles.add(p1);
        activeProjectiles.add(p2);
    }

    // ================================================================
    // کلاس داخلی برای پرتابه غول‌پیکر
    // ================================================================
    private class GiantPeaProjectile {
        private float x, y;
        private int lane;
        private float speed = 300f;
        private boolean finished = false;
        private String pamPath = Constants.GIANT_PEA_PAM;
        private PamPlayer pamPlayer;
        private List<ZombieInstance> basicZombies;
        private List<GargantuarZombie> gargantuars;
        private List<ImpZombie> imps;
        private float stateTime = 0;
        private EffectAdder effectAdder;
        private float damage = 400;

        public GiantPeaProjectile(float startX, float startY, int lane,
                                  List<ZombieInstance> basicZombies,
                                  List<GargantuarZombie> gargantuars,
                                  List<ImpZombie> imps,
                                  PamPlayer pamPlayer, EffectAdder effectAdder) {
            this.x = startX;
            this.y = startY;
            this.lane = lane;
            this.basicZombies = basicZombies;
            this.gargantuars = gargantuars;
            this.imps = imps;
            this.pamPlayer = pamPlayer;
            this.effectAdder = effectAdder;
            pamPlayer.loadSync(pamPath);
        }

        public void update(float delta) {
            if (finished) return;
            stateTime += delta;
            x += speed * delta;

            // برخورد با زامبی‌های معمولی
            for (ZombieInstance z : basicZombies) {
                if (!z.isDead && !z.isDying && z.lane == lane && Math.abs(z.x - x) < 20) {
                    z.takeDamage(damage);
                    effectAdder.addEffect(x, y, Constants.SPLAT_GIANTPEA_PAM, "animation");
                    finished = true;
                    return;
                }
            }
            // برخورد با غول‌ها
            for (GargantuarZombie g : gargantuars) {
                if (!g.isDead && !g.isDying && g.lane == lane && Math.abs(g.x - x) < 20) {
                    g.takeDamage(damage);
                    effectAdder.addEffect(x, y, Constants.SPLAT_GIANTPEA_PAM, "animation");
                    finished = true;
                    return;
                }
            }
            // برخورد با ایمپ‌ها
            for (ImpZombie imp : imps) {
                if (!imp.isDead && !imp.isDying && imp.lane == lane && Math.abs(imp.x - x) < 20) {
                    imp.takeDamage(damage);
                    effectAdder.addEffect(x, y, Constants.SPLAT_GIANTPEA_PAM, "animation");
                    finished = true;
                    return;
                }
            }

            if (x > Constants.WORLD_WIDTH + 50) {
                finished = true;
            }
        }

        public void render(SpriteBatch batch) {
            if (finished) return;
            pamPlayer.draw(batch, pamPath, "animation", stateTime, x - 40, y - 40, false, null);
        }

        public boolean isFinished() {
            return finished;
        }
    }
}