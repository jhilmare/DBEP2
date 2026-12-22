package com.perutravel.backend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "places")
public class PlaceEntity {

    @Id
    @Column(length = 80)
    private String id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, length = 80)
    private String region;

    @Column(nullable = false, length = 40)
    private String category;

    @Column(nullable = false, length = 400)
    private String summary;

    @Column(nullable = false, length = 2000)
    private String description;

    @Column(name = "altitude_meters", nullable = false)
    private int altitudeMeters;

    @Column(name = "best_season", nullable = false, length = 120)
    private String bestSeason;

    @Column(length = 250)
    private String address;

    @Column(nullable = false)
    private double latitude;

    @Column(nullable = false)
    private double longitude;

    @Column(name = "photo_url", length = 500)
    private String photoUrl;

    @Column(name = "popularity_score", nullable = false)
    private int popularityScore = 0;

    @Column(name = "is_demo_data", nullable = false)
    private boolean demoData = false;

    public PlaceEntity() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getRegion() { return region; }
    public void setRegion(String region) { this.region = region; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public int getAltitudeMeters() { return altitudeMeters; }
    public void setAltitudeMeters(int altitudeMeters) { this.altitudeMeters = altitudeMeters; }
    public String getBestSeason() { return bestSeason; }
    public void setBestSeason(String bestSeason) { this.bestSeason = bestSeason; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }
    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }
    public String getPhotoUrl() { return photoUrl; }
    public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }
    public int getPopularityScore() { return popularityScore; }
    public void setPopularityScore(int popularityScore) { this.popularityScore = popularityScore; }
    public boolean isDemoData() { return demoData; }
    public void setDemoData(boolean demoData) { this.demoData = demoData; }
}
