package com.hackathon.backend.model.enums;

public enum CompetitionStatus {
    NOT_STARTED,
    ROUND_I_ACTIVE,
    ROUND_II_ACTIVE,
    STOPPED,
    COMPLETED,

    // Legacy values for existing MongoDB records
    MORNING_ACTIVE,
    EVENING_ACTIVE
}