package com.mealprep.config;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;
import com.mealprep.entity.DifficultyLevel;

import java.io.IOException;

public class DifficultyLevelDeserializer extends JsonDeserializer<DifficultyLevel> {
    
    @Override
    public DifficultyLevel deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        JsonNode node = p.getCodec().readTree(p);
        String value = node.asText();
        
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        
        // Normalize the input (trim and convert to uppercase)
        String normalizedValue = value.trim().toUpperCase();
        
        // Handle different input formats
        switch (normalizedValue) {
            case "EASY":
            case "LOW":
                return DifficultyLevel.EASY;
            case "MEDIUM":
            case "MEDIUM-HIGH":
            case "MEDIUM_HIGH":
                return DifficultyLevel.MEDIUM;
            case "HARD":
            case "HIGH":
                return DifficultyLevel.HARD;
            case "ROOM-TEMPERATURE":
            case "ROOM_TEMPERATURE":
                return DifficultyLevel.ROOM_TEMPERATURE;
            default:
                // Try to match exactly
                try {
                    return DifficultyLevel.valueOf(normalizedValue);
                } catch (IllegalArgumentException e) {
                    throw new IOException("Invalid difficulty level: " + value + 
                        ". Valid values are: EASY, MEDIUM, HARD, LOW, MEDIUM_HIGH, HIGH, ROOM_TEMPERATURE");
                }
        }
    }
}
