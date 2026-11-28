package Ap.Sut.model.game;

public class TickManager {

    private float currentTick;
    private static final float TICKS_PER_SECOND = 10;

    public TickManager() {
        this.currentTick = 0;
    }

    public void advance(int ticks) {
        this.currentTick += ticks;
    }

    public float getCurrentTick() {
        return currentTick;
    }

    public float getCurrentSecond() {
        return currentTick / TICKS_PER_SECOND;
    }

    public static float ticksToSeconds(int ticks) {
        return ticks / TICKS_PER_SECOND;
    }

    public static float secondsToTicks(int seconds) {
        return seconds * TICKS_PER_SECOND;
    }
}
