package Ap.Sut.model.minigames.Vasebreaker;

public class Vase {

    private int x;
    private int y;
    private VaseType type;
    private boolean isSmashed;

    public Vase(int x, int y, VaseType type) {
        this.x = x;
        this.y = y;
        this.type = type;
        this.isSmashed = false;
    }

    public void smash() {
        this.isSmashed = true;
    }

    public int getX() { return x; }
    public int getY() { return y; }
    public VaseType getType() { return type; }
    public boolean isSmashed() { return isSmashed; }
}
