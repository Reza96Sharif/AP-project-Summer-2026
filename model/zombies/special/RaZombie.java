package Ap.Sut.model.zombies.special;

import Ap.Sut.model.zombies.Zombie;
import Ap.Sut.model.game.Game;
import Ap.Sut.model.game.SunDrop;
import java.util.List;

public class RaZombie extends Zombie {

    // ===== وضعیت انیمیشن دزدی خورشید =====
    private enum StealState { NONE, POWER_UP, POWER, POWER_DOWN }
    private StealState stealState = StealState.NONE;
    private float stealAnimTimer = 0;
    private static final float POWER_UP_DURATION = 0.5f;
    private static final float POWER_DURATION = 1.0f;
    private static final float POWER_DOWN_DURATION = 0.5f;

    // ===== خورشید دزدیده‌شده =====
    private int stolenSun;
    private Game gameRef;

    public RaZombie() {
        super("Ra", 190, 0.2, 100, 100);
        this.stolenSun = 0;
        this.gameRef = null;

        // مسیر و انیمیشن‌های مخصوص
        this.pamPath = "768/INITIAL/ZOMBIE/ZOMBIE_EGYPT_RA/ZOMBIE_EGYPT_RA.PAM";
        this.walkAnimName = "walk";
        this.eatAnimName = "eat";
        this.dieAnimName = "die";

        // انیمیشن مرگ: die و particles هم‌زمان
        addDeathAnimation("die");
        addDeathAnimation("particles");
    }

    public void setGameRef(Game game) {
        this.gameRef = game;
    }

    public void startStealing() {
        if (stealState == StealState.NONE) {
            // برای دیباگ – حتماً چاپ می‌شه
            System.out.println("🌪️ Ra is stealing sun!");
            stealState = StealState.POWER_UP;
            stealAnimTimer = 0;
        }
    }

    @Override
    public void onSpawn() {
        System.out.println("☀️ Ra Zombie appears! It will steal suns!");
    }

    @Override
    public void onTick() {
        if (stealState != StealState.NONE) {
            stealAnimTimer += 0.1f; // هر تیک = 0.1 ثانیه
            switch (stealState) {
                case POWER_UP:
                    if (stealAnimTimer >= POWER_UP_DURATION) {
                        stealState = StealState.POWER;
                        stealAnimTimer = 0;
                    }
                    break;
                case POWER:
                    if (stealAnimTimer >= POWER_DURATION) {
                        stealState = StealState.POWER_DOWN;
                        stealAnimTimer = 0;
                    }
                    break;
                case POWER_DOWN:
                    if (stealAnimTimer >= POWER_DOWN_DURATION) {
                        stealState = StealState.NONE;
                        stealAnimTimer = 0;
                    }
                    break;
                default:
                    stealState = StealState.NONE;
            }
        }
    }

    @Override
    public void onAttack() {
        // Ra معمولاً حمله نمی‌کند، فقط دزدی
    }

    @Override
    public void onDeath() {
        // برگرداندن خورشیدهای دزدیده‌شده
        if (gameRef != null && stolenSun > 0) {
            gameRef.getSunManager().addSun(stolenSun);
            System.out.println("💀 Ra Zombie died! Returned " + stolenSun + " stolen suns to the player!");
        } else if (stolenSun == 0) {
            System.out.println("💀 Ra Zombie died! (Had stolen no suns)");
        } else {
            System.out.println("💀 Ra Zombie died! (Game reference missing, suns lost)");
        }
    }

    public void addStolenSun(int amount) {
        this.stolenSun += amount;
        startStealing();
    }

    public int getStolenSun() {
        return stolenSun;
    }

    // انتخاب انیمیشن بر اساس وضعیت
    public String getCurrentAnimation(boolean isEating) {
        if (!isAlive()) {
            return dieAnimName;
        }
        if (stealState != StealState.NONE) {
            switch (stealState) {
                case POWER_UP: return "power_up";
                case POWER:     return "power";
                case POWER_DOWN:return "power_down";
                default:        return "idle";
            }
        }
        if (isEating) {
            return eatAnimName;
        }
        return walkAnimName;
    }

    // برای رسم هم‌زمان die و particles در GamePlayView
    @Override
    public List<String> getDeathAnimations() {
        return deathAnimations;
    }
}