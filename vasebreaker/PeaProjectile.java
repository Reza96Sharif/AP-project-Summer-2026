package Ap.Sut.vasebreaker;

import Ap.Sut.entities.ZombieInstance;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import pvz.libpvz.pam.PamPlayer;

import java.util.List;

import Ap.Sut.util.Constants;

public class PeaProjectile {
    private float x, y;
    private int lane;
    private float speed = 300f;
    private boolean finished = false;
    private String pamPath = Constants.PEA_PROJECTILE_PAM;
    private PamPlayer pamPlayer;
    private List<? extends Object> targets;
    private float stateTime = 0;
    private boolean isPlantFood = false;
    private EffectAdder effectAdder; // برای اضافه کردن افکت اسپلت

    public PeaProjectile(float startX, float startY, int lane, List<? extends Object> targets, PamPlayer pamPlayer, boolean isPlantFood, EffectAdder effectAdder) {
        this.x = startX;
        this.y = startY;
        this.lane = lane;
        this.targets = targets;
        this.pamPlayer = pamPlayer;
        this.isPlantFood = isPlantFood;
        this.effectAdder = effectAdder;
        pamPlayer.loadSync(pamPath);
    }

    public void update(float delta) {
        if (finished) return;
        stateTime += delta;
        x += speed * delta;

        // بررسی برخورد با هر هدف
        for (Object obj : targets) {
            if (obj instanceof ZombieInstance) {
                ZombieInstance z = (ZombieInstance) obj;
                // ===== تغییر: شرط !z.isDying اضافه شد =====
                if (!z.isDead && !z.isDying && Math.abs(z.x - x) < 20 && z.lane == lane) {
                    // برخورد
                    float damage = isPlantFood ? 40 : 20;
                    z.takeDamage(damage);
                    // اضافه کردن افکت Splat Pea در موقعیت برخورد
                    effectAdder.addEffect(x, y, Constants.SPLAT_PEA_PAM);
                    finished = true;
                    return;
                }
            } else if (obj instanceof GargantuarZombie) {
                GargantuarZombie g = (GargantuarZombie) obj;
                // ===== تغییر: شرط !g.isDying اضافه شد =====
                if (!g.isDead && !g.isDying && Math.abs(g.x - x) < 20 && g.lane == lane) {
                    float damage = isPlantFood ? 40 : 20;
                    g.takeDamage(damage);
                    effectAdder.addEffect(x, y, Constants.SPLAT_PEA_PAM);
                    finished = true;
                    return;
                }
            } else if (obj instanceof ImpZombie) {
                ImpZombie imp = (ImpZombie) obj;
                // ===== تغییر: شرط !imp.isDying اضافه شد =====
                if (!imp.isDead && !imp.isDying && Math.abs(imp.x - x) < 20 && imp.lane == lane) {
                    float damage = isPlantFood ? 40 : 20;
                    imp.takeDamage(damage);
                    effectAdder.addEffect(x, y, Constants.SPLAT_PEA_PAM);
                    finished = true;
                    return;
                }
            }
        }

        if (x > Constants.WORLD_WIDTH + 50) {
            finished = true;
        }
    }

    public void render(SpriteBatch batch) {
        if (finished) return;
        pamPlayer.draw(batch, pamPath, "animation", stateTime, x - 20, y - 20, true, null);
    }

    public boolean isFinished() { return finished; }
}