package com.interviewiq.entity;

/**
 * Target engineering roles supported across the question bank and interview setup.
 */
public enum Role {
    JAVA_DEVELOPER("Java Developer"),
    SOFTWARE_DEVELOPER("Software Developer"),
    DATA_SCIENTIST("Data Scientist"),
    AI_ML_ENGINEER("AI/ML Engineer");

    private final String displayName;

    Role(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
