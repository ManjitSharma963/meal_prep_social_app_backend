package com.mealprep.entity;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.mealprep.config.ExpenseCategoryDeserializer;

@JsonDeserialize(using = ExpenseCategoryDeserializer.class)
public enum ExpenseCategory {
    INGREDIENTS,
    GROCERY,
    PACKAGING,
    FURNITURE,
    EQUIPMENT,
    UTILITIES,
    RENT,
    SALARIES,
    MARKETING,
    TRANSPORTATION,
    MAINTENANCE,
    INSURANCE,
    OTHER
}
