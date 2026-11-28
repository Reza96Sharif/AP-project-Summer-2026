package Ap.Sut.model.zombies.special;

import Ap.Sut.model.zombies.Zombie;
import Ap.Sut.model.game.Game;

public class BarrelRollerZombie extends Zombie {

    private boolean barrelDestroyed;
    private int barrelHealth;
    private Imp imp1;
    private Imp imp2;
    private Game gameRef;

    private static final int BARREL_MAX_HEALTH = 800;

    public BarrelRollerZombie() {
        super("BarrelRoller", 190, 0.185, 100, 200);
        this.barrelDestroyed = false;
        this.barrelHealth = BARREL_MAX_HEALTH;
        this.imp1 = new Imp();
        this.imp2 = new Imp();
        this.gameRef = null;
    }

    public void setGameRef(Game game) {
        this.gameRef = game;
    }

    @Override
    public void onSpawn() {
        System.out.println("🛢️ BarrelRollerZombie rolling barrel!");
    }

    // ========== متد آسیب به بشکه (همان چیزی که کم داشتید) ==========
    public void damageBarrel(int damage) {
        if (barrelDestroyed) return;
        barrelHealth -= damage;
        System.out.println("🛢️ Barrel took " + damage + " damage! (Remaining: " + barrelHealth + ")");
        if (barrelHealth <= 0) {
            barrelDestroyed = true;
            spawnImps();
        }
    }

    private void spawnImps() {
        System.out.println("💥 Barrel shattered! Two Imps spawned!");

        imp1.setPosition(getPositionX() - 0.5, getLane());
        imp2.setPosition(getPositionX() - 1.0, getLane());

        if (gameRef != null) {
            gameRef.getActiveZombies().add(imp1);
            gameRef.getActiveZombies().add(imp2);
            imp1.onSpawn();
            imp2.onSpawn();
        }
    }

    @Override
    public void onTick() {
        // در اینجا نیازی به کاری نیست
    }

    @Override
    public void onAttack() {
        System.out.println("🛢️ BarrelRollerZombie attacking!");
    }

    @Override
    public void onDeath() {
        System.out.println("💀 BarrelRollerZombie died!");
        if (!barrelDestroyed) {
            System.out.println("🛢️ The barrel remains at (" + (int)getPositionX() + ", " + getLane() + ")");
        }
    }

    public boolean isBarrelDestroyed() { return barrelDestroyed; }
    public Imp getImp1() { return imp1; }
    public Imp getImp2() { return imp2; }
}
