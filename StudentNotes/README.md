# 📒 StudentNotes — Full Setup Guide

## Requirements
| Tool | Version |
|------|---------|
| Java | 17+ (JDK, not JRE) |
| Maven | 3.8+ |

---

## Project Structure

```
StudentNotes/
├── pom.xml
└── src/main/
    ├── java/com/studentnotes/
    │   ├── Main.java                      ← Entry point
    │   ├── model/
    │   │   ├── Note.java
    │   │   └── Course.java
    │   ├── storage/
    │   │   └── StorageManager.java        ← All file I/O
    │   ├── clipboard/
    │   │   └── ClipboardListener.java     ← Background clipboard watcher
    │   ├── editor/
    │   │   ├── EditorPane.java            ← JavaFX WebView + Quill.js
    │   │   └── EditorTemplate.java        ← HTML/JS template
    │   └── ui/
    │       └── MainWindow.java            ← 3-tab UI
    └── resources/
        └── styles.css
```

Data is saved to: `~/StudentNotes/{StudentName}/{CourseName}/`

---

## Run (Development)

```bash
# From the StudentNotes/ folder:
mvn javafx:run
```

## Build fat JAR

```bash
mvn clean package
java --module-path <path-to-javafx-sdk/lib> \
     --add-modules javafx.controls,javafx.fxml,javafx.web,javafx.swing \
     -jar target/StudentNotes-1.0-SNAPSHOT.jar
```

---

## How to Use

### Step 1 — Dashboard Tab
1. Click **+ New Student** → enter your name
2. Click **+ New Course** → enter course name (e.g. "Physics")
3. Select a course and click **Open in Explorer →**

### Step 2 — Explorer Tab
1. Click **+ New Note** → enter a title
2. Double-click any note to open it in the Editor

### Step 3 — Editor Tab
- Type freely using the Word-like Quill toolbar
- Click **🖼 Insert Image** or **🎬 Insert Video** to embed media
- Toggle **📋 Auto-Paste** ON → anything you copy (text or image) appears instantly in the editor
- Notes are **auto-saved every 5 seconds**; click **💾 Save** to force-save immediately

---

## Feature Roadmap (Next Steps)

- [ ] Search across all notes
- [ ] Pin important notes
- [ ] Export note as PDF
- [ ] Dark mode
- [ ] AI summary (Anthropic API integration)
- [ ] Note tags / labels
- [ ] Multiple pages (simulated A4 page breaks)

---

## Architecture Notes

| Layer | Tech |
|-------|------|
| UI | JavaFX (TabPane, ListView, SplitPane) |
| Editor | JavaFX WebView + Quill.js 1.3.7 (CDN) |
| Storage | Local filesystem, JSON via Gson |
| Clipboard | `java.awt.Toolkit` + background thread (300ms poll) |
| Auto-save | `ScheduledExecutorService` (5s interval) |

**Performance rules followed:**
- UI thread never blocked (clipboard + save run on daemon threads)
- Notes loaded lazily (only when opened)
- Images stored as separate files, not Base64 in JSON
- WebView only initialised once; content swapped via `executeScript()`
