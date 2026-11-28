package Ap.Sut.model.chapters;

import Ap.Sut.model.stages.Stage;
import java.util.ArrayList;
import java.util.List;

public abstract class Chapter {

    protected String name;
    protected List<Stage> stages;
    protected boolean isUnlocked;
    protected int currentStageIndex;

    public Chapter(String name) {
        this.name = name;
        this.stages = new ArrayList<>();
        this.isUnlocked = false;
        this.currentStageIndex = 0;
    }

    // در فایل Ap/Sut/model/chapters/Chapter.java
    public String getStageUniqueId(int index) {
        if (index >= 0 && index < stages.size()) {
            return this.name + "_" + index; // مثلاً "AncientEgypt_0"
        }
        return null;
    }
    public abstract void initializeStages();
    public abstract String getDescription();

    public void addStage(Stage stage) {
        stages.add(stage);
    }

    public Stage getCurrentStage() {
        if (currentStageIndex < stages.size()) {
            return stages.get(currentStageIndex);
        }
        return null;
    }

    public Stage getStage(int index) {
        if (index >= 0 && index < stages.size()) {
            return stages.get(index);
        }
        return null;
    }

    public void nextStage() {
        if (currentStageIndex < stages.size() - 1) {
            currentStageIndex++;
        }
    }

    public boolean isComplete() {
        // ========== چک کن همه استیج‌ها کامل شدن ==========
        for (Stage stage : stages) {
            if (!stage.isCompleted()) {
                return false;
            }
        }
        return true;
    }

    public void unlock() {
        this.isUnlocked = true;
        // ========== وقتی چپتر آنلاک میشه، استیج اول رو هم آنلاک کن ==========
        if (!stages.isEmpty()) {
            stages.get(0).unlock();
        }
    }

    // ========== وقتی استیجی کامل میشه ==========
    public void completeStage(int stageIndex) {
        if (stageIndex >= 0 && stageIndex < stages.size()) {
            Stage stage = stages.get(stageIndex);
            stage.complete();

            // ========== آنلاک کردن استیج بعدی ==========
            if (stageIndex + 1 < stages.size()) {
                stages.get(stageIndex + 1).unlock();
                System.out.println("🔓 Stage " + (stageIndex + 2) + " unlocked!");
            }

            // ========== اگه همه استیج‌ها تموم شدن ==========
            if (isComplete()) {
                System.out.println("✅ Chapter '" + name + "' COMPLETED!");
            }
        }
    }

    public String getName() { return name; }
    public List<Stage> getStages() { return stages; }
    public boolean isUnlocked() { return isUnlocked; }
    public int getCurrentStageIndex() { return currentStageIndex; }
    public int getTotalStages() { return stages.size(); }
}
