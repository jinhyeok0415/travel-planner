package com.travelplanner.model;

public class TripItem {
    private int id, planId, dayNo;
    private String memo;
    private Place place;

    public int getId() { return id; }
    public void setId(int v) { id = v; }
    public int getPlanId() { return planId; }
    public void setPlanId(int v) { planId = v; }
    public int getDayNo() { return dayNo; }
    public void setDayNo(int v) { dayNo = v; }
    public String getMemo() { return memo; }
    public void setMemo(String v) { memo = v; }
    public Place getPlace() { return place; }
    public void setPlace(Place v) { place = v; }
}
