package Ap.Sut.model.zombies;

public class Effect {

    private EffectType type;
    private int remainingTime; // in ticks
    private int maxTime;
    private int damagePerTick;

    public Effect(EffectType type, int duration) {
        this.type = type;
        this.remainingTime = duration;
        this.maxTime = duration;
        this.damagePerTick = 0;
    }

    public Effect(EffectType type, int duration, int damagePerTick) {
        this.type = type;
        this.remainingTime = duration;
        this.maxTime = duration;
        this.damagePerTick = damagePerTick;
    }

    public void update() {
        if (remainingTime > 0) {
            remainingTime--;
        }
    }

    public boolean isExpired() {
        return remainingTime <= 0;
    }

    public EffectType getType() { return type; }
    public int getRemainingTime() { return remainingTime; }
    public int getMaxTime() { return maxTime; }
    public int getDamagePerTick() { return damagePerTick; }
    public double getRemainingTimeSeconds() { return remainingTime / 10.0; }
}
