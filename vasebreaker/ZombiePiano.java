package Ap.Sut.vasebreaker;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import pvz.libpvz.pam.PamPlayer;

import Ap.Sut.entities.ZombieInstance;
import Ap.Sut.util.Constants;
import Ap.Sut.util.TileUtils;

public class ZombiePiano extends ZombieInstance {
    private float pianoHealth = 500;
    private boolean pianoDestroyed = false;
    private float speed = 0.12f * 60f;
    private float stateTime = 0;
    private boolean isEating = false;
    private boolean isPlaying = false;

    // ===== فیلد جدید برای متوقف شدن بعد از خوردن مغز =====
    public boolean isStopped = false;

    // مسیرهای PAM (اگر مسیر پیانو جداست، آن را اصلاح کنید)
    private String zombiePamPath = "768/FULL/ZOMBIE/ZOMBIE_PIANO/ZOMBIE_PIANO.PAM";
    private String pianoPamPath = "768/FULL/ZOMBIE/PIANO/PIANO.PAM"; // اگر این مسیر اشتباه است، آن را تغییر دهید

    private PamPlayer pamPlayer;

    public ZombiePiano(int lane, PamPlayer pamPlayer) {
        super(false, lane, pamPlayer);
        this.lane = lane;
        this.x = Constants.WORLD_WIDTH + 50;
        this.y = TileUtils.getTileCenterY(lane) - 68.5f; // ۲۰ پیکسل پایینتر (طبق تنظیمات قبلی)
        this.pamPlayer = pamPlayer;
        this.health = 840;
        this.maxHealth = 840;

        pamPlayer.loadSync(zombiePamPath);
        pamPlayer.loadSync(pianoPamPath);
    }

    public void setPosition(float x, float y) {
        this.x = x;
        this.y = y;
    }

    @Override
    public void update(float delta, boolean eating) {
        if (isDead) return;
        if (isDying) {
            deathTimer += delta;
            if (deathTimer > 0.5f) isDead = true;
            return;
        }

        // اگر متوقف شده باشد، هیچ حرکتی انجام نده
        if (isStopped) {
            isPlaying = false; // احتمالاً دیگر ننوازد
            return;
        }

        stateTime += delta;
        this.isEating = eating;
        if (!eating && !pianoDestroyed) {
            x -= speed * delta;
            isPlaying = true;
        } else if (!eating) {
            x -= speed * delta; // بعد از نابودی پیانو، زامبی ادامه میدهد
        }
        if (eating) isPlaying = false;
    }

    @Override
    public void render(SpriteBatch batch) {
        if (isDead) return;
        if (isDying) {
            // مرگ زامبی
            pamPlayer.draw(batch, zombiePamPath, "die", deathTimer, x - 40, y - 20, false, null);
            pamPlayer.draw(batch, zombiePamPath, "particles", deathTimer, x - 40, y - 20, false, null);
            return;
        }

        // ===== رسم پیانو (زیر زامبی) =====
        if (!pianoDestroyed) {
            String pianoClip;
            if (isStopped) {
                // اگر متوقف شده، پیانو هم idle باشد (مگر آسیب دیده باشد)
                pianoClip = (pianoHealth <= 250) ? "play2" : "idle";
            } else if (isPlaying) {
                pianoClip = "play";
            } else {
                pianoClip = "idle";
            }
            pamPlayer.draw(batch, pianoPamPath, pianoClip, stateTime, x, y - 10, true, null);
        }

        // ===== رسم زامبی روی پیانو =====
        String zombieClip;
        if (isStopped) {
            zombieClip = "idle";
        } else if (isEating) {
            zombieClip = "play"; // چون eat در PAM زامبی نیست
        } else if (isPlaying) {
            zombieClip = "play";
        } else {
            zombieClip = "idle";
        }
        pamPlayer.draw(batch, zombiePamPath, zombieClip, stateTime, x - 20, y + 20, true, null);
    }

    @Override
    public void takeDamage(float dmg) {
        if (isDead || isDying) return;
        if (!pianoDestroyed) {
            pianoHealth -= dmg;
            if (pianoHealth <= 0) {
                pianoHealth = 0;
                pianoDestroyed = true;
                // وقتی پیانو از بین میرود، دیگر رسم نمیشود
            }
        } else {
            health -= dmg;
            if (health <= 0) {
                health = 0;
                isDying = true;
                deathTimer = 0;
            }
        }
    }

    public boolean isPianoDestroyed() { return pianoDestroyed; }
}