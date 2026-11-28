package Ap.Sut.model.minigames.IZombie;

public class IZombieBrain {

    private int lane;
    private boolean isEaten;

    public IZombieBrain(int lane) {
        this.lane = lane;
        this.isEaten = false;
    }

    public void eat() {
        this.isEaten = true;
    }

    public int getLane() { return lane; }
    public boolean isEaten() { return isEaten; }
}
