package Ap.Sut.model.zombies.special;

import Ap.Sut.model.zombies.Zombie;
import Ap.Sut.model.game.Game;
import Ap.Sut.model.plants.Plant;

import java.util.HashMap;
import java.util.Map;

public class ExplorerZombie extends Zombie {
    private boolean torchLit;
    private Game gameRef;

    public ExplorerZombie() {
        super("Explorer", 250, 0.25, 100, 250);
        this.torchLit = true;
        this.gameRef = null;

        // مسیر و انیمیشن‌های اختصاصی
        this.pamPath = "768/INITIAL/ZOMBIE/ZOMBIE_EXPLORER/ZOMBIE_EXPLORER.PAM";
        this.walkAnimName = "walk";
        this.eatAnimName = "eat";
        this.dieAnimName = "die";

        // انیمیشن مرگ: die و particles هم‌زمان
        addDeathAnimation("die");
        addDeathAnimation("particles");
    }

    public void setGameRef(Game game) {
        this.gameRef = game;
    }

    @Override
    public void onSpawn() {
        System.out.println("🔥 Explorer Zombie spawned with a lit torch!");
    }

    @Override
    public void onTick() {
        if (!isAlive() || gameRef == null) return;

        // اگر مشعل روشن است، گیاه جلویی را می‌سوزاند (فاصله کمتر از یک خانه)
        if (torchLit) {
            int zx = (int) Math.floor(getPositionX());
            int zy = getLane();

            // خانه جلوی زامبی (چون زامبی به چپ حرکت می‌کند، ستون -1)
            int checkX = zx - 1;
            if (checkX >= 0 && checkX < 9) {
                Plant plant = gameRef.getGrid()[zy][checkX].getPlant();
                if (plant != null && plant.isAlive()) {
                    plant.takeDamage(9999);
                    System.out.println("🔥 Explorer burned " + plant.getName() + " at (" + checkX + ", " + zy + ")!");
                    gameRef.getGrid()[zy][checkX].setPlant(null);
                }
            }
        }
    }

    @Override
    public void onAttack() {
        // Explorer معمولاً با خوردن گیاه حمله می‌کند
    }

    @Override
    public void onDeath() {
        System.out.println("💀 Explorer Zombie died!");
    }

    public void extinguishTorch() {
        if (torchLit) {
            torchLit = false;
            System.out.println("🧊 Explorer's torch was extinguished!");
        }
    }

    public void lightTorch() {
        if (!torchLit) {
            torchLit = true;
            System.out.println("🔥 Explorer's torch was relit!");
        }
    }

    public boolean isTorchLit() {
        return torchLit;
    }

    // ========== مخفی کردن تکه‌های مشعل وقتی خاموش است ==========
    @Override
    public Map<String, Boolean> getPartsVisibility() {
        Map<String, Boolean> parts = new HashMap<>();
        if (torchLit) {
            parts.put("torch_fire_frame_01", true);
            parts.put("torch_fire_frame_02", true);
            parts.put("torch_fire_frame_03", true);
            parts.put("torch_fire_frame_04", true);
        } else {
            parts.put("torch_fire_frame_01", false);
            parts.put("torch_fire_frame_02", false);
            parts.put("torch_fire_frame_03", false);
            parts.put("torch_fire_frame_04", false);
        }
        return parts;
    }
}