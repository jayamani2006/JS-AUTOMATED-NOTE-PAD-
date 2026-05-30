package com.studentnotes.storage;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import com.studentnotes.model.Course;
import com.studentnotes.model.Note;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Handles all disk I/O for notes, courses, and media.
 *
 * Directory layout:
 *   ~/StudentNotes/
 *     {studentName}/
 *       {CourseName}/
 *         notes/
 *           {noteId}.json
 *         media/
 *           img_xxx.png
 *           vid_xxx.mp4
 */
public class StorageManager {

    private static final String BASE_DIR_NAME = "StudentNotes";
    private final Path baseDir;
    private final Gson gson;

    public StorageManager() {
        this.baseDir = Paths.get(System.getProperty("user.home"), BASE_DIR_NAME);
        this.gson = new GsonBuilder()
                .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                .setPrettyPrinting()
                .create();
        ensureDir(baseDir);
    }

    // ── Student ──────────────────────────────────────────────

    public List<String> listStudents() {
        return listSubDirs(baseDir);
    }

    public void createStudent(String name) {
        ensureDir(baseDir.resolve(name));
    }

    // ── Courses ───────────────────────────────────────────────

    public List<Course> listCourses(String studentName) {
        Path studentDir = baseDir.resolve(studentName);
        List<Course> courses = new ArrayList<>();
        for (String name : listSubDirs(studentDir)) {
            courses.add(new Course(name, studentName));
        }
        return courses;
    }

    public Course createCourse(String studentName, String courseName) {
        Path courseDir = baseDir.resolve(studentName).resolve(courseName);
        ensureDir(courseDir.resolve("notes"));
        ensureDir(courseDir.resolve("media"));
        return new Course(courseName, studentName);
    }

    public void deleteCourse(String studentName, String courseName) throws IOException {
        Path courseDir = baseDir.resolve(studentName).resolve(courseName);
        deleteDirectory(courseDir);
    }

    // ── Notes ─────────────────────────────────────────────────

    /** Returns note metadata (no content loaded) for fast listing. */
    public List<Note> listNotes(String studentName, String courseName) {
        Path notesDir = baseDir.resolve(studentName).resolve(courseName).resolve("notes");
        List<Note> notes = new ArrayList<>();
        if (!Files.exists(notesDir)) return notes;

        try (DirectoryStream<Path> stream = Files.newDirectoryStream(notesDir, "*.json")) {
            for (Path p : stream) {
                try {
                    Note note = gson.fromJson(Files.readString(p), Note.class);
                    notes.add(note);
                } catch (Exception e) {
                    System.err.println("Skipping corrupt note: " + p);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return notes;
    }

    public Note createNote(String studentName, String courseName, String title) {
        String id = UUID.randomUUID().toString().substring(0, 8);
        Note note = new Note(id, title, courseName, studentName);
        saveNote(note);
        return note;
    }

    public void saveNote(Note note) {
        Path path = noteFilePath(note.getStudentName(), note.getCourseName(), note.getId());
        try {
            Files.writeString(path, gson.toJson(note));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void deleteNote(Note note) throws IOException {
        Path path = noteFilePath(note.getStudentName(), note.getCourseName(), note.getId());
        Files.deleteIfExists(path);
    }

    // ── Media ─────────────────────────────────────────────────

    public Path getMediaDir(String studentName, String courseName) {
        return baseDir.resolve(studentName).resolve(courseName).resolve("media");
    }

    /**
     * Saves raw bytes (image/video) to the course media folder.
     * Returns the saved file path.
     */
    public Path saveMedia(String studentName, String courseName, String filename, byte[] data) throws IOException {
        Path mediaDir = getMediaDir(studentName, courseName);
        ensureDir(mediaDir);
        Path dest = mediaDir.resolve(filename);
        Files.write(dest, data);
        return dest;
    }

    // ── Helpers ───────────────────────────────────────────────

    private Path noteFilePath(String studentName, String courseName, String noteId) {
        Path dir = baseDir.resolve(studentName).resolve(courseName).resolve("notes");
        ensureDir(dir);
        return dir.resolve(noteId + ".json");
    }

    private List<String> listSubDirs(Path dir) {
        List<String> result = new ArrayList<>();
        if (!Files.exists(dir)) return result;
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(dir)) {
            for (Path p : stream) {
                if (Files.isDirectory(p)) result.add(p.getFileName().toString());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return result;
    }

    private void ensureDir(Path dir) {
        try { Files.createDirectories(dir); }
        catch (IOException e) { e.printStackTrace(); }
    }

    private void deleteDirectory(Path dir) throws IOException {
        if (!Files.exists(dir)) return;
        Files.walk(dir)
             .sorted(Comparator.reverseOrder())
             .forEach(p -> { try { Files.delete(p); } catch (IOException e) { e.printStackTrace(); } });
    }

    // ── LocalDateTime adapter for Gson ────────────────────────

    static class LocalDateTimeAdapter extends TypeAdapter<LocalDateTime> {
        private static final DateTimeFormatter FMT = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
        @Override public void write(JsonWriter out, LocalDateTime v) throws IOException {
            out.value(v == null ? null : FMT.format(v));
        }
        @Override public LocalDateTime read(JsonReader in) throws IOException {
            String s = in.nextString();
            return s == null ? null : LocalDateTime.parse(s, FMT);
        }
    }
}
