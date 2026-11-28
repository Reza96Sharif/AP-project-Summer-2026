package Ap.Sut.model.quests;

public class MainQuest extends Quest {

    public MainQuest(String id, String name, String description,
                     QuestPriority priority, int target, Reward reward) {
        super(id, name, description, QuestType.STORY, priority, target, reward);
    }

    public MainQuest(String id, String name, String description,
                     QuestPriority priority, int target, Reward reward, String variable) {
        super(id, name, description, QuestType.STORY, priority, target, reward, variable);
    }

    @Override
    public void updateProgress() {
        // Main quests progress based on story progression
    }

    @Override
    public String getProgressText() {
        return progress + "/" + target + " " + description;
    }
}
