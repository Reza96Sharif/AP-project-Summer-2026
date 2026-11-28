package Ap.Sut.vasebreaker;

import Ap.Sut.entities.ZombieInstance;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import pvz.libpvz.pam.PamPlayer;

import java.util.ArrayList;
import java.util.List;

import Ap.Sut.util.Constants;
import Ap.Sut.util.TileUtils;

public class BowlingBulbPlant implements Plant {
    private int col, row;
    private float x, y;
    private boolean dead;
    private float health = Constants.BOWLINGBULB_HEALTH;
    private float stateTime;
    private float stateTimeInState = 0;
    private float shootTimer = 0;
    private float shootInterval = Constants.BOWLINGBULB_ACTION_INTERVAL;
    private String pamPath = Constants.BOWLINGBULB_PAM;
    private PamPlayer pamPlayer;
    private EffectAdder effectAdder;

    private List<ZombieInstance> basicZombies;
    private List<GargantuarZombie> gargantuars;
    private List<ImpZombie> imps;

    private enum State { IDLE, ATTACK1, ATTACK2, ATTACK3, RELOAD, PLANTFOOD_ON, PLANTFOOD_IDLE, PLANTFOOD1, PLANTFOOD2, PLANTFOOD3 }
    private State currentState = State.IDLE;
    private float attackTimer = 0;

    private List<BowlingBulbProjectile> activeProjectiles = new ArrayList<>();

    public BowlingBulbPlant(int col, int row, PamPlayer pamPlayer, EffectAdder effectAdder,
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
        stateTimeInState += delta;
        attackTimer += delta;

        switch (currentState) {
            case IDLE:
                if (hasZombiesInLane() && attackTimer >= shootInterval) {
                    attackTimer = 0;
                    currentState = State.ATTACK1;
                    stateTimeInState = 0;
                }
                break;
            case ATTACK1:
                if (stateTimeInState >= Constants.BOWLINGBULB_ATTACK_TIME) {
                    fireProjectile(1, Constants.BOWLINGBULB_OFFSET1_X, Constants.BOWLINGBULB_OFFSET1_Y,
                            Constants.BOWLINGBULB_PROJECTILE1_PAM, Constants.BOWLINGBULB_DAMAGE_PROJECTILE1, false);
                    currentState = State.ATTACK2;
                    stateTimeInState = 0;
                }
                break;
            case ATTACK2:
                if (stateTimeInState >= 0.05f) {
                    fireProjectile(2, Constants.BOWLINGBULB_OFFSET2_X, Constants.BOWLINGBULB_OFFSET2_Y,
                            Constants.BOWLINGBULB_PROJECTILE2_PAM, Constants.BOWLINGBULB_DAMAGE_PROJECTILE2, false);
                    currentState = State.ATTACK3;
                    stateTimeInState = 0;
                }
                break;
            case ATTACK3:
                if (stateTimeInState >= 0.05f) {
                    fireProjectile(3, Constants.BOWLINGBULB_OFFSET3_X, Constants.BOWLINGBULB_OFFSET3_Y,
                            Constants.BOWLINGBULB_PROJECTILE3_PAM, Constants.BOWLINGBULB_DAMAGE_PROJECTILE3, false);
                    currentState = State.RELOAD;
                    stateTimeInState = 0;
                }
                break;
            case RELOAD:
                if (stateTimeInState >= 1.0f) {
                    currentState = State.IDLE;
                    stateTimeInState = 0;
                }
                break;
            case PLANTFOOD_ON:
                if (stateTimeInState >= 0.3f) {
                    currentState = State.PLANTFOOD_IDLE;
                    stateTimeInState = 0;
                }
                break;
            case PLANTFOOD_IDLE:
                if (stateTimeInState >= 0.2f) {
                    currentState = State.PLANTFOOD1;
                    stateTimeInState = 0;
                }
                break;
            case PLANTFOOD1:
                if (stateTimeInState >= Constants.BOWLINGBULB_PLANTFOOD_TIME) {
                    fireProjectile(1, Constants.BOWLINGBULB_PF_OFFSET1_X, Constants.BOWLINGBULB_PF_OFFSET1_Y,
                            Constants.BOWLINGBULB_PLANTFOOD_PROJECTILE_PAM, Constants.BOWLINGBULB_PLANTFOOD_DAMAGE, true);
                    currentState = State.PLANTFOOD2;
                    stateTimeInState = 0;
                }
                break;
            case PLANTFOOD2:
                if (stateTimeInState >= Constants.BOWLINGBULB_PLANTFOOD_TIME) {
                    fireProjectile(2, Constants.BOWLINGBULB_PF_OFFSET2_X, Constants.BOWLINGBULB_PF_OFFSET2_Y,
                            Constants.BOWLINGBULB_PLANTFOOD_PROJECTILE_PAM, Constants.BOWLINGBULB_PLANTFOOD_DAMAGE, true);
                    currentState = State.PLANTFOOD3;
                    stateTimeInState = 0;
                }
                break;
            case PLANTFOOD3:
                if (stateTimeInState >= Constants.BOWLINGBULB_PLANTFOOD_TIME) {
                    fireProjectile(3, Constants.BOWLINGBULB_PF_OFFSET3_X, Constants.BOWLINGBULB_PF_OFFSET3_Y,
                            Constants.BOWLINGBULB_PLANTFOOD_PROJECTILE_PAM, Constants.BOWLINGBULB_PLANTFOOD_DAMAGE, true);
                    currentState = State.RELOAD;
                    stateTimeInState = 0;
                }
                break;
        }

        for (int i = activeProjectiles.size() - 1; i >= 0; i--) {
            BowlingBulbProjectile p = activeProjectiles.get(i);
            p.update(delta);
            if (p.isFinished()) activeProjectiles.remove(i);
        }
    }

    private void fireProjectile(int projectileType, float offsetX, float offsetY, String pamPath, float damage, boolean isPlantFood) {
        float startX = x + offsetX;
        float startY = y + offsetY;
        float dxSign = 1;
        BowlingBulbProjectile proj = new BowlingBulbProjectile(startX, startY, dxSign, damage, pamPath, isPlantFood,
                basicZombies, gargantuars, imps, pamPlayer, effectAdder);
        activeProjectiles.add(proj);
    }

    @Override
    public void render(SpriteBatch batch) {
        if (dead) return;
        String clip;
        switch (currentState) {
            case ATTACK1: clip = "special"; break;
            case ATTACK2: clip = "special2"; break;
            case ATTACK3: clip = "special3"; break;
            case RELOAD: clip = "reload"; break;
            case PLANTFOOD_ON: clip = "plantfood_on"; break;
            case PLANTFOOD_IDLE: clip = "plantfood_idle"; break;
            case PLANTFOOD1: clip = "plantfood1"; break;
            case PLANTFOOD2: clip = "plantfood2"; break;
            case PLANTFOOD3: clip = "plantfood3"; break;
            default: clip = "idle"; break;
        }
        float clipStateTime = (currentState == State.IDLE) ? stateTime : stateTimeInState;
        pamPlayer.draw(batch, pamPath, clip, clipStateTime, x + 5, y - 86f, true, null);

        for (BowlingBulbProjectile p : activeProjectiles) p.render(batch);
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
    }

    @Override
    public void applyPlantFood(List<? extends Object> targets, PamPlayer pamPlayer) {
        if (dead) return;
        currentState = State.PLANTFOOD_ON;
        stateTimeInState = 0;
        attackTimer = 0;
        effectAdder.addEffect(x, y, Constants.PLANTFOOD_FX_PAM, "plantfood");
    }
}