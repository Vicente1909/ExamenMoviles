package com.example.moodtracker;

public class MoodEntry {
    private String date;
    private int moodLevel;
    private String activities;
    private String places;
    private String events;

    public MoodEntry(String date, int moodLevel, String activities, String places, String events) {
        this.date = date;
        this.moodLevel = moodLevel;
        this.activities = activities;
        this.places = places;
        this.events = events;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public int getMoodLevel() {
        return moodLevel;
    }

    public void setMoodLevel(int moodLevel) {
        this.moodLevel = moodLevel;
    }

    public String getActivities() {
        return activities;
    }

    public void setActivities(String activities) {
        this.activities = activities;
    }

    public String getPlaces() {
        return places;
    }

    public void setPlaces(String places) {
        this.places = places;
    }

    public String getEvents() {
        return events;
    }

    public void setEvents(String events) {
        this.events = events;
    }
}