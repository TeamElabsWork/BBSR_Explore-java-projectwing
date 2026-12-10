package com.bbsrexplore.entity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
@Entity
@Table(name = "itineraries")
public class Itinerary {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "itinerary_id")
    private Long itineraryId;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    @Column(name = "itinerary_name", nullable = false,
            length = 200)
    private String itineraryName;
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
    @Column(name = "travel_date")
    private LocalDate travelDate;
    @Column(name = "budget_min", precision = 10, scale = 2)
    private BigDecimal budgetMin;
    @Column(name = "budget_max", precision = 10, scale = 2)
    private BigDecimal budgetMax;
    @Column(name = "created_at",
            insertable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at",
            insertable = false, updatable = false)
    private LocalDateTime updatedAt;
    // Default constructor
    public Itinerary() {
    }
    // Getters and setters
    public Long getItineraryId() {
        return itineraryId;
    }
    public void setItineraryId(Long itineraryId) {
        this.itineraryId = itineraryId;
    }
    public User getUser() {
        return user;
    }
    public void setUser(User user) {
        this.user = user;
    }
    public String getItineraryName() {
        return itineraryName;
    }
    public void setItineraryName(String itineraryName) {
        this.itineraryName = itineraryName;
    }
    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        this.description = description;
    }
    public LocalDate getTravelDate() {
        return travelDate;
    }
    public void setTravelDate(LocalDate travelDate) {
        this.travelDate = travelDate;
    }
    public BigDecimal getBudgetMin() {
        return budgetMin;
    }
    public void setBudgetMin(BigDecimal budgetMin) {
        this.budgetMin = budgetMin;
    }
    public BigDecimal getBudgetMax() {
        return budgetMax;
    }
    public void setBudgetMax(BigDecimal budgetMax) {
        this.budgetMax = budgetMax;
    }
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}