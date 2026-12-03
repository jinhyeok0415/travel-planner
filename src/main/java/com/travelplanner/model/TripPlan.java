package com.travelplanner.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class TripPlan {
    private int id, itemCount;
    private String title;
    private LocalDate startDate, endDate;

    public int getId() { return id; }
    public void setId(int v) { id = v; }
    public int getItemCount() { return itemCount; }
    public void setItemCount(int v) { itemCount = v; }
    public String getTitle() { return title; }
    public void setTitle(String v) { title = v; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate v) { startDate = v; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate v) { endDate = v; }

    /** 여행 일수 (시작일 = 1일차). */
    public int getDays() { return (int) ChronoUnit.DAYS.between(startDate, endDate) + 1; }
}
