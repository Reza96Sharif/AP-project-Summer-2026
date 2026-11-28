package Ap.Sut.vasebreaker;

import Ap.Sut.entities.ZombieInstance;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import pvz.libpvz.pam.PamPlayer;

import java.util.ArrayList;
import java.util.List;

import Ap.Sut.util.Constants;

public class CactusProjectile {
    private float x, y;
    private int lane;
    private float damage;
    private boolean isPlantFood;
    private String pamPath;
    private PamPlayer pamPlayer;
    private EffectAdder effectAdder;
    private boolean finished = false;
    private float stateTime = 0;
    private float speed = 350f;
    private int pierceCount = 0;
    private int maxPierce = 3; // نفوذ از ۳ زامبی در حالت عادی

    private List<ZombieInstance> basicZombies;
    private List<GargantuarZombie> gargantuars;
    private List<ImpZombie> imps;
    private List<Object> hitZombies = new ArrayList<>();

    public CactusProjectile(float startX, float startY, int lane, float damage, boolean isPlantFood, String pamPath,
                            List<ZombieInstance> basicZombies,
                            List<GargantuarZombie> gargantuars,
                            List<ImpZombie> imps,
                            PamPlayer pamPlayer, EffectAdder effectAdder) {
        this.x = startX;
        this.y = startY;
        this.lane = lane;
        this.damage = damage;
        this.isPlantFood = isPlantFood;
        this.pamPath = pamPath;
        this.basicZombies = basicZombies;
        this.gargantuars = gargantuars;
        this.imps = imps;
        this.pamPlayer = pamPlayer;
        this.effectAdder = effectAdder;
        pamPlayer.loadSync(pamPath);

        if (isPlantFood) {
            this.maxPierce = -1; // نفوذ نامحدود در پلنت فود
        }
    }

    public void update(float delta) {
        if (finished) return;
        stateTime += delta;
        x += speed * delta;

        // برخورد با زامبی‌های معمولی
        for (ZombieInstance z : basicZombies) {
            if (!z.isDead && !z.isDying && !hitZombies.contains(z) && z.lane == lane && Math.abs(z.x - x) < 30) {
                z.takeDamage(damage);
                hitZombies.add(z);
                effectAdder.addEffect(x, y, Constants.CACTUS_PROJECTILE_HIT_PAM, "animation");
                if (!isPlantFood) {
                    pierceCount++;
                    if (pierceCount >= maxPierce) {
                        finished = true;
                        return;
                    }
                }
            }
        }
        // برخورد با غول‌ها
        for (GargantuarZombie g : gargantuars) {
            if (!g.isDead && !g.isDying && !hitZombies.contains(g) && g.lane == lane && Math.abs(g.x - x) < 30) {
                g.takeDamage(damage);
                hitZombies.add(g);
                effectAdder.addEffect(x, y, Constants.CACTUS_PROJECTILE_HIT_PAM, "animation");
                if (!isPlantFood) {
                    pierceCount++;
                    if (pierceCount >= maxPierce) {
                        finished = true;
                        return;
                    }
                }
            }
        }
        // برخورد با ایمپ‌ها
        for (ImpZombie imp : imps) {
            if (!imp.isDead && !imp.isDying && !hitZombies.contains(imp) && imp.lane == lane && Math.abs(imp.x - x) < 30) {
                imp.takeDamage(damage);
                hitZombies.add(imp);
                effectAdder.addEffect(x, y, Constants.CACTUS_PROJECTILE_HIT_PAM, "animation");
                if (!isPlantFood) {
                    pierceCount++;
                    if (pierceCount >= maxPierce) {
                        finished = true;
                        return;
                    }
                }
            }
        }

        // خارج شدن از صفحه
        if (x > Constants.WORLD_WIDTH + 50) {
            finished = true;
        }
    }

    public void render(SpriteBatch batch) {
        if (finished) return;
        String clip = isPlantFood ? "idle" : "idle2"; // کلیپ‌های درخواستی
        pamPlayer.draw(batch, pamPath, clip, stateTime, x - 20, y - 20, true, null);
    }

    public boolean isFinished() {
        return finished;
    }
}