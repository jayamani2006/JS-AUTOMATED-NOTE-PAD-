package com.studentnotes.model;

import java.util.ArrayList;
import java.util.List;

public class Course {
    private String name;
    private String studentName;
    private List<String> noteIds; // lazy-loaded by StorageManager

    public Course(String name, String studentName) {
        this.name = name;
        this.studentName = studentName;
        this.noteIds = new ArrayList<>();
    }

    public String getName() { return name; }
    public String getStudentName() { return studentName; }
    public List<String> getNoteIds() { return noteIds; }
    public void addNoteId(String id) { noteIds.add(id); }
    public void removeNoteId(String id) { noteIds.remove(id); }

    @Override
    public String toString() { return name; }
}
