package com.mealprep.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "staff")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Staff {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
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
    
    @NotNull(message = "Joining date is required")
    private LocalDate joiningDate;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "business_id", nullable = true)
    private Business business;
    
    // Constructors
    public Staff() {}
    
    public Staff(String name, String responsibility, String offDay, String restTime, BigDecimal salary, LocalDate joiningDate) {
        this.name = name;
        this.responsibility = responsibility;
        this.offDay = offDay;
        this.restTime = restTime;
        this.salary = salary;
        this.joiningDate = joiningDate;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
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
    
    public Business getBusiness() {
        return business;
    }
    
    public void setBusiness(Business business) {
        this.business = business;
    }
}
