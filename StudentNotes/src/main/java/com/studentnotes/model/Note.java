package com.studentnotes.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Note {
    private String id;
    private String title;
    private String htmlContent;   // stored as HTML from Quill editor
    private String courseName;
    private String studentName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<String> mediaPaths; // relative paths to images/videos

    public Note(String id, String title, String courseName, String studentName) {
        this.id = id;
        this.title = title;
        this.courseName = courseName;
        this.studentName = studentName;
        this.htmlContent = "";
        this.mediaPaths = new ArrayList<>();
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    // Getters & Setters
    public String getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getHtmlContent() { return htmlContent; }
    public void setHtmlContent(String htmlContent) {
        this.htmlContent = htmlContent;
        this.updatedAt = LocalDateTime.now();
    }
    public String getCourseName() { return courseName; }
    public String getStudentName() { return studentName; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public List<String> getMediaPaths() { return mediaPaths; }
    public void addMediaPath(String path) { mediaPaths.add(path); }

    @Override
    public String toString() { return title; }
}
