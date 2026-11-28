package Ap.Sut.model.quests;

public abstract class Quest {

    protected String id;
    protected String name;
    protected String description;
    protected QuestType type;
    protected QuestPriority priority;
    protected int target;
    protected int progress;
    protected boolean isCompleted;
    protected boolean isClaimed;
    protected boolean isUnlocked;
    protected String unlockCondition;
    protected Reward reward;
    protected String variable;

    public Quest(String id, String name, String description, QuestType type,
                 QuestPriority priority, int target, Reward reward) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.type = type;
        this.priority = priority;
        this.target = target;
        this.progress = 0;
        this.isCompleted = false;
        this.isClaimed = false;
        this.isUnlocked = false;
        this.unlockCondition = null;
        this.reward = reward;
        this.variable = null;
    }

    public Quest(String id, String name, String description, QuestType type,
                 QuestPriority priority, int target, Reward reward, String variable) {
        this(id, name, description, type, priority, target, reward);
        this.variable = variable;
    }

    public abstract void updateProgress();
    public abstract String getProgressText();

    public void addProgress(int amount) {
        this.progress += amount;
        if (progress >= target) {
            progress = target;
            isCompleted = true;
            System.out.println("✅ Quest completed: " + name);
        }
    }

    public void claimReward() {
        if (!isCompleted || isClaimed) {
            System.out.println("Cannot claim reward!");
            return;
        }
        isClaimed = true;
        reward.apply();
        System.out.println("🎁 Reward claimed for: " + name);
    }

    public void setUnlockCondition(String condition) {
        this.unlockCondition = condition;
    }

    public void unlock() {
        this.isUnlocked = true;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public QuestType getType() { return type; }
    public QuestPriority getPriority() { return priority; }
    public int getTarget() { return target; }
    public int getProgress() { return progress; }
    public boolean isCompleted() { return isCompleted; }
    public boolean isClaimed() { return isClaimed; }
    public boolean isUnlocked() { return isUnlocked; }
    public String getUnlockCondition() { return unlockCondition; }
    public Reward getReward() { return reward; }
    public String getVariable() { return variable; }

    public String getStatusString() {
        if (!isUnlocked) {
            return "[LOCKED] " + name + " - " + description;
        }
        String status = isCompleted ? "[COMPLETED]" : (isClaimed ? "[CLAIMED]" : "[IN PROGRESS]");
        String varInfo = (variable != null && !variable.isEmpty()) ? " (" + variable + ")" : "";
        return status + " " + name + varInfo + ": " + progress + "/" + target + " - " + description;
    }
}
