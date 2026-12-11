package com.bbsrexplore.entity;
import jakarta.persistence.*;
import java.time.LocalTime;
import java.time.LocalDateTime;
@Entity
@Table(name = "itinerary_stops", uniqueConstraints = {
    @UniqueConstraint(
        name = "uq_itinerary_stop_order",
        columnNames = {"itinerary_id", "stop_order"}
    )
})
public class ItineraryStop {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "stop_id")
    private Long stopId;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "itinerary_id", nullable = false)
    private Itinerary itinerary;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "place_id", nullable = false)
    private Place place;
    @Column(name = "stop_order", nullable = false)
    private Integer stopOrder;
    @Column(name = "planned_arrival_time")
    private LocalTime plannedArrivalTime;
    @Column(name = "planned_departure_time")
    private LocalTime plannedDepartureTime;
    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;
    @Column(name = "created_at",
            insertable = false, updatable = false)
    private LocalDateTime createdAt;
    // Default constructor
    public ItineraryStop() {
    }
    // Getters and setters
    public Long getStopId() {
        return stopId;
    }
    public void setStopId(Long stopId) {
        this.stopId = stopId;
    }
    public Itinerary getItinerary() {
        return itinerary;
    }
    public void setItinerary(Itinerary itinerary) {
        this.itinerary = itinerary;
    }
    public Place getPlace() {
        return place;
    }
    public void setPlace(Place place) {
        this.place = place;
    }
    public Integer getStopOrder() {
        return stopOrder;
    }
    public void setStopOrder(Integer stopOrder) {
        this.stopOrder = stopOrder;
    }
    public LocalTime getPlannedArrivalTime() {
        return plannedArrivalTime;
    }
    public void setPlannedArrivalTime(LocalTime plannedArrivalTime) {
        this.plannedArrivalTime = plannedArrivalTime;
    }
    public LocalTime getPlannedDepartureTime() {
        return plannedDepartureTime;
    }
    public void setPlannedDepartureTime(LocalTime plannedDepartureTime) {
        this.plannedDepartureTime = plannedDepartureTime;
    }
    public String getNotes() {
        return notes;
    }
    public void setNotes(String notes) {
        this.notes = notes;
    }
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}