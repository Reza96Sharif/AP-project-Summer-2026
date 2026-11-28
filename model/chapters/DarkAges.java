package Ap.Sut.model.chapters;


import Ap.Sut.model.chapters.Chapter;
import Ap.Sut.model.stages.NormalStage;
import Ap.Sut.model.stages.Stage;
import Ap.Sut.model.stages.special.PlantWhatYouGetStage;
import Ap.Sut.model.stages.special.SaveOurSeedsStage;

public class DarkAges extends Chapter {

    public DarkAges() {
        super("Dark Ages");
        initializeStages();
    }

    @Override
    public void initializeStages() {
        Stage stage1 = new NormalStage("Dark Ages Stage 1", 6, 125);
        stage1.setDescription("Welcome to the Dark Ages!");
        addStage(stage1);

        Stage stage2 = new SaveOurSeedsStage("Dark Ages Stage 2", 7, 150);
        addStage(stage2);

        Stage stage3 = new PlantWhatYouGetStage("Dark Ages Stage 3", 8, 175);
        addStage(stage3);

        Stage stage4 = new NormalStage("Dark Ages Stage 4", 9, 225);
        stage4.setDescription("Boss Stage!");
        addStage(stage4);

        this.isUnlocked = false;
    }

    @Override
    public String getDescription() {
        return "Dark Ages - No sun from the sky!";
    }
}
