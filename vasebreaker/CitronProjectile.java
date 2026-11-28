package Ap.Sut.vasebreaker;

import Ap.Sut.entities.ZombieInstance;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import pvz.libpvz.pam.PamPlayer;

import java.util.List;

import Ap.Sut.util.Constants;

public class CitronProjectile {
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
    private float speed = 350f;
    private String pamPath = Constants.CITRON_ORB_PAM;

    public CitronProjectile(float startX, float startY, int lane, float damage,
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
        pamPlayer.loadSync(pamPath);
    }

    public void update(float delta) {
        if (finished) return;
        stateTime += delta;
        x += speed * delta;

        // برخورد با زامبی‌ها (فقط زنده‌ها، نه در حال مرگ)
        for (ZombieInstance z : basicZombies) {
            if (!z.isDead && !z.isDying && z.lane == lane && Math.abs(z.x - x) < 30) {
                z.takeDamage(damage);
                effectAdder.addEffect(x, y, Constants.CITRON_ORB_HIT_PAM, "animation");
                finished = true;
                return;
            }
        }
        for (GargantuarZombie g : gargantuars) {
            if (!g.isDead && !g.isDying && g.lane == lane && Math.abs(g.x - x) < 30) {
                g.takeDamage(damage);
                effectAdder.addEffect(x, y, Constants.CITRON_ORB_HIT_PAM, "animation");
                finished = true;
                return;
            }
        }
        for (ImpZombie imp : imps) {
            if (!imp.isDead && !imp.isDying && imp.lane == lane && Math.abs(imp.x - x) < 30) {
                imp.takeDamage(damage);
                effectAdder.addEffect(x, y, Constants.CITRON_ORB_HIT_PAM, "animation");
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
        pamPlayer.draw(batch, pamPath, "Citron_Citrus_Orb", stateTime, x - 25, y - 25, true, null);
    }

    public boolean isFinished() {
        return finished;
    }
}