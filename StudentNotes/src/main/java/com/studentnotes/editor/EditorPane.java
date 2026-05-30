package com.studentnotes.editor;

import com.studentnotes.clipboard.ClipboardListener;
import com.studentnotes.model.Note;
import com.studentnotes.storage.StorageManager;
import javafx.concurrent.Worker;
import javafx.scene.layout.StackPane;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;

import java.io.IOException;
import java.nio.file.Path;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

public class EditorPane extends StackPane {

    private final WebView webView;
    private final WebEngine engine;
    private final StorageManager storage;
    private final ClipboardListener clipboardListener;

    private Note currentNote;
    private boolean editorReady = false;

    private final ScheduledExecutorService scheduler =
        Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "autosave");
            t.setDaemon(true); return t;
        });
    private ScheduledFuture<?> autoSaveTask;

    public EditorPane(StorageManager storage) {
        this.storage = storage;
        this.webView = new WebView();
        this.engine = webView.getEngine();
        getChildren().add(webView);

        // Allow local file access for media
        engine.setJavaScriptEnabled(true);

        this.clipboardListener = new ClipboardListener(new ClipboardListener.ClipboardCallback() {
            @Override
            public void onText(String text) {
                if (currentNote != null && editorReady) {
                    String escaped = text.replace("\\", "\\\\").replace("'", "\\'")
                                        .replace("\n", "\\n").replace("\r", "");
                    js("insertText('" + escaped + "')");
                }
            }
            @Override
            public void onImage(byte[] pngBytes, String filename) {
                if (currentNote == null || !editorReady) return;
                try {
                    Path saved = storage.saveMedia(currentNote.getStudentName(), currentNote.getCourseName(), filename, pngBytes);
                    js("insertImage('" + saved.toUri().toString() + "')");
                    currentNote.addMediaPath(filename);
                } catch (IOException e) { e.printStackTrace(); }
            }
        });

        startAutoSave();
    }

    public void loadNote(Note note) {
        this.currentNote = note;
        this.editorReady = false;

        String mediaBaseUrl = storage.getMediaDir(note.getStudentName(), note.getCourseName()).toUri().toString();
        String html = EditorTemplate.build(mediaBaseUrl);

        engine.getLoadWorker().stateProperty().addListener((obs, o, n) -> {
            if (n == Worker.State.SUCCEEDED) {
                editorReady = true;
                if (note.getHtmlContent() != null && !note.getHtmlContent().isEmpty()) {
                    String content = note.getHtmlContent()
                        .replace("\\", "\\\\").replace("'", "\\'")
                        .replace("\n", "\\n").replace("\r", "");
                    js("setContent('" + content + "')");
                }
            }
        });
        engine.loadContent(html);
    }

    public void execCommand(String cmd, String val) {
        if (!editorReady) return;
        if (val != null) {
            String safeVal = val.replace("'", "\\'");
            js("execCmd('" + cmd + "','" + safeVal + "')");
        } else {
            js("execCmd('" + cmd + "')");
        }
    }

    public void insertLocalImage(Path imagePath) {
        if (!editorReady || currentNote == null) return;
        js("insertImage('" + imagePath.toUri().toString() + "')");
    }

    public void insertLocalVideo(Path videoPath) {
        if (!editorReady || currentNote == null) return;
        js("insertVideo('" + videoPath.toUri().toString() + "')");
    }

    public void insertTextBox() {
        if (!editorReady || currentNote == null) return;
        js("insertTextBox()");
    }

    public void deleteSelected() {
        if (!editorReady) return;
        js("deleteSelected()");
    }

    public void insertLinkBox(String path) {
        if (!editorReady || currentNote == null) return;
        String escaped = path.replace("\\", "\\\\").replace("'", "\\'");
        js("insertLinkBox('" + escaped + "')");
    }

    public void setAutoPaste(boolean enabled) { clipboardListener.setEnabled(enabled); }
    public boolean isAutoPasteEnabled() { return clipboardListener.isEnabled(); }

    public void saveNow() {
        if (currentNote == null || !editorReady) return;
        try {
            Object result = engine.executeScript("getContent()");
            if (result instanceof String html) {
                currentNote.setHtmlContent(html);
                storage.saveNote(currentNote);
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    public Note getCurrentNote() { return currentNote; }

    private void js(String script) {
        javafx.application.Platform.runLater(() -> {
            try { engine.executeScript(script); } catch (Exception e) { e.printStackTrace(); }
        });
    }

    private void startAutoSave() {
        autoSaveTask = scheduler.scheduleAtFixedRate(() ->
            javafx.application.Platform.runLater(this::saveNow), 5, 5, TimeUnit.SECONDS);
    }

    public void shutdown() {
        if (autoSaveTask != null) autoSaveTask.cancel(false);
        scheduler.shutdownNow();
        clipboardListener.shutdown();
    }
}
