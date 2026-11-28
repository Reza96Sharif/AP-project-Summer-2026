package Ap.Sut.model.minigames.WallnutBowling;

public class BowlingNut {

    protected String name;
    protected double x;
    protected int lane;
    protected int damage;
    protected boolean isUsed;
    protected int direction; // 0=straight, 1=up, 2=down
    protected static final double SPEED = 0.3;

    public BowlingNut() {
        this.name = "BowlingNut";
        this.damage = 100;
        this.isUsed = false;
        this.direction = 0;
    }

    public void move() {
        if (isUsed) return;
        x += SPEED;
        if (x > 9) {
            isUsed = true;
        }
    }

    public void hitZombie() {
        // Change direction
        if (direction == 0) {
            direction = (Math.random() > 0.5) ? 1 : 2;
        } else if (direction == 1) {
            direction = 2;
        } else {
            direction = 1;
        }
        // Move to different lane
        if (direction == 1 && lane > 0) {
            lane--;
        } else if (direction == 2 && lane < 4) {
            lane++;
        }
    }

    public void setLane(int lane) {
        this.lane = lane;
        this.x = 1.0;
    }

    public String getName() { return name; }
    public double getX() { return x; }
    public int getLane() { return lane; }
    public int getDamage() { return damage; }
    public boolean isUsed() { return isUsed; }
}
