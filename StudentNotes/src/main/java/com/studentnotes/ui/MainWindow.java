package com.studentnotes.ui;

import com.studentnotes.editor.EditorPane;
import com.studentnotes.model.Course;
import com.studentnotes.model.Note;
import com.studentnotes.storage.StorageManager;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.File;
import java.util.List;

public class MainWindow {

    private final Stage stage;
    private final StorageManager storage;
    private final EditorPane editorPane;

    private String currentStudent;
    private Course currentCourse;

    private ListView<String> studentList;
    private ListView<Course> courseList;
    private ListView<Note> noteList;
    private Label statusLabel;
    private ToggleButton autoPasteToggle;
    private TabPane tabPane;

    public MainWindow(Stage stage) {
        this.stage = stage;
        this.storage = new StorageManager();
        this.editorPane = new EditorPane(storage);
    }

    public void show() {
        MenuBar menuBar = buildMenuBar();

        tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabPane.getTabs().addAll(
            new Tab("Dashboard", buildDashboard()),
            new Tab("Explorer",  buildExplorer()),
            new Tab("Editor",    buildEditorTab())
        );

        statusLabel = new Label("JS NotePad v1.0.0  |  JS SoftTools");
        statusLabel.setStyle("-fx-padding:3 8; -fx-font-size:11;");
        HBox statusBar = new HBox(statusLabel);
        statusBar.setStyle("-fx-background-color:#efefef; -fx-border-color:#ccc; -fx-border-width:1 0 0 0;");

        BorderPane root = new BorderPane();
        root.setTop(menuBar);
        root.setCenter(tabPane);
        root.setBottom(statusBar);

        Scene scene = new Scene(root, 1200, 760);
        stage.setTitle("JS NotePad");
        stage.setScene(scene);
        stage.setOnCloseRequest(e -> editorPane.shutdown());
        stage.show();
        refreshStudents();
    }

    private MenuBar buildMenuBar() {
        Menu fileMenu = new Menu("File");
        MenuItem newNote = new MenuItem("New Note");
        newNote.setOnAction(e -> createNote());
        MenuItem save = new MenuItem("Save");
        save.setOnAction(e -> { editorPane.saveNow(); status("Saved"); });
        MenuItem exit = new MenuItem("Exit");
        exit.setOnAction(e -> stage.close());
        fileMenu.getItems().addAll(newNote, save, new SeparatorMenuItem(), exit);

        Menu insertMenu = new Menu("Insert");
        MenuItem insTextBox = new MenuItem("Text Box");
        insTextBox.setOnAction(e -> editorPane.insertTextBox());
        MenuItem insImg = new MenuItem("Image from File");
        insImg.setOnAction(e -> insertImageFromDisk());
        MenuItem insVid = new MenuItem("Video from File");
        insVid.setOnAction(e -> insertVideoFromDisk());
        MenuItem insLink = new MenuItem("Path as Hyperlink");
        insLink.setOnAction(e -> insertLinkBoxDialog());
        insertMenu.getItems().addAll(insTextBox, insImg, insVid, new SeparatorMenuItem(), insLink);

        Menu helpMenu = new Menu("Help");
        MenuItem helpGuide = new MenuItem("Help Guide");
        helpGuide.setOnAction(e -> showHelpDialog());
        MenuItem about = new MenuItem("About");
        about.setOnAction(e -> showAboutDialog());
        helpMenu.getItems().addAll(helpGuide, about);

        MenuBar bar = new MenuBar();
        bar.getMenus().addAll(fileMenu, insertMenu, helpMenu);
        return bar;
    }

    private VBox buildDashboard() {
        Label title = new Label("JS NotePad");
        title.setStyle("-fx-font-size:30; -fx-font-weight:bold; -fx-text-fill:#c0392b;");
        Label subtitle = new Label("Student Notes  v1.0.0  |  JS SoftTools");
        subtitle.setStyle("-fx-font-size:12; -fx-text-fill:#888;");

        Label s1 = new Label("Student Profiles");
        s1.setStyle("-fx-font-size:14; -fx-font-weight:bold;");
        studentList = new ListView<>();
        studentList.setPrefHeight(130);
        studentList.setOnMouseClicked(e -> {
            String sel = studentList.getSelectionModel().getSelectedItem();
            if (sel != null) { currentStudent = sel; refreshCourses(); status("Student: " + sel); }
        });
        Button newStudentBtn = new Button("+ New Student");
        newStudentBtn.setOnAction(e -> createStudent());

        Label s2 = new Label("Courses");
        s2.setStyle("-fx-font-size:14; -fx-font-weight:bold;");
        courseList = new ListView<>();
        courseList.setPrefHeight(130);
        Button newCourseBtn = new Button("+ New Course");
        newCourseBtn.setOnAction(e -> createCourse());
        Button openCourseBtn = new Button("Open in Explorer");
        openCourseBtn.setOnAction(e -> {
            Course c = courseList.getSelectionModel().getSelectedItem();
            if (c != null) { currentCourse = c; refreshNotes(); tabPane.getSelectionModel().select(1); }
        });

        VBox box = new VBox(10, title, subtitle, new Separator(),
            s1, studentList, newStudentBtn, new Separator(),
            s2, courseList, new HBox(8, newCourseBtn, openCourseBtn));
        box.setPadding(new Insets(28));
        return box;
    }

    private SplitPane buildExplorer() {
        noteList = new ListView<>();
        noteList.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                Note n = noteList.getSelectionModel().getSelectedItem();
                if (n != null) openNote(n);
            }
        });
        Button newNoteBtn = new Button("+ New Note");
        newNoteBtn.setMaxWidth(Double.MAX_VALUE);
        newNoteBtn.setOnAction(e -> createNote());
        Button deleteNoteBtn = new Button("Delete");
        deleteNoteBtn.setMaxWidth(Double.MAX_VALUE);
        deleteNoteBtn.setOnAction(e -> deleteNote());

        VBox left = new VBox(8, new Label("Notes"), noteList, new HBox(6, newNoteBtn, deleteNoteBtn));
        left.setPadding(new Insets(12));
        VBox.setVgrow(noteList, Priority.ALWAYS);

        Button openBtn = new Button("Open in Editor");
        openBtn.setOnAction(e -> {
            Note n = noteList.getSelectionModel().getSelectedItem();
            if (n != null) openNote(n);
        });
        Label hint = new Label("Double-click a note to open");
        hint.setStyle("-fx-text-fill:#888;");
        VBox right = new VBox(12, hint, openBtn);
        right.setPadding(new Insets(20));
        right.setAlignment(Pos.TOP_CENTER);

        SplitPane split = new SplitPane(left, right);
        split.setDividerPositions(0.3);
        return split;
    }

    private BorderPane buildEditorTab() {
        // Row 1
        autoPasteToggle = new ToggleButton("Auto-Paste: OFF");
        autoPasteToggle.setOnAction(e -> {
            boolean on = autoPasteToggle.isSelected();
            editorPane.setAutoPaste(on);
            autoPasteToggle.setText(on ? "Auto-Paste: ON" : "Auto-Paste: OFF");
            autoPasteToggle.setStyle(on ? "-fx-background-color:#27ae60;-fx-text-fill:white;" : "");
        });
        Button saveBtn = new Button("Save");
        saveBtn.setOnAction(e -> { editorPane.saveNow(); status("Saved"); });
        Button insImgBtn = new Button("Insert Image");
        insImgBtn.setOnAction(e -> insertImageFromDisk());
        Button insVidBtn = new Button("Insert Video");
        insVidBtn.setOnAction(e -> insertVideoFromDisk());
        Button insTextBoxBtn = new Button("Text Box");
        insTextBoxBtn.setOnAction(e -> editorPane.insertTextBox());
        Button insLinkBtn = new Button("Path Link");
        insLinkBtn.setOnAction(e -> insertLinkBoxDialog());
        Button delSelectedBtn = new Button("Delete Selected");
        delSelectedBtn.setStyle("-fx-background-color:#e74c3c;-fx-text-fill:white;");
        delSelectedBtn.setOnAction(e -> editorPane.deleteSelected());

        ToolBar row1 = new ToolBar(saveBtn, new Separator(), autoPasteToggle,
            new Separator(), insImgBtn, insVidBtn, insTextBoxBtn, insLinkBtn,
            new Separator(), delSelectedBtn);

        // Row 2 - font
        ComboBox<String> fontBox = new ComboBox<>();
        fontBox.setPrefWidth(160);
        fontBox.getItems().addAll(
            "Segoe UI","Arial","Arial Black","Arial Narrow",
            "Calibri","Cambria","Candara","Century Gothic","Comic Sans MS",
            "Consolas","Constantia","Corbel","Courier New",
            "Franklin Gothic Medium","Garamond","Georgia","Impact",
            "Lucida Console","Lucida Sans Unicode","Microsoft Sans Serif",
            "Palatino Linotype","Papyrus","Rockwell","Segoe Print",
            "Segoe Script","Tahoma","Times New Roman","Trebuchet MS",
            "Verdana","Bookman Old Style","Bradley Hand ITC","Brush Script MT",
            "Castellar","Copperplate Gothic Bold","Curlz MT",
            "Edwardian Script ITC","Engravers MT","Eras Bold ITC",
            "Felix Titling","Footlight MT Light","Freestyle Script",
            "French Script MT","Gigi","Goudy Old Style","Goudy Stout",
            "Haettenschweiler","Harlow Solid Italic","Harrington",
            "High Tower Text","Imprint MT Shadow","Informal Roman",
            "Jokerman","Juice ITC","Kristen ITC","Kunstler Script",
            "Lucida Bright","Lucida Calligraphy","Lucida Handwriting",
            "Magneto","Maiandra GD","Mistral","Modern No. 20",
            "Monotype Corsiva","OCR A Extended","Old English Text MT",
            "Onyx","Palace Script MT","Playbill","Poor Richard",
            "Pristina","Rage Italic","Ravie","Rockwell Condensed",
            "Script MT Bold","Showcard Gothic","Snap ITC","Stencil",
            "Tempus Sans ITC","Viner Hand ITC","Vladimir Script",
            "Wide Latin","MS Gothic","MS Mincho","Open Sans","Roboto",
            "Ubuntu","Noto Sans","Source Code Pro","Inter","Montserrat",
            "Raleway","Oswald","Lato","Nunito","Poppins","Merriweather",
            "PT Sans","Playfair Display","Crimson Text","EB Garamond",
            "Libre Baskerville","Spectral","Cormorant Garamond","Cinzel"
        );
        fontBox.setValue("Segoe UI");
        fontBox.setOnAction(e -> { String f = fontBox.getValue(); if(f!=null) editorPane.execCommand("fontName", f); });

        ComboBox<String> sizeBox = new ComboBox<>();
        sizeBox.setPrefWidth(70);
        sizeBox.getItems().addAll("8","9","10","11","12","14","16","18","20","22","24","28","32","36","40","48","60","72","96");
        sizeBox.setValue("12");
        sizeBox.setOnAction(e -> {
            String s = sizeBox.getValue();
            String jsSize = "3";
            switch(s) {
                case "8": case "9": jsSize="1"; break;
                case "10": case "11": jsSize="2"; break;
                case "12": case "13": jsSize="3"; break;
                case "14": case "15": case "16": case "17": jsSize="4"; break;
                case "18": case "19": case "20": case "21": case "22": case "23": jsSize="5"; break;
                case "24": case "28": case "32": jsSize="6"; break;
                default: jsSize="7"; break;
            }
            editorPane.execCommand("fontSize", jsSize);
        });

        Button boldBtn = new Button("B"); boldBtn.setStyle("-fx-font-weight:bold;");
        boldBtn.setOnAction(e -> editorPane.execCommand("bold", null));
        Button italBtn = new Button("I"); italBtn.setStyle("-fx-font-style:italic;");
        italBtn.setOnAction(e -> editorPane.execCommand("italic", null));
        Button undBtn = new Button("U");
        undBtn.setOnAction(e -> editorPane.execCommand("underline", null));
        Button striBtn = new Button("S");
        striBtn.setOnAction(e -> editorPane.execCommand("strikeThrough", null));
        Button supBtn = new Button("x2");
        supBtn.setOnAction(e -> editorPane.execCommand("superscript", null));
        Button subBtn = new Button("x2");
        subBtn.setOnAction(e -> editorPane.execCommand("subscript", null));

        Button leftBtn   = new Button("Left");    leftBtn.setOnAction(e -> editorPane.execCommand("justifyLeft", null));
        Button centerBtn = new Button("Center");  centerBtn.setOnAction(e -> editorPane.execCommand("justifyCenter", null));
        Button rightBtn  = new Button("Right");   rightBtn.setOnAction(e -> editorPane.execCommand("justifyRight", null));
        Button justBtn   = new Button("Justify"); justBtn.setOnAction(e -> editorPane.execCommand("justifyFull", null));
        Button ulBtn     = new Button("Bullet");  ulBtn.setOnAction(e -> editorPane.execCommand("insertUnorderedList", null));
        Button olBtn     = new Button("Numbered");olBtn.setOnAction(e -> editorPane.execCommand("insertOrderedList", null));
        Button indBtn    = new Button("Indent");  indBtn.setOnAction(e -> editorPane.execCommand("indent", null));
        Button outdBtn   = new Button("Outdent"); outdBtn.setOnAction(e -> editorPane.execCommand("outdent", null));
        Button clearBtn  = new Button("Clear");   clearBtn.setOnAction(e -> editorPane.execCommand("removeFormat", null));

        ToolBar row2 = new ToolBar(fontBox, sizeBox, new Separator(),
            boldBtn, italBtn, undBtn, striBtn, supBtn, subBtn,
            new Separator(), leftBtn, centerBtn, rightBtn, justBtn,
            new Separator(), ulBtn, olBtn, indBtn, outdBtn, clearBtn);

        VBox topBars = new VBox(row1, row2);
        BorderPane pane = new BorderPane();
        pane.setTop(topBars);
        pane.setCenter(editorPane);
        return pane;
    }

    private void createStudent() {
        TextInputDialog d = new TextInputDialog();
        d.setTitle("New Student"); d.setHeaderText("Student name:");
        d.showAndWait().ifPresent(n -> { if (!n.isBlank()) { storage.createStudent(n.trim()); refreshStudents(); } });
    }

    private void createCourse() {
        if (currentStudent == null) { alert("Select a student first."); return; }
        TextInputDialog d = new TextInputDialog();
        d.setTitle("New Course"); d.setHeaderText("Course name:");
        d.showAndWait().ifPresent(n -> { if (!n.isBlank()) { storage.createCourse(currentStudent, n.trim()); refreshCourses(); } });
    }

    private void createNote() {
        if (currentCourse == null) { alert("Open a course from Dashboard first."); return; }
        TextInputDialog d = new TextInputDialog("Untitled Note");
        d.setTitle("New Note"); d.setHeaderText("Note title:");
        d.showAndWait().ifPresent(t -> {
            if (!t.isBlank()) { Note n = storage.createNote(currentStudent, currentCourse.getName(), t.trim()); refreshNotes(); openNote(n); }
        });
    }

    private void deleteNote() {
        Note n = noteList.getSelectionModel().getSelectedItem();
        if (n == null) return;
        new Alert(Alert.AlertType.CONFIRMATION, "Delete \"" + n.getTitle() + "\"?", ButtonType.YES, ButtonType.NO)
            .showAndWait().ifPresent(b -> { if (b == ButtonType.YES) { try { storage.deleteNote(n); refreshNotes(); } catch (Exception ex) { ex.printStackTrace(); } } });
    }

    private void openNote(Note note) {
        editorPane.loadNote(note);
        tabPane.getSelectionModel().select(2);
        status("Opened: " + note.getTitle());
    }

    private void insertImageFromDisk() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Insert Image");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Images", "*.png","*.jpg","*.jpeg","*.gif","*.webp","*.bmp"));
        File f = fc.showOpenDialog(stage);
        if (f != null) editorPane.insertLocalImage(f.toPath());
    }

    private void insertVideoFromDisk() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Insert Video");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Videos", "*.mp4","*.webm","*.ogg","*.avi","*.mov"));
        File f = fc.showOpenDialog(stage);
        if (f != null) editorPane.insertLocalVideo(f.toPath());
    }

    private void insertLinkBoxDialog() {
        TextInputDialog d = new TextInputDialog();
        d.setTitle("Insert Path Link"); d.setHeaderText("Paste a file or folder path:"); d.setContentText("Path:");
        d.showAndWait().ifPresent(p -> { if (!p.isBlank()) editorPane.insertLinkBox(p.trim()); });
    }

    private void refreshStudents() {
        List<String> list = storage.listStudents();
        studentList.setItems(FXCollections.observableArrayList(list));
        if (!list.isEmpty() && currentStudent == null) { currentStudent = list.get(0); studentList.getSelectionModel().select(0); refreshCourses(); }
    }

    private void refreshCourses() {
        if (currentStudent == null) return;
        courseList.setItems(FXCollections.observableArrayList(storage.listCourses(currentStudent)));
    }

    private void refreshNotes() {
        if (currentCourse == null) return;
        noteList.setItems(FXCollections.observableArrayList(storage.listNotes(currentStudent, currentCourse.getName())));
    }

    private void showAboutDialog() {
        Stage dlg = new Stage();
        dlg.initModality(Modality.APPLICATION_MODAL);
        dlg.setTitle("About JS NotePad");
        dlg.setResizable(false);

        Label appName = new Label("JS NotePad");
        appName.setStyle("-fx-font-size:22; -fx-font-weight:bold; -fx-text-fill:white;");
        Label ver = new Label("v1.0.0");
        ver.setStyle("-fx-font-size:13; -fx-text-fill:#ffcccc;");
        HBox header = new HBox(10, appName, ver);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(18,20,18,20));
        header.setStyle("-fx-background-color:#c0392b;");

        Label desc = new Label(
            "JS NotePad is a high-performance, student-focused note-taking\n" +
            "application designed for structured and efficient learning.\n\n" +
            "It provides a course-based folder system, page-wise rich editor,\n" +
            "and seamless integration of text, images, and videos.\n" +
            "The intelligent auto-paste feature captures copied content\n" +
            "instantly, improving speed and productivity.\n\n" +
            "Developed and maintained by Jayasubramani, under the Chip-X\n" +
            "team initiative - part of the JS SoftTools ecosystem.");
        desc.setStyle("-fx-font-size:12;");
        desc.setWrapText(true);

        GridPane grid = new GridPane();
        grid.setHgap(12); grid.setVgap(6);
        grid.setPadding(new Insets(10,0,10,0));
        String[][] rows = {{"Developer:","Jayasubramani"},{"Team:","Chip-X"},{"Product:","JS SoftTools"},{"Application:","JS NotePad"},{"Version:","1.0.0"}};
        for (int i = 0; i < rows.length; i++) {
            Label k = new Label(rows[i][0]); k.setStyle("-fx-text-fill:#555;");
            Label v = new Label(rows[i][1]); v.setStyle("-fx-text-fill:#c0392b; -fx-font-weight:bold;");
            grid.add(k,0,i); grid.add(v,1,i);
        }

        Label footer = new Label("2026 JS SoftTools. All rights reserved.");
        footer.setStyle("-fx-font-size:10; -fx-text-fill:#999;");
        Button closeBtn = new Button("Close");
        closeBtn.setStyle("-fx-background-color:#c0392b;-fx-text-fill:white;-fx-font-weight:bold;");
        closeBtn.setOnAction(e -> dlg.close());

        VBox body = new VBox(12, desc, new Separator(), grid, footer, closeBtn);
        body.setPadding(new Insets(18,22,18,22));
        dlg.setScene(new Scene(new VBox(header, body), 400, 430));
        dlg.show();
    }

    private void showHelpDialog() {
        Stage dlg = new Stage();
        dlg.initModality(Modality.APPLICATION_MODAL);
        dlg.setTitle("Help Guide - JS NotePad");

        TextArea ta = new TextArea(
            "GETTING STARTED\n" +
            "1. Create a student profile on Dashboard tab\n" +
            "2. Create a course folder\n" +
            "3. Go to Explorer, create a note, double-click to open\n\n" +
            "EDITOR\n" +
            "- Type and format text using the toolbar\n" +
            "- Use Insert menu for Text Box, Image, Video, Path Link\n" +
            "- Click an element to select it (blue border appears)\n" +
            "- Drag the element body to move it\n" +
            "- Drag corner/edge handles to resize in any direction\n" +
            "- Drag the red circle handle above element to rotate\n" +
            "- Click DELETE SELECTED button to remove selected element\n" +
            "- Notes auto-save every 5 seconds\n\n" +
            "AUTO-PASTE\n" +
            "- Toggle Auto-Paste ON in Editor toolbar\n" +
            "- Anything you copy appears instantly in editor\n\n" +
            "PATH LINK BOX\n" +
            "- Insert > Path as Hyperlink\n" +
            "- Paste a file/folder path\n" +
            "- A blue styled box is inserted, click label to rename\n\n" +
            "TEXT BOX\n" +
            "- Insert > Text Box\n" +
            "- Movable, resizable, rotatable text area\n" +
            "- Click inside to type\n\n" +
            "SUPPORT\n" +
            "jssofttoolproducts@gmail.com"
        );
        ta.setEditable(false); ta.setWrapText(true);
        ta.setPrefSize(500, 430); ta.setStyle("-fx-font-size:12;");
        Button closeBtn = new Button("Close");
        closeBtn.setStyle("-fx-background-color:#c0392b;-fx-text-fill:white;");
        closeBtn.setOnAction(e -> dlg.close());
        VBox root = new VBox(10, ta, closeBtn);
        root.setPadding(new Insets(16)); root.setAlignment(Pos.CENTER);
        dlg.setScene(new Scene(root, 520, 500));
        dlg.show();
    }

    private void status(String msg) { statusLabel.setText(msg); }
    private void alert(String msg) { new Alert(Alert.AlertType.WARNING, msg, ButtonType.OK).showAndWait(); }
}
