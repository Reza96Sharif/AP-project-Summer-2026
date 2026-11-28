package Ap.Sut.model.chapters;

import Ap.Sut.model.stages.NormalStage;
import Ap.Sut.model.stages.Stage;
import Ap.Sut.model.stages.special.ConveyorBeltStage;
import Ap.Sut.model.stages.special.DeadLineStage;
import Ap.Sut.model.stages.special.ZombossStage;

public class AncientEgypt extends Chapter {

    public AncientEgypt() {
        super("Ancient Egypt");
        initializeStages();
        this.isUnlocked = true;
    }

    @Override
    public void initializeStages() {
        // مرحله ۱: معمولی
        Stage stage1 = new NormalStage("Egypt Stage 1", 3, 1000);
        stage1.setDescription("Welcome to Ancient Egypt!");
        stage1.unlock();
        addStage(stage1);

        // مرحله ۲: نوار کناری
        Stage stage2 = new ConveyorBeltStage("Egypt Stage 2", 4, 1500);
        stage2.setDescription("The pyramids are watching...");
        addStage(stage2);

        // مرحله ۳: ددلاین
        Stage stage3 = new DeadLineStage("Egypt Stage 3", 5, 2000);
        stage3.setDescription("Zombies must NOT cross the line!");
        addStage(stage3);

        // مرحله ۴: باس (زامباس)
        Stage stage4 = new ZombossStage("Egypt Stage 4", 6, 2500);
        stage4.setDescription("The Final Boss: Zomboss!");
        addStage(stage4);
    }

    @Override
    public String getDescription() {
        return "Ancient Egypt - The land of pyramids and mummies!";
    }
}