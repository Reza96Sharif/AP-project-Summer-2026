package Ap.Sut.model.chapters;


import Ap.Sut.model.chapters.Chapter;
import Ap.Sut.model.stages.NormalStage;
import Ap.Sut.model.stages.Stage;
import Ap.Sut.model.stages.special.LoveYourPlantsStage;
import Ap.Sut.model.stages.special.NightOpsStage;

public class BigWaveBeach extends Chapter {

    public BigWaveBeach() {
        super("Big Wave Beach");
        initializeStages();
    }

    @Override
    public void initializeStages() {
        Stage stage1 = new NormalStage("Beach Stage 1", 5, 100);
        stage1.setDescription("Welcome to the beach!");
        addStage(stage1);

        Stage stage2 = new NightOpsStage("Beach Stage 2", 6, 125);
        addStage(stage2);

        Stage stage3 = new LoveYourPlantsStage("Beach Stage 3", 7, 150);
        addStage(stage3);

        Stage stage4 = new NormalStage("Beach Stage 4", 8, 200);
        stage4.setDescription("Boss Stage!");
        addStage(stage4);

        this.isUnlocked = false;
    }

    @Override
    public String getDescription() {
        return "Big Wave Beach - Watch out for the tide!";
    }
}
