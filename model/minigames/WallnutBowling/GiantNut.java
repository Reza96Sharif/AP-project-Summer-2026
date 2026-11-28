package Ap.Sut.model.minigames.WallnutBowling;

import Ap.Sut.model.minigames.WallnutBowling.BowlingNut;

public class GiantNut extends BowlingNut {

    public GiantNut() {
        super();
        this.name = "GiantNut";
        this.damage = 9999;
    }

    @Override
    public void hitZombie() {
        // Crushes zombie and keeps going
        System.out.println("GiantNut crushed a zombie!");
        // Don't change direction, keep going straight
    }
}
