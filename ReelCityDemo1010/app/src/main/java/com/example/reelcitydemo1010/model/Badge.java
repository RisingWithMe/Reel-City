package com.example.reelcitydemo1010.model;

public class Badge {
    private final String emoji;
    private final String title;
    private final String description;
    private final boolean unlocked;

    public Badge(String emoji, String title, String description, boolean unlocked) {
        this.emoji = emoji;
        this.title = title;
        this.description = description;
        this.unlocked = unlocked;
    }

    public String getEmoji() {
        return emoji;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public boolean isUnlocked() {
        return unlocked;
    }
}
