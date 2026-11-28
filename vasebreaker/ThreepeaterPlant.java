package Ap.Sut.vasebreaker;

import Ap.Sut.entities.ZombieInstance;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import pvz.libpvz.pam.PamPlayer;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import Ap.Sut.util.Constants;
import Ap.Sut.util.TileUtils;

public class ThreepeaterPlant implements Plant {
    private int col, row;
    private float x, y;
    private boolean dead;
    private float health = 300, maxHealth = 300;
    private float stateTime;
    private float shootTimer;
    private float shootInterval = Constants.THREEPEATER_ACTION_INTERVAL;
    private String pamPath = Constants.THREEPEATER_PAM;
    private PamPlayer pamPlayer;
    private EffectAdder effectAdder;
    private Random random = new Random();

    // لیست‌های داخلی (fallback)
    private List<ZombieInstance> basicZombies;
    private List<GargantuarZombie> gargantuars;
    private List<ImpZombie> imps;

    // لیست کامل هدف‌ها از shoot()
    private List<? extends Object> normalTargets;
    private PamPlayer normalPamPlayer;
    private List<? extends Object> plantFoodTargets;
    private PamPlayer plantFoodPamPlayer;

    private boolean hasPlantFood;
    private float plantFoodTimer;
    private static final float PLANTFOOD_DURATION = 2.0f;
    private float plantFoodShootTimer;
    private static final float PLANTFOOD_SHOOT_INTERVAL = 0.04f;

    private boolean isAttacking;
    private float attackStateTime;
    private int attackStep;

    private List<ThreepeaterProjectile> activeProjectiles = new ArrayList<>();

    public ThreepeaterPlant(int col, int row, PamPlayer pamPlayer, EffectAdder effectAdder,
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

    private List<Object> getAllTargets() {
        List<Object> targets = new ArrayList<>();
        targets.addAll(basicZombies);
        targets.addAll(gargantuars);
        targets.addAll(imps);
        return targets;
    }

    @Override
    public void update(float delta) {
        if (dead) return;
        stateTime += delta;

        // ===== پلنت‌فود =====
        if (hasPlantFood) {
            plantFoodTimer += delta;
            plantFoodShootTimer += delta;
            if (plantFoodShootTimer >= PLANTFOOD_SHOOT_INTERVAL) {
                List<? extends Object> targets = (plantFoodTargets != null) ? plantFoodTargets : getAllTargets();
                firePlantFoodProjectile(targets);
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

        // ===== تایمر شلیک عادی =====
        if (!hasPlantFood) {
            shootTimer += delta;
        }

        // ===== حمله عادی =====
        if (isAttacking) {
            attackStateTime += delta;

            if (attackStep == 0 && attackStateTime >= Constants.THREEPEATER_ATTACK_UPPER_TIME) {
                int targetLane = Math.max(0, row - 1);
                List<? extends Object> targets = (normalTargets != null) ? normalTargets : getAllTargets();
                fireDiagonalProjectile(targetLane, true, targets);
                attackStep = 1;
            }
            if (attackStep == 1 && attackStateTime >= Constants.THREEPEATER_ATTACK_MIDDLE_TIME) {
                List<? extends Object> targets = (normalTargets != null) ? normalTargets : getAllTargets();
                fireDirectProjectile(targets);
                attackStep = 2;
            }
            if (attackStep == 2 && attackStateTime >= Constants.THREEPEATER_ATTACK_LOWER_TIME) {
                int targetLane = Math.min(Constants.ROWS - 1, row + 1);
                List<? extends Object> targets = (normalTargets != null) ? normalTargets : getAllTargets();
                fireDiagonalProjectile(targetLane, false, targets);
                isAttacking = false;
                attackStateTime = 0;
                attackStep = 0;
                normalTargets = null;
                normalPamPlayer = null;
            }
        }

        // ===== به‌روزرسانی پرتابه‌ها =====
        for (int i = activeProjectiles.size() - 1; i >= 0; i--) {
            ThreepeaterProjectile p = activeProjectiles.get(i);
            p.update(delta);
            if (p.isFinished()) {
                activeProjectiles.remove(i);
            }
        }
    }

    private void fireDirectProjectile(List<? extends Object> targets) {
        float startX = x + Constants.TP_MIDDLE_OFFSET_X;
        float startY = y + Constants.TP_MIDDLE_OFFSET_Y;
        ThreepeaterProjectile proj = new ThreepeaterProjectile(startX, startY, row, Constants.THREEPEATER_DAMAGE, false, targets, pamPlayer, effectAdder);
        proj.setDirectPhase();
        activeProjectiles.add(proj);
    }

    private void fireDiagonalProjectile(int targetLane, boolean goingUp, List<? extends Object> targets) {
        float startX, startY;
        if (goingUp) {
            startX = x + Constants.TP_UPPER_OFFSET_X;
            startY = y + Constants.TP_UPPER_OFFSET_Y;
        } else {
            startX = x + Constants.TP_LOWER_OFFSET_X;
            startY = y + Constants.TP_LOWER_OFFSET_Y;
        }
        ThreepeaterProjectile proj = new ThreepeaterProjectile(startX, startY, row, Constants.THREEPEATER_DAMAGE, false, targets, pamPlayer, effectAdder);
        proj.setDiagonalPhase(row, targetLane, goingUp);
        activeProjectiles.add(proj);
    }

    private void firePlantFoodProjectile(List<? extends Object> targets) {
        float startX = x + Constants.TP_PF_MIDDLE_OFFSET_X;
        float startY = y + Constants.TP_PF_MIDDLE_OFFSET_Y;
        ThreepeaterProjectile proj = new ThreepeaterProjectile(startX, startY, row, Constants.THREEPEATER_PLANTFOOD_DAMAGE, true, targets, pamPlayer, effectAdder);
        proj.setPlantFoodSpread((random.nextFloat() - 0.5f) * 400f);
        activeProjectiles.add(proj);
    }

    @Override
    public void render(SpriteBatch batch) {
        if (dead) return;
        String clip;
        if (hasPlantFood) clip = "plantfood";
        else if (isAttacking) clip = "attack";
        else clip = "idle";
        pamPlayer.draw(batch, pamPath, clip, stateTime, x + 5, y - 86f, true, null);
        for (ThreepeaterProjectile p : activeProjectiles) p.render(batch);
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
            attackStep = 0;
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

    // ================================================================
    // کلاس داخلی پرتابه با برخورد swept
    // ================================================================
    private class ThreepeaterProjectile {
        private float x, y;
        private float prevX, prevY;
        private int lane;
        private int targetLane;
        private float damage;
        private boolean isPlantFood;
        private PamPlayer pamPlayer;
        private EffectAdder effectAdder;
        private boolean finished = false;
        private float speed = 300f;
        private float dx, dy;
        private boolean diagonalPhase = false;
        private float diagonalDx, diagonalDy;
        private float targetY;
        private boolean direct = false;
        private boolean hasSpread = false;

        private List<? extends Object> targets;

        public ThreepeaterProjectile(float startX, float startY, int lane, float damage, boolean isPlantFood,
                                     List<? extends Object> targets,
                                     PamPlayer pamPlayer, EffectAdder effectAdder) {
            this.x = startX;
            this.y = startY;
            this.prevX = startX;
            this.prevY = startY;
            this.lane = lane;
            this.damage = damage;
            this.isPlantFood = isPlantFood;
            this.targets = targets;
            this.pamPlayer = pamPlayer;
            this.effectAdder = effectAdder;
            pamPlayer.loadSync(Constants.PEA_PROJECTILE_PAM);
        }

        public void setDirectPhase() {
            this.direct = true;
            this.dx = speed;
            this.dy = 0;
        }

        public void setDiagonalPhase(int startLane, int targetLane, boolean goingUp) {
            this.diagonalPhase = true;
            this.targetLane = targetLane;
            // ===== اصلاح: targetY باید مرکز زامبی باشد، نه بالای کاشی =====
            this.targetY = TileUtils.getTileCenterY(targetLane) - 45;  // مرکز زامبی معمولی
            float horizontalSpeed = speed;
            float dyTarget = targetY - y;
            float horizontalDistance = 200;
            float timeToReach = horizontalDistance / horizontalSpeed;
            float verticalSpeed = dyTarget / timeToReach;
            this.diagonalDx = horizontalSpeed;
            this.diagonalDy = verticalSpeed;
        }

        public void setPlantFoodSpread(float dy) {
            this.hasSpread = true;
            this.dx = speed;
            this.dy = dy;
        }

        public void update(float delta) {
            if (finished) return;
            prevX = x;
            prevY = y;
            if (hasSpread) {
                x += dx * delta;
                y += dy * delta;
            } else if (diagonalPhase) {
                x += diagonalDx * delta;
                y += diagonalDy * delta;
                if (Math.abs(y - targetY) < 2) {
                    y = targetY;
                    diagonalPhase = false;
                    dx = speed;
                    dy = 0;
                }
            } else {
                x += dx * delta;
                y += dy * delta;
            }

            // برخورد swept با همه‌ی زامبی‌ها (بدون محدودیت لاین)
            for (Object obj : targets) {
                if (obj instanceof ZombieInstance) {
                    ZombieInstance z = (ZombieInstance) obj;
                    if (!z.isDead && !z.isDying && isHit(z.x, z.y, 40, 60)) {
                        z.takeDamage(damage);
                        effectAdder.addEffect(x, y, Constants.SPLAT_PEA_PAM, "animation");
                        finished = true;
                        return;
                    }
                } else if (obj instanceof GargantuarZombie) {
                    GargantuarZombie g = (GargantuarZombie) obj;
                    if (!g.isDead && !g.isDying && isHit(g.x, g.y, 80, 120)) {
                        g.takeDamage(damage);
                        effectAdder.addEffect(x, y, Constants.SPLAT_PEA_PAM, "animation");
                        finished = true;
                        return;
                    }
                } else if (obj instanceof ImpZombie) {
                    ImpZombie imp = (ImpZombie) obj;
                    if (!imp.isDead && !imp.isDying && isHit(imp.x, imp.y, 30, 50)) {
                        imp.takeDamage(damage);
                        effectAdder.addEffect(x, y, Constants.SPLAT_PEA_PAM, "animation");
                        finished = true;
                        return;
                    }
                }
            }

            if (x > Constants.WORLD_WIDTH + 50) {
                finished = true;
            }
        }

        private boolean isHit(float zombieX, float zombieY, float zombieW, float zombieH) {
            float projW = 20, projH = 20;
            float minX = Math.min(prevX, x) - projW / 2f;
            float maxX = Math.max(prevX, x) + projW / 2f;
            float minY = Math.min(prevY, y) - projH / 2f;
            float maxY = Math.max(prevY, y) + projH / 2f;

            float zMinX = zombieX - zombieW / 2f;
            float zMaxX = zombieX + zombieW / 2f;
            float zMinY = zombieY - zombieH / 2f;
            float zMaxY = zombieY + zombieH / 2f;

            return (minX <= zMaxX && maxX >= zMinX) && (minY <= zMaxY && maxY >= zMinY);
        }

        public void render(SpriteBatch batch) {
            if (finished) return;
            pamPlayer.draw(batch, Constants.PEA_PROJECTILE_PAM, "animation", 0, x - 20, y - 20, true, null);
        }

        public boolean isFinished() {
            return finished;
        }
    }
}