package com.mealprep.dto;

import com.mealprep.entity.StaffStatus;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public class StaffRequest {
    
    @NotBlank(message = "Name is required")
    @Size(max = 100, message = "Name must not exceed 100 characters")
    private String name;
    
    @NotBlank(message = "Responsibility is required")
    @Size(max = 255, message = "Responsibility must not exceed 255 characters")
    private String responsibility;
    
    @NotBlank(message = "Off day is required")
    @Size(max = 50, message = "Off day must not exceed 50 characters")
    private String offDay;
    
    @NotBlank(message = "Rest time is required")
    @Size(max = 50, message = "Rest time must not exceed 50 characters")
    private String restTime;
    
    @NotNull(message = "Salary is required")
    @DecimalMin(value = "0.0", message = "Salary must be non-negative")
    private BigDecimal salary;
    
    // Joining date is optional - will be auto-generated if not provided
    private LocalDate joiningDate;
    
    // Constructors
    public StaffRequest() {}
    
    // Getters and Setters
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getResponsibility() {
        return responsibility;
    }
    
    public void setResponsibility(String responsibility) {
        this.responsibility = responsibility;
    }
    
    public String getOffDay() {
        return offDay;
    }
    
    public void setOffDay(String offDay) {
        this.offDay = offDay;
    }
    
    public String getRestTime() {
        return restTime;
    }
    
    public void setRestTime(String restTime) {
        this.restTime = restTime;
    }
    
    public BigDecimal getSalary() {
        return salary;
    }
    
    public void setSalary(BigDecimal salary) {
        this.salary = salary;
    }
    
    public LocalDate getJoiningDate() {
        return joiningDate;
    }
    
    public void setJoiningDate(LocalDate joiningDate) {
        this.joiningDate = joiningDate;
    }
}
