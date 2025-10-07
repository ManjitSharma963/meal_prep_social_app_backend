package com.mealprep.entity;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.mealprep.config.DifficultyLevelDeserializer;

@JsonDeserialize(using = DifficultyLevelDeserializer.class)
public enum DifficultyLevel {
    EASY,
    MEDIUM,
    HARD,
    LOW,
    MEDIUM_HIGH,
    HIGH,
    ROOM_TEMPERATURE
}
