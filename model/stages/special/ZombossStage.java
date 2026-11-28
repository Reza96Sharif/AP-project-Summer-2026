package Ap.Sut.model.stages.special;

import Ap.Sut.model.game.Game;
import Ap.Sut.model.stages.Stage;
import Ap.Sut.model.zombies.special.ZombossZombie;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ZombossStage extends Stage {

    public ZombossStage(String name, int waveCount, int difficulty) {
        super(name, waveCount, difficulty);
    }

    @Override
    public void setupGame(Game game) {
        this.game = game;
        // تنظیم حالت باس
        game.setStageType("Boss");
        game.setConveyorBelt(true); // گیاهان از نوار می‌آیند
        game.setBossStage(true);

        // اضافه کردن زامباس به بازی
        ZombossZombie boss = new ZombossZombie();
        boss.setGameRef(game);
        game.setBossZombie(boss);

        // هیچ موجی اضافه نمی‌کنیم! (مهم)
        // game.addWave(wave) حذف شد

        // تنظیم گیاهان قابل کاشت از گیاهان آنلاک‌شده کاربر
        if (game.getCurrentUser() != null) {
            game.setAvailablePlants(new ArrayList<>(game.getCurrentUser().getUnlockedPlants()));
        } else {
            game.setAvailablePlants(Arrays.asList("Sunflower", "Peashooter", "WallNut"));
        }
    }

    @Override
    public String getStageType() {
        return "Boss";
    }
}