package com.perutravel.backend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "itinerary_items")
public class ItineraryItemEntity {

    @Id
    @Column(length = 64)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "itinerary_id", nullable = false)
    private ItineraryEntity itinerary;

    @Column(name = "day_number", nullable = false)
    private int dayNumber;

    @Column(name = "sort_order", nullable = false)
    private int sortOrder = 0;

    @Column(name = "time_label", nullable = false, length = 40)
    private String timeLabel;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(name = "place_id", length = 80)
    private String placeId;

    @Column(nullable = false, length = 800)
    private String notes = "";

    public ItineraryItemEntity() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public ItineraryEntity getItinerary() { return itinerary; }
    public void setItinerary(ItineraryEntity itinerary) { this.itinerary = itinerary; }
    public int getDayNumber() { return dayNumber; }
    public void setDayNumber(int dayNumber) { this.dayNumber = dayNumber; }
    public int getSortOrder() { return sortOrder; }
    public void setSortOrder(int sortOrder) { this.sortOrder = sortOrder; }
    public String getTimeLabel() { return timeLabel; }
    public void setTimeLabel(String timeLabel) { this.timeLabel = timeLabel; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getPlaceId() { return placeId; }
    public void setPlaceId(String placeId) { this.placeId = placeId; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
