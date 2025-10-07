package com.mealprep.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@JsonIgnoreProperties(ignoreUnknown = true)
public class StepRequest {
    
    @NotBlank(message = "Step text is required")
    @Size(max = 1000, message = "Step text must not exceed 1000 characters")
    private String text;
    
    @Size(max = 100, message = "Heat must not exceed 100 characters")
    private String heat;
    
    @Size(max = 100, message = "Temperature must not exceed 100 characters")
    private String temperature;
    
    @Size(max = 100, message = "Time must not exceed 100 characters")
    private String time;
    
    // Constructors
    public StepRequest() {}
    
    public StepRequest(String text, String heat, String temperature, String time) {
        this.text = text;
        this.heat = heat;
        this.temperature = temperature;
        this.time = time;
    }
    
    // Getters and Setters
    public String getText() {
        return text;
    }
    
    public void setText(String text) {
        this.text = text;
    }
    
    public String getHeat() {
        return heat;
    }
    
    public void setHeat(String heat) {
        this.heat = heat;
    }
    
    public String getTemperature() {
        return temperature;
    }
    
    public void setTemperature(String temperature) {
        this.temperature = temperature;
    }
    
    public String getTime() {
        return time;
    }
    
    public void setTime(String time) {
        this.time = time;
    }
}
