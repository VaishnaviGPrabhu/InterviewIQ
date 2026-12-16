package com.interviewiq.entity;

/**
 * Difficulty selection for an interview session, including MIXED across all levels.
 */
public enum SessionDifficulty {
    BEGINNER("Beginner"),
    INTERMEDIATE("Intermediate"),
    ADVANCED("Advanced"),
    MIXED("Mixed");

    private final String displayName;

    SessionDifficulty(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
