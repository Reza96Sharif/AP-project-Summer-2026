package Ap.Sut.vasebreaker;

import Ap.Sut.entities.ZombieInstance;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import pvz.libpvz.pam.PamPlayer;

import java.util.ArrayList;
import java.util.List;

import Ap.Sut.util.Constants;

public class CitronPlasmaProjectile {
    private float x, y;
    private int lane;
    private float damage = 9999; // یک ضربه کافیست
    private List<ZombieInstance> basicZombies;
    private List<GargantuarZombie> gargantuars;
    private List<ImpZombie> imps;
    private PamPlayer pamPlayer;
    private EffectAdder effectAdder;
    private boolean finished = false;
    private float stateTime = 0;
    private float speed = 300f;
    private float startX; // ذخیره نقطه شروع برای جلوگیری از برخورد با زامبی‌های پشت سر
    private String pamPath = Constants.CITRON_PLASMA_PAM;
    private List<Object> hitZombies = new ArrayList<>(); // زامبی‌های آسیب‌دیده (برای جلوگیری از آسیب دوباره)

    // ===== سازنده با ۹ آرگومان (سه لیست جداگانه) =====
    public CitronPlasmaProjectile(float startX, float startY, int lane, float damage,
                                  List<ZombieInstance> basicZombies,
                                  List<GargantuarZombie> gargantuars,
                                  List<ImpZombie> imps,
                                  PamPlayer pamPlayer, EffectAdder effectAdder) {
        this.x = startX;
        this.y = startY;
        this.startX = startX;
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

        // ===== برخورد با زامبی‌های معمولی =====
        for (ZombieInstance z : basicZombies) {
            if (!z.isDead && !z.isDying && z.lane == lane && z.x >= startX && Math.abs(z.x - x) < 30) {
                if (hitZombies.contains(z)) continue;
                z.takeDamage(damage);
                effectAdder.addEffect(x, y, Constants.CITRON_PLASMA_HIT_PAM, "animation");
                hitZombies.add(z);
            }
        }
        // ===== برخورد با غول‌ها =====
        for (GargantuarZombie g : gargantuars) {
            if (!g.isDead && !g.isDying && g.lane == lane && g.x >= startX && Math.abs(g.x - x) < 30) {
                if (hitZombies.contains(g)) continue;
                g.takeDamage(damage);
                effectAdder.addEffect(x, y, Constants.CITRON_PLASMA_HIT_PAM, "animation");
                hitZombies.add(g);
            }
        }
        // ===== برخورد با ایمپ‌ها =====
        for (ImpZombie imp : imps) {
            if (!imp.isDead && !imp.isDying && imp.lane == lane && imp.x >= startX && Math.abs(imp.x - x) < 30) {
                if (hitZombies.contains(imp)) continue;
                imp.takeDamage(damage);
                effectAdder.addEffect(x, y, Constants.CITRON_PLASMA_HIT_PAM, "animation");
                hitZombies.add(imp);
            }
        }

        // خارج شدن از صفحه
        if (x > Constants.WORLD_WIDTH + 50) {
            finished = true;
        }
    }

    public void render(SpriteBatch batch) {
        if (finished) return;
        pamPlayer.draw(batch, pamPath, "Plantfood_Citron_Plasma_Orb", stateTime, x - 30, y - 30, true, null);
    }

    public boolean isFinished() {
        return finished;
    }
}