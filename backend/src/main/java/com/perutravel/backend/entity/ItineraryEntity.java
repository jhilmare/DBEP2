package com.perutravel.backend.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "itineraries")
public class ItineraryEntity {

    @Id
    @Column(length = 64)
    private String id;

    @Column(name = "user_id", nullable = false, length = 64)
    private String userId;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(name = "start_date_iso", nullable = false, length = 20)
    private String startDateIso;

    @Column(name = "end_date_iso", nullable = false, length = 20)
    private String endDateIso;

    @Column(name = "days_count", nullable = false)
    private int daysCount;

    @Column(nullable = false, length = 1000)
    private String notes = "";

    @OneToMany(mappedBy = "itinerary", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("dayNumber ASC, sortOrder ASC, timeLabel ASC")
    private List<ItineraryItemEntity> items = new ArrayList<>();

    public ItineraryEntity() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getStartDateIso() { return startDateIso; }
    public void setStartDateIso(String startDateIso) { this.startDateIso = startDateIso; }
    public String getEndDateIso() { return endDateIso; }
    public void setEndDateIso(String endDateIso) { this.endDateIso = endDateIso; }
    public int getDaysCount() { return daysCount; }
    public void setDaysCount(int daysCount) { this.daysCount = daysCount; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public List<ItineraryItemEntity> getItems() { return items; }
    public void setItems(List<ItineraryItemEntity> items) { this.items = items; }
}
