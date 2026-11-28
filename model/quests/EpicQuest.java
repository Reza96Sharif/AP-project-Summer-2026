package Ap.Sut.model.quests;

public class EpicQuest extends Quest {

    public EpicQuest(String id, String name, String description,
                     QuestPriority priority, int target, Reward reward) {
        super(id, name, description, QuestType.EPIC, priority, target, reward);
    }

    public EpicQuest(String id, String name, String description,
                     QuestPriority priority, int target, Reward reward, String variable) {
        super(id, name, description, QuestType.EPIC, priority, target, reward, variable);
    }

    @Override
    public void updateProgress() {
        // Epic quests progress based on game events
    }

    @Override
    public String getProgressText() {
        return progress + "/" + target + " " + description;
    }
}
