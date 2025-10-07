package com.mealprep.config;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.mealprep.entity.ExpenseCategory;

import java.io.IOException;

public class ExpenseCategoryDeserializer extends JsonDeserializer<ExpenseCategory> {

    @Override
    public ExpenseCategory deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        String value = p.getText().trim();
        try {
            return ExpenseCategory.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            // Handle case-insensitive matching
            switch (value.toUpperCase()) {
                case "GROCERY":
                    return ExpenseCategory.GROCERY;
                case "PACKAGING":
                    return ExpenseCategory.PACKAGING;
                case "FURNITURE":
                    return ExpenseCategory.FURNITURE;
                case "INGREDIENTS":
                    return ExpenseCategory.INGREDIENTS;
                case "EQUIPMENT":
                    return ExpenseCategory.EQUIPMENT;
                case "UTILITIES":
                    return ExpenseCategory.UTILITIES;
                case "RENT":
                    return ExpenseCategory.RENT;
                case "SALARIES":
                    return ExpenseCategory.SALARIES;
                case "MARKETING":
                    return ExpenseCategory.MARKETING;
                case "TRANSPORTATION":
                    return ExpenseCategory.TRANSPORTATION;
                case "MAINTENANCE":
                    return ExpenseCategory.MAINTENANCE;
                case "INSURANCE":
                    return ExpenseCategory.INSURANCE;
                case "OTHER":
                    return ExpenseCategory.OTHER;
                default:
                    throw new IllegalArgumentException("Invalid ExpenseCategory value: " + value);
            }
        }
    }
}
