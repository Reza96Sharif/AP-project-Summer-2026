package Ap.Sut.model.quests;

public class StoryQuest extends Quest {

    private String requiredStage;

    public StoryQuest(String id, String name, String description,
                      QuestPriority priority, String requiredStage, Reward reward) {
        super(id, name, description, QuestType.STORY, priority, 1, reward);
        this.requiredStage = requiredStage;
    }

    @Override
    public void updateProgress() {
        // Progress is updated when stage is completed
        // In real implementation, this would check if stage is completed
    }

    @Override
    public String getProgressText() {
        return "Complete stage: " + requiredStage + " (" + (isCompleted ? "DONE" : "PENDING") + ")";
    }

    public String getRequiredStage() { return requiredStage; }
}
