package Ap.Sut.vasebreaker;

import Ap.Sut.entities.ZombieInstance;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import pvz.libpvz.pam.PamPlayer;

import java.util.ArrayList;
import java.util.List;

import Ap.Sut.util.Constants;
import Ap.Sut.util.TileUtils;

public class SplitpeaPlant implements Plant {
    private int col, row;
    private float x, y;
    private boolean dead;
    private float health = Constants.SPLITPEA_HEALTH;
    private float stateTime;
    private float shootTimer;
    private float shootInterval = Constants.SPLITPEA_ACTION_INTERVAL;
    private String pamPath = Constants.SPLITPEA_PAM;
    private PamPlayer pamPlayer;
    private EffectAdder effectAdder;

    // لیست‌های داخلی (برای fallback)
    private List<ZombieInstance> basicZombies;
    private List<GargantuarZombie> gargantuars;
    private List<ImpZombie> imps;

    // لیست هدف از shoot()
    private List<? extends Object> normalTargets;
    private PamPlayer normalPamPlayer;
    private List<? extends Object> plantFoodTargets;
    private PamPlayer plantFoodPamPlayer;

    private int attackType = 0;
    private boolean isAttacking = false;
    private float attackStateTime = 0;
    private boolean forwardShotFired = false;
    private boolean back1ShotFired = false;
    private boolean back2ShotFired = false;

    private boolean hasPlantFood = false;
    private float plantFoodTimer = 0;
    private static final float PLANTFOOD_DURATION = 2.0f;
    private float plantFoodForwardTimer = 0;
    private float plantFoodBackwardTimer = 0;
    private static final float PLANTFOOD_FORWARD_INTERVAL = 0.1f;
    private static final float PLANTFOOD_BACKWARD_INTERVAL = 0.15f;

    private List<SplitpeaProjectile> activeProjectiles = new ArrayList<>();

    public SplitpeaPlant(int col, int row, PamPlayer pamPlayer, EffectAdder effectAdder,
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

    private boolean hasZombiesInFront() {
        List<? extends Object> targets = (normalTargets != null) ? normalTargets : getAllTargets();
        for (Object obj : targets) {
            if (obj instanceof ZombieInstance) {
                ZombieInstance z = (ZombieInstance) obj;
                if (!z.isDead && z.lane == row && z.x > x) return true;
            } else if (obj instanceof GargantuarZombie) {
                GargantuarZombie g = (GargantuarZombie) obj;
                if (!g.isDead && g.lane == row && g.x > x) return true;
            } else if (obj instanceof ImpZombie) {
                ImpZombie imp = (ImpZombie) obj;
                if (!imp.isDead && imp.lane == row && imp.x > x) return true;
            }
        }
        return false;
    }

    private boolean hasZombiesInBack() {
        List<? extends Object> targets = (normalTargets != null) ? normalTargets : getAllTargets();
        for (Object obj : targets) {
            if (obj instanceof ZombieInstance) {
                ZombieInstance z = (ZombieInstance) obj;
                if (!z.isDead && z.lane == row && z.x < x) return true;
            } else if (obj instanceof GargantuarZombie) {
                GargantuarZombie g = (GargantuarZombie) obj;
                if (!g.isDead && g.lane == row && g.x < x) return true;
            } else if (obj instanceof ImpZombie) {
                ImpZombie imp = (ImpZombie) obj;
                if (!imp.isDead && imp.lane == row && imp.x < x) return true;
            }
        }
        return false;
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

        if (hasPlantFood) {
            plantFoodTimer += delta;
            plantFoodForwardTimer += delta;
            plantFoodBackwardTimer += delta;

            if (plantFoodForwardTimer >= PLANTFOOD_FORWARD_INTERVAL) {
                List<? extends Object> targets = (plantFoodTargets != null) ? plantFoodTargets : getAllTargets();
                fireForward(Constants.SPLITPEA_PF_FORWARD1_X, Constants.SPLITPEA_PF_FORWARD1_Y, true, targets);
                plantFoodForwardTimer = 0;
            }

            if (plantFoodBackwardTimer >= PLANTFOOD_BACKWARD_INTERVAL) {
                List<? extends Object> targets = (plantFoodTargets != null) ? plantFoodTargets : getAllTargets();
                fireBackward(Constants.SPLITPEA_PF_BACKWARD_X, Constants.SPLITPEA_PF_BACKWARD_Y, true, targets);
                plantFoodBackwardTimer = 0;
            }

            if (plantFoodTimer >= PLANTFOOD_DURATION) {
                hasPlantFood = false;
                plantFoodTimer = 0;
                plantFoodForwardTimer = 0;
                plantFoodBackwardTimer = 0;
            }
        }

        if (!hasPlantFood) {
            shootTimer += delta;
        }

        if (isAttacking) {
            attackStateTime += delta;

            if (attackType == 1) {
                if (!forwardShotFired && attackStateTime >= Constants.SPLITPEA_ATTACK_TIME) {
                    List<? extends Object> targets = (normalTargets != null) ? normalTargets : getAllTargets();
                    fireForward(Constants.SPLITPEA_ATTACK_FORWARD_X, Constants.SPLITPEA_ATTACK_FORWARD_Y, false, targets);
                    forwardShotFired = true;
                    isAttacking = false;
                    attackStateTime = 0;
                    forwardShotFired = false;
                }
            }
            else if (attackType == 2) {
                if (!forwardShotFired && attackStateTime >= Constants.SPLITPEA_ATTACK2_TIME) {
                    List<? extends Object> targets = (normalTargets != null) ? normalTargets : getAllTargets();
                    fireForward(Constants.SPLITPEA_ATTACK2_FORWARD_X, Constants.SPLITPEA_ATTACK2_FORWARD_Y, false, targets);
                    forwardShotFired = true;
                }
                if (!back1ShotFired && attackStateTime >= Constants.SPLITPEA_ATTACK2_BACK_TIME) {
                    List<? extends Object> targets = (normalTargets != null) ? normalTargets : getAllTargets();
                    fireBackward(Constants.SPLITPEA_ATTACK2_BACKWARD_X, Constants.SPLITPEA_ATTACK2_BACKWARD_Y, false, targets);
                    back1ShotFired = true;
                }
                if (!back2ShotFired && attackStateTime >= Constants.SPLITPEA_ATTACK2_BACK_TIME + 0.1f) {
                    List<? extends Object> targets = (normalTargets != null) ? normalTargets : getAllTargets();
                    fireBackward(Constants.SPLITPEA_ATTACK2_BACKWARD_X, Constants.SPLITPEA_ATTACK2_BACKWARD_Y, false, targets);
                    back2ShotFired = true;
                    isAttacking = false;
                    attackStateTime = 0;
                    forwardShotFired = false;
                    back1ShotFired = false;
                    back2ShotFired = false;
                }
            }
            else if (attackType == 3) {
                if (!back1ShotFired && attackStateTime >= Constants.SPLITPEA_ATTACK3_TIME) {
                    List<? extends Object> targets = (normalTargets != null) ? normalTargets : getAllTargets();
                    fireBackward(Constants.SPLITPEA_ATTACK3_BACKWARD_X, Constants.SPLITPEA_ATTACK3_BACKWARD_Y, false, targets);
                    back1ShotFired = true;
                }
                if (!back2ShotFired && attackStateTime >= Constants.SPLITPEA_ATTACK3_TIME + 0.1f) {
                    List<? extends Object> targets = (normalTargets != null) ? normalTargets : getAllTargets();
                    fireBackward(Constants.SPLITPEA_ATTACK3_BACKWARD_X, Constants.SPLITPEA_ATTACK3_BACKWARD_Y, false, targets);
                    back2ShotFired = true;
                    isAttacking = false;
                    attackStateTime = 0;
                    back1ShotFired = false;
                    back2ShotFired = false;
                }
            }
        }

        for (int i = activeProjectiles.size() - 1; i >= 0; i--) {
            SplitpeaProjectile p = activeProjectiles.get(i);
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
            clip = "plantfood";
        } else if (isAttacking) {
            if (attackType == 1) clip = "attack";
            else if (attackType == 2) clip = "attack2";
            else clip = "attack3";
        } else {
            clip = "idle";
        }

        float clipStateTime = isAttacking ? attackStateTime : (hasPlantFood ? plantFoodTimer : stateTime);
        pamPlayer.draw(batch, pamPath, clip, clipStateTime, x + 5, y - 86f, true, null);

        for (SplitpeaProjectile p : activeProjectiles) {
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
            forwardShotFired = false;
            back1ShotFired = false;
            back2ShotFired = false;
            normalTargets = targets;
            normalPamPlayer = pamPlayer;

            boolean front = hasZombiesInFront();
            boolean back = hasZombiesInBack();

            if (front && back) attackType = 2;
            else if (front) attackType = 1;
            else if (back) attackType = 3;
            else attackType = 0;

            if (attackType == 0) {
                isAttacking = false;
            }
        }
    }

    @Override
    public void applyPlantFood(List<? extends Object> targets, PamPlayer pamPlayer) {
        if (dead || hasPlantFood) return;
        hasPlantFood = true;
        plantFoodTimer = 0;
        plantFoodForwardTimer = 0;
        plantFoodBackwardTimer = 0;
        plantFoodTargets = targets;
        plantFoodPamPlayer = pamPlayer;
        effectAdder.addEffect(x, y, Constants.PLANTFOOD_FX_PAM, "plantfood");
    }

    private void fireForward(float offX, float offY, boolean isPlantFood, List<? extends Object> targets) {
        float startX = x + offX;
        float startY = y + offY;
        float dmg = isPlantFood ? Constants.SPLITPEA_PLANTFOOD_DAMAGE : Constants.SPLITPEA_DAMAGE;
        SplitpeaProjectile proj = new SplitpeaProjectile(startX, startY, row, 1, dmg, targets, pamPlayer, effectAdder);
        activeProjectiles.add(proj);
    }

    private void fireBackward(float offX, float offY, boolean isPlantFood, List<? extends Object> targets) {
        float startX = x + offX;
        float startY = y + offY;
        float dmg = isPlantFood ? Constants.SPLITPEA_PLANTFOOD_DAMAGE : Constants.SPLITPEA_DAMAGE;
        SplitpeaProjectile proj = new SplitpeaProjectile(startX, startY, row, -1, dmg, targets, pamPlayer, effectAdder);
        activeProjectiles.add(proj);
    }
}