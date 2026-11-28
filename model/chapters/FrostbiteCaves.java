package Ap.Sut.model.chapters;

import Ap.Sut.model.stages.NormalStage;
import Ap.Sut.model.stages.Stage;
import Ap.Sut.model.stages.special.DeadLineStage;

public class FrostbiteCaves extends Chapter {

    public FrostbiteCaves() {
        super("Frostbite Caves");
        initializeStages();
        this.isUnlocked = false;
    }

    @Override
    public void initializeStages() {
        // مرحله ۱: معمولی
        Stage stage1 = new NormalStage("Caves Stage 1", 4, 1000);
        stage1.setDescription("Welcome to the frozen caves!");
        // وقتی چپتر آنلاک بشه، stage1 هم آنلاک میشه (توی Chapter.unlock())
        addStage(stage1);

        // مرحله ۲: معمولی
        Stage stage2 = new NormalStage("Caves Stage 2", 5, 1500);
        stage2.setDescription("The cold is getting to you...");
        addStage(stage2);

        // مرحله ۳: خاص (Dead Line)
        Stage stage3 = new DeadLineStage("Caves Stage 3", 6, 2000);
        addStage(stage3);

        // مرحله ۴: باس
        Stage stage4 = new NormalStage("Caves Stage 4", 7, 2500);
        stage4.setDescription("Boss Stage!");
        addStage(stage4);
    }

    @Override
    public String getDescription() {
        return "Frostbite Caves - Freeze or be frozen!";
    }
}
