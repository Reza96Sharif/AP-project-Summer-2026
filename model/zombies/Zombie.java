package Ap.Sut.model.zombies;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public abstract class Zombie {

    protected String name;
    protected int health;
    protected int maxHealth;
    protected double speed;
    protected int damage;
    protected double positionX;
    protected int positionY;
    protected int lane;
    protected boolean isAlive;
    protected boolean isGlowing;
    protected int waveCost;
    protected List<Armor> armors;
    protected List<Effect> effects;
    private int deathTimer = 0;
    private static final int DEATH_ANIMATION_DURATION = 60; // ۳ ثانیه (۳۰ تیک)
    private boolean deathAnimationFinished = false;

    // ========== فیلد جدید برای گردباد ==========
    private boolean spawnedInTornado = false;

    public Zombie(String name, int health, double speed, int damage, int waveCost) {
        this.name = name;
        this.health = health;
        this.maxHealth = health;
        this.speed = speed;
        this.damage = damage;
        this.waveCost = waveCost;
        this.positionX = 9.0;
        this.positionY = 0;
        this.lane = 0;
        this.isAlive = true;
        this.isGlowing = false;
        this.armors = new ArrayList<>();
        this.effects = new ArrayList<>();
    }

    public abstract void onSpawn();
    public abstract void onTick();
    public abstract void onAttack();
    public abstract void onDeath();

    public void move() {
        if (!isAlive) return;

        // ===== سرعت عادی (همیشه همین باشه) =====
        float currentSpeed = (float) this.speed;

        // ===== فقط اگر افکت CHILLED داره، کندتر بشه =====
        if (hasEffect(EffectType.CHILLED)) {
            currentSpeed *= 0.5f; // ۵۰٪ کندتر
        }

        positionX -= currentSpeed * 0.009f; // ← این ضریب رو تغییر نده!
        if (positionX < 0) positionX = 0;
    }

    public void takeDamage(int damage) {
        int remainingDamage = damage;
        for (Armor armor : armors) {
            if (!armor.isDestroyed()) {
                armor.takeDamage(remainingDamage);
                remainingDamage = armor.getRemainingDamage(remainingDamage);
                if (remainingDamage == 0) break;
            }
        }
        if (remainingDamage > 0) {
            health -= remainingDamage;
            if (health < 0) health = 0;
        }
        if (health <= 0) {
            isAlive = false;
            onDeath();
            System.out.println("💀 " + this.name + " DIED!");
        }
    }

    protected List<String> deathAnimations = new ArrayList<>();

    // متد برای اضافه کردن انیمیشن مرگ
    public void addDeathAnimation(String animName) {
        if (!deathAnimations.contains(animName)) {
            deathAnimations.add(animName);
        }
    }

    // گرفتن لیست انیمیشن‌های مرگ
    public List<String> getDeathAnimations() {
        return deathAnimations;
    }
    public void addArmor(Armor armor) { armors.add(armor); }
    public void addEffect(Effect effect) { effects.add(effect); }

    public void updateEffects() {
        effects.removeIf(Effect::isExpired);
        for (Effect effect : effects) {
            effect.update();
        }
    }

    public boolean hasEffect(EffectType type) {
        return effects.stream().anyMatch(e -> e.getType() == type);
    }

    public Effect getEffect(EffectType type) {
        return effects.stream()
                .filter(e -> e.getType() == type)
                .findFirst()
                .orElse(null);
    }

    // ========== فیلدهای انیمیشن و مسیر PAM ==========
    protected String pamPath = "768/INITIAL/ZOMBIE/ZOMBIE_EGYPT_BASIC/ZOMBIE_EGYPT_BASIC.PAM";
    protected String walkAnimName = "walk";
    protected String eatAnimName = "eat";
    protected String dieAnimName = "die";

    public void updateDeathTimer(int ticks) {
        if (!isAlive) {
            deathTimer += ticks;
            if (deathTimer >= DEATH_ANIMATION_DURATION) {
                deathAnimationFinished = true;
            }
        }
    }

    public boolean isDeathAnimationFinished() {
        return deathAnimationFinished;
    }

    public int getDeathTimer() {
        return deathTimer;
    }
    public void update(float delta, boolean isEating) {
        if (!isAlive) return;
        updateEffects();

        if (!isEating) {
            // ===== سرعت عادی =====
            float currentSpeed = (float) this.speed;

            // ===== فقط اگر افکت CHILLED داره، کندتر بشه =====
            if (hasEffect(EffectType.CHILLED)) {
                currentSpeed *= 0.5f;
            }

            float speedMultiplier = 0.1f; // ← این رو هم تغییر نده!
            positionX -= (currentSpeed * speedMultiplier) * delta;
            if (positionX < 0) positionX = 0;
        }
    }

    // تشخیص نام انیمیشن در حال اجرا بر اساس اولویت وضعیت زامبی
    public String getCurrentAnimation(boolean isEating) {
        if (!isAlive()) {
            return dieAnimName;
        }
        if (isEating) {
            return eatAnimName;
        }
        return walkAnimName;
    }

    // ========== متدهای جدید گردباد ==========
    public boolean isSpawnedInTornado() {
        return spawnedInTornado;
    }

    public void setSpawnedInTornado(boolean spawnedInTornado) {
        this.spawnedInTornado = spawnedInTornado;
    }

    // Getters & Setters
    public String getPamPath() { return pamPath; }
    public void setPamPath(String pamPath) { this.pamPath = pamPath; }

    public String getWalkAnimName() { return walkAnimName; }
    public void setWalkAnimName(String walkAnimName) { this.walkAnimName = walkAnimName; }

    public String getEatAnimName() { return eatAnimName; }
    public void setEatAnimName(String eatAnimName) { this.eatAnimName = eatAnimName; }

    public String getDieAnimName() { return dieAnimName; }
    public void setDieAnimName(String dieAnimName) { this.dieAnimName = dieAnimName; }

    public void setPosition(double x, int y) {
        this.positionX = x;
        this.positionY = y;
        this.lane = y;
    }

    public void setGlowing(boolean glowing) { isGlowing = glowing; }

    // ==================== NEW SETTERS FOR CSV ====================
    public void setMaxHealth(int maxHealth) { this.maxHealth = maxHealth; this.health = maxHealth; }
    public void setSpeed(double speed) { this.speed = speed; }
    public void setDamage(int damage) { this.damage = damage; }
    public void setWaveCost(int waveCost) { this.waveCost = waveCost; }

    // ==================== GETTERS ====================
    public String getName() { return name; }
    public int getHealth() { return health; }
    public int getMaxHealth() { return maxHealth; }
    public double getSpeed() { return speed; }
    public int getDamage() { return damage; }
    public double getPositionX() { return positionX; }
    public int getPositionY() { return positionY; }
    public int getLane() { return lane; }
    public boolean isAlive() { return isAlive; }
    public boolean isGlowing() { return isGlowing; }
    public int getWaveCost() { return waveCost; }
    public List<Armor> getArmors() { return armors; }
    public List<Effect> getEffects() { return effects; }

    // در کلاس Zombie (فایل Zombie.java)
    public Map<String, Boolean> getPartsVisibility() {
        return null; // به‌طور پیش‌فرض، هیچ بخش خاصی فعال نیست
    }

    public String getStatus() {
        StringBuilder sb = new StringBuilder();
        sb.append(name).append(": ");
        sb.append("position: ").append((int)positionX).append(", ").append(positionY);
        sb.append("  health: ").append(health).append("/").append(maxHealth);
        if (!armors.isEmpty()) {
            sb.append("  armor: ");
            for (Armor armor : armors) {
                sb.append(armor.getType().name()).append(": ").append(armor.getHealth());
            }
        }
        if (!effects.isEmpty()) {
            sb.append("  effects: ");
            for (Effect effect : effects) {
                sb.append(effect.getType().name()).append(": ").append(effect.getRemainingTime()).append("s");
            }
        }
        return sb.toString();
    }

}
