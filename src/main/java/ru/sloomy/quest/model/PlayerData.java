package ru.sloomy.quest.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class PlayerData {

    private final UUID uuid;
    private int currency;
    private String alliance;
    private final List<String> questIds = new ArrayList<>();
    private final Map<String, Integer> progress = new HashMap<>();
    private final Map<String, Boolean> completed = new HashMap<>();
    private long personalRefresh;

    public PlayerData(UUID uuid) {
        this.uuid = uuid;
        this.currency = 0;
        this.personalRefresh = 0;
    }

    public UUID getUuid() {
        return uuid;
    }

    public int getCurrency() {
        return currency;
    }

    public void setCurrency(int currency) {
        this.currency = Math.max(0, currency);
    }

    public void addCurrency(int amount) {
        this.currency = Math.max(0, this.currency + amount);
    }

    public boolean takeCurrency(int amount) {
        if (currency < amount) return false;
        currency -= amount;
        return true;
    }

    public String getAlliance() {
        return alliance;
    }

    public void setAlliance(String alliance) {
        this.alliance = alliance;
    }

    public List<String> getQuestIds() {
        return questIds;
    }

    public void setQuestIds(List<String> ids) {
        questIds.clear();
        if (ids != null) {
            questIds.addAll(ids);
        }
    }

    public int getProgress(String questId) {
        return progress.getOrDefault(questId, 0);
    }

    public void setProgress(String questId, int value) {
        progress.put(questId, value);
    }

    public boolean isCompleted(String questId) {
        return completed.getOrDefault(questId, false);
    }

    public void setCompleted(String questId, boolean value) {
        completed.put(questId, value);
    }

    public Map<String, Integer> getProgressMap() {
        return progress;
    }

    public Map<String, Boolean> getCompletedMap() {
        return completed;
    }

    public void clearQuestProgress() {
        progress.clear();
        completed.clear();
        questIds.clear();
    }

    public long getPersonalRefresh() {
        return personalRefresh;
    }

    public void setPersonalRefresh(long personalRefresh) {
        this.personalRefresh = personalRefresh;
    }
}
