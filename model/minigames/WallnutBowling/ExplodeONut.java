package Ap.Sut.model.minigames.WallnutBowling;

import Ap.Sut.model.minigames.WallnutBowling.BowlingNut;

public class ExplodeONut extends BowlingNut {

    public ExplodeONut() {
        super();
        this.name = "ExplodeONut";
        this.damage = 1800;
    }

    @Override
    public void hitZombie() {
        // Explodes in 3x3 area
        System.out.println("ExplodeONut exploded! 3x3 area damage!");
        this.isUsed = true;
    }
}
