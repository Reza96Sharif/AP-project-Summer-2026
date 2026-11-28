package Ap.Sut.vasebreaker;

import Ap.Sut.entities.ZombieInstance;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import pvz.libpvz.pam.PamPlayer;

import java.util.List;

import Ap.Sut.util.Constants;

public class FirePeaProjectile {
    private float x, y;
    private int lane;
    private float damage;
    private List<ZombieInstance> basicZombies;
    private List<GargantuarZombie> gargantuars;
    private List<ImpZombie> imps;
    private PamPlayer pamPlayer;
    private EffectAdder effectAdder;
    private boolean finished = false;
    private float stateTime = 0;
    private float speed = 300f;

    public FirePeaProjectile(float startX, float startY, int lane, float damage,
                             List<ZombieInstance> basicZombies,
                             List<GargantuarZombie> gargantuars,
                             List<ImpZombie> imps,
                             PamPlayer pamPlayer, EffectAdder effectAdder) {
        this.x = startX;
        this.y = startY;
        this.lane = lane;
        this.damage = damage;
        this.basicZombies = basicZombies;
        this.gargantuars = gargantuars;
        this.imps = imps;
        this.pamPlayer = pamPlayer;
        this.effectAdder = effectAdder;
        pamPlayer.loadSync(Constants.FIRE_PEA_PROJECTILE_PAM);
    }

    public void update(float delta) {
        if (finished) return;
        stateTime += delta;
        x += speed * delta;

        // ===== برخورد با زامبی معمولی =====
        for (ZombieInstance z : basicZombies) {
            if (!z.isDead && !z.isDying && z.lane == lane && Math.abs(z.x - x) < 25) {
                z.takeDamage(damage);
                // تگ Fire: پاک کردن یخ زدگی
                z.slowTimer = 0;
                effectAdder.addEffect(x, y, Constants.SPLAT_PEA_PAM, "animation");
                finished = true;
                return;
            }
        }
        // ===== برخورد با غول =====
        for (GargantuarZombie g : gargantuars) {
            if (!g.isDead && !g.isDying && g.lane == lane && Math.abs(g.x - x) < 25) {
                g.takeDamage(damage);
                g.slowTimer = 0;
                effectAdder.addEffect(x, y, Constants.SPLAT_PEA_PAM, "animation");
                finished = true;
                return;
            }
        }
        // ===== برخورد با ایمپ =====
        for (ImpZombie imp : imps) {
            if (!imp.isDead && !imp.isDying && imp.lane == lane && Math.abs(imp.x - x) < 25) {
                imp.takeDamage(damage);
                imp.slowTimer = 0;
                effectAdder.addEffect(x, y, Constants.SPLAT_PEA_PAM, "animation");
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
        pamPlayer.draw(batch, Constants.FIRE_PEA_PROJECTILE_PAM, "animation", stateTime, x - 20, y - 20, true, null);
    }

    public boolean isFinished() {
        return finished;
    }
}