package com.study.model;

public class StudyRecord {
    private Integer id;
    private String subject;
    private Double duration;
    private String date;
    private String notes;
    private String photoPath;
    private Integer userId;
    private String createdAt;

    public StudyRecord() {
    }

    public StudyRecord(Integer id, String subject, Double duration, String date, String notes, String photoPath, Integer userId, String createdAt) {
        this.id = id;
        this.subject = subject;
        this.duration = duration;
        this.date = date;
        this.notes = notes;
        this.photoPath = photoPath;
        this.userId = userId;
        this.createdAt = createdAt;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public Double getDuration() {
        return duration;
    }

    public void setDuration(Double duration) {
        this.duration = duration;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getPhotoPath() {
        return photoPath;
    }

    public void setPhotoPath(String photoPath) {
        this.photoPath = photoPath;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }
}

