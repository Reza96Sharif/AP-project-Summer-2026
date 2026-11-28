package Ap.Sut.vasebreaker;

import Ap.Sut.entities.ZombieInstance;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import pvz.libpvz.pam.PamPlayer;

import java.util.ArrayList;
import java.util.List;

import Ap.Sut.util.Constants;
import Ap.Sut.util.TileUtils;

public class CitronPlant implements Plant {
    private int col, row;
    private float x, y;
    private boolean dead;
    private float health = Constants.CITRON_HEALTH;
    private float stateTime;
    private float shootTimer;
    private float shootInterval = Constants.CITRON_ACTION_INTERVAL;
    private String pamPath = Constants.CITRON_PAM;
    private PamPlayer pamPlayer;
    private EffectAdder effectAdder;

    private List<ZombieInstance> basicZombies;
    private List<GargantuarZombie> gargantuars;
    private List<ImpZombie> imps;

    // سیستم چرخه
    private enum State { CHARGE, IDLE, IDLE2, ATTACKING, RECOVERING, PLANTFOOD }
    private State currentState = State.CHARGE;
    private float stateTimeInState = 0;
    private static final float CHARGE_DURATION = 2.0f;
    private static final float IDLE_DURATION = 1.0f;
    private static final float IDLE2_DURATION = 1.0f;
    private static final float RECOVERY_DURATION = 1.5f;

    // پلنت‌فود
    private boolean hasPlantFood = false;
    private float plantFoodTimer = 0;
    private static final float PLANTFOOD_DURATION = 2.0f;
    private boolean pfOrbFired = false;

    // پرتابه‌ها
    private List<CitronProjectile> activeProjectiles = new ArrayList<>();
    private List<CitronPlasmaProjectile> activePlasma = new ArrayList<>();

    public CitronPlant(int col, int row, PamPlayer pamPlayer, EffectAdder effectAdder,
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
        stateTimeInState += delta;

        // مدیریت حالت‌ها
        switch (currentState) {
            case CHARGE:
                if (stateTimeInState >= CHARGE_DURATION) {
                    currentState = State.IDLE;
                    stateTimeInState = 0;
                }
                break;
            case IDLE:
                if (stateTimeInState >= IDLE_DURATION) {
                    currentState = State.IDLE2;
                    stateTimeInState = 0;
                }
                break;
            case IDLE2:
                // اگر زامبی جلو بود و آماده حمله
                if (hasZombiesInLane()) {
                    currentState = State.ATTACKING;
                    stateTimeInState = 0;
                    shootTimer = 0; // شروع حمله
                }
                break;
            case ATTACKING:
                if (stateTimeInState >= Constants.CITRON_ATTACK_FRAME_TIME) {
                    fireOrb();
                    currentState = State.RECOVERING;
                    stateTimeInState = 0;
                }
                break;
            case RECOVERING:
                if (stateTimeInState >= RECOVERY_DURATION) {
                    currentState = State.CHARGE;
                    stateTimeInState = 0;
                }
                break;
            case PLANTFOOD:
                plantFoodTimer += delta;
                if (!pfOrbFired && plantFoodTimer >= Constants.CITRON_PLANTFOOD_FRAME_TIME) {
                    firePlasma();
                    pfOrbFired = true;
                }
                if (plantFoodTimer >= PLANTFOOD_DURATION) {
                    hasPlantFood = false;
                    currentState = State.RECOVERING;
                    stateTimeInState = 0;
                    plantFoodTimer = 0;
                    pfOrbFired = false;
                }
                break;
        }

        // تایمر شلیک (فقط برای اطمینان)
        shootTimer += delta;

        // به‌روزرسانی پرتابه‌ها
        for (int i = activeProjectiles.size() - 1; i >= 0; i--) {
            CitronProjectile p = activeProjectiles.get(i);
            p.update(delta);
            if (p.isFinished()) activeProjectiles.remove(i);
        }
        for (int i = activePlasma.size() - 1; i >= 0; i--) {
            CitronPlasmaProjectile p = activePlasma.get(i);
            p.update(delta);
            if (p.isFinished()) activePlasma.remove(i);
        }
    }

    private boolean hasZombiesInLane() {
        for (ZombieInstance z : basicZombies) if (!z.isDead && !z.isDying && z.lane == row && z.x > x) return true;
        for (GargantuarZombie g : gargantuars) if (!g.isDead && !g.isDying && g.lane == row && g.x > x) return true;
        for (ImpZombie imp : imps) if (!imp.isDead && !imp.isDying && imp.lane == row && imp.x > x) return true;
        return false;
    }

    @Override
    public void render(SpriteBatch batch) {
        if (dead) return;
        String clip;
        switch (currentState) {
            case CHARGE: clip = "charge"; break;
            case IDLE: clip = "idle"; break;
            case IDLE2: clip = "idle2"; break;
            case ATTACKING: clip = "attack"; break;
            case RECOVERING: clip = "recovery"; break;
            case PLANTFOOD: clip = "plantfood"; break;
            default: clip = "idle"; break;
        }
        float clipStateTime = stateTimeInState;
        pamPlayer.draw(batch, pamPath, clip, clipStateTime, x + 5, y - 86f, true, null);

        for (CitronProjectile p : activeProjectiles) p.render(batch);
        for (CitronPlasmaProjectile p : activePlasma) p.render(batch);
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
        // این گیاه خودش با چرخه حمله می‌کند، نیازی به این متد نیست
        if (currentState == State.IDLE2 && hasZombiesInLane()) {
            currentState = State.ATTACKING;
            stateTimeInState = 0;
        }
    }

    @Override
    public void applyPlantFood(List<? extends Object> targets, PamPlayer pamPlayer) {
        if (dead || hasPlantFood) return;
        hasPlantFood = true;
        plantFoodTimer = 0;
        pfOrbFired = false;
        currentState = State.PLANTFOOD;
        stateTimeInState = 0;
        effectAdder.addEffect(x, y, Constants.PLANTFOOD_FX_PAM, "plantfood");
    }

    private void fireOrb() {
        float startX = x + Constants.CITRON_ATTACK_OFFSET_X;
        float startY = y + Constants.CITRON_ATTACK_OFFSET_Y;
        CitronProjectile proj = new CitronProjectile(startX, startY, row, Constants.CITRON_DAMAGE, basicZombies, gargantuars, imps, pamPlayer, effectAdder);
        activeProjectiles.add(proj);
    }

    private void firePlasma() {
        float startX = x + Constants.CITRON_PF_OFFSET_X;
        float startY = y + Constants.CITRON_PF_OFFSET_Y;
        CitronPlasmaProjectile proj = new CitronPlasmaProjectile(startX, startY, row, Constants.CITRON_PLANTFOOD_DAMAGE, basicZombies, gargantuars, imps, pamPlayer, effectAdder);
        activePlasma.add(proj);
    }
}