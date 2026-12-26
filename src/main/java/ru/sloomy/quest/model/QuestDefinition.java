package ru.sloomy.quest.model;

import org.bukkit.Material;

public class QuestDefinition {

    private final String id;
    private final QuestType type;
    private final String target;
    private final int amount;
    private final int reward;
    private final Material icon;
    private final String name;
    private final String description;

    public QuestDefinition(String id, QuestType type, String target, int amount,
                           int reward, Material icon, String name, String description) {
        this.id = id;
        this.type = type;
        this.target = target;
        this.amount = amount;
        this.reward = reward;
        this.icon = icon;
        this.name = name;
        this.description = description;
    }

    public String getId() {
        return id;
    }

    public QuestType getType() {
        return type;
    }

    public String getTarget() {
        return target;
    }

    public int getAmount() {
        return amount;
    }

    public int getReward() {
        return reward;
    }

    public Material getIcon() {
        return icon;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }
}
