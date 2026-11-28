package Ap.Sut.model.zombies.special;

import Ap.Sut.model.zombies.Zombie;
import Ap.Sut.model.game.Game;
import Ap.Sut.model.plants.Plant;

public class ProspectorZombie extends Zombie {

    private int dynamiteTimer;
    private boolean dynamiteExploded;
    private boolean dynamiteExtinguished;
    private Game gameRef;
    private static final int EXPLOSION_TIME = 100; // 10 seconds

    public ProspectorZombie() {
        super("Prospector", 190, 0.16, 100, 200);
        this.dynamiteTimer = 0;
        this.dynamiteExploded = false;
        this.dynamiteExtinguished = false;
        this.gameRef = null;
    }

    public void setGameRef(Game game) {
        this.gameRef = game;
    }

    @Override
    public void onSpawn() {
        System.out.println("💣 Prospector spawned with dynamite!");
    }

    @Override
    public void onTick() {
        if (!isAlive() || gameRef == null || dynamiteExploded || dynamiteExtinguished) return;

        dynamiteTimer++;
        if (dynamiteTimer >= EXPLOSION_TIME) {
            explodeDynamite();
        }
    }

    private void explodeDynamite() {
        System.out.println("💥 Dynamite exploded! Prospector is blown to the right!");
        dynamiteExploded = true;

        // ========== حرکت دینامیت به انتهای سطر (سمت راست) ==========
        // در اینجا باید یک شیء دینامیت ایجاد کنیم که به سمت راست حرکت کند و گیاهان را بخورد.
        // برای سادگی، فرض می‌کنیم که خود زامبی به سمت راست حرکت می‌کند و گیاهان را می‌خورد.
        // اما طبق داک، دینامیت به انتهای سطر پرتاب می‌شود و خلاف جهت حرکت می‌کند.
        // ما اینجا یک پیام چاپ می‌کنیم و در Game می‌توانیم منطق آن را مدیریت کنیم.

        // در این نسخه ساده، زامبی را به سمت راست حرکت می‌دهیم (برعکس جهت معمول)
        // اما بهتر است در Game یک موجودیت جداگانه برای دینامیت ایجاد کنیم.
        // فعلاً برای تست، زامبی را به سمت راست می‌فرستیم.
        this.setPosition(9.0, this.getLane());
        System.out.println("💣 Dynamite flies to the right and will eat plants!");
    }

    public void extinguishDynamite() {
        if (!dynamiteExploded) {
            dynamiteExtinguished = true;
            System.out.println("🧊 Prospector's dynamite was extinguished!");
        }
    }

    public boolean isDynamiteExploded() { return dynamiteExploded; }
    public boolean isDynamiteExtinguished() { return dynamiteExtinguished; }

    @Override
    public void onAttack() {
        // Prospector می‌تواند حمله کند یا دینامیت کار را انجام دهد
        System.out.println("💣 Prospector attacking!");
    }

    @Override
    public void onDeath() {
        System.out.println("💀 Prospector died!");
    }
}
