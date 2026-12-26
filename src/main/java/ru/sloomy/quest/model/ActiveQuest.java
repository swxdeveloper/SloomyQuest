package ru.sloomy.quest.model;

public class ActiveQuest {

    private final QuestDefinition definition;
    private int progress;
    private boolean completed;

    public ActiveQuest(QuestDefinition definition) {
        this.definition = definition;
        this.progress = 0;
        this.completed = false;
    }

    public ActiveQuest(QuestDefinition definition, int progress, boolean completed) {
        this.definition = definition;
        this.progress = progress;
        this.completed = completed;
    }

    public QuestDefinition getDefinition() {
        return definition;
    }

    public int getProgress() {
        return progress;
    }

    public void setProgress(int progress) {
        this.progress = progress;
    }

    public void addProgress(int amount) {
        if (completed) return;
        progress = Math.min(progress + amount, definition.getAmount());
        if (progress >= definition.getAmount()) {
            completed = true;
        }
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }
}
