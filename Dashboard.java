package com.library.ui;

import com.library.dao.*;
import com.library.model.Book;
import com.library.model.Student;
import com.library.swing.SwingDemo;
import javafx.application.Platform;
import javafx.animation.FadeTransition;
import javafx.animation.TranslateTransition;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Side;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.effect.BoxBlur;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.sql.SQLException;

public class Dashboard {
    private final BookDAO bookDAO = new BookDAO();
    private final StudentDAO studentDAO = new StudentDAO();
    private final IssueDAO issueDAO = new IssueDAO();

    public void show(Stage stage) {
        Label brandMark = new Label("L");
        brandMark.setAlignment(Pos.CENTER);
        brandMark.setPrefSize(42, 42);
        brandMark.setStyle("-fx-background-color: #ffffff;"
                + "-fx-background-radius: 12;"
                + "-fx-text-fill: #1f5a9c;"
                + "-fx-font-size: 21px;"
                + "-fx-font-weight: bold;");

        Label heading = new Label("Library Management");
        heading.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: white;");
        Label subHeading = new Label("Administration Workspace");
        subHeading.setStyle("-fx-font-size: 11px; -fx-text-fill: #cbdcf3;");

        VBox title = new VBox(1, heading, subHeading);
        HBox brand = new HBox(12, brandMark, title);
        brand.setAlignment(Pos.CENTER_LEFT);

        Label profile = new Label("A");
        profile.setAlignment(Pos.CENTER);
        profile.setPrefSize(38, 38);
        profile.setStyle("-fx-background-color: #ffffff;"
                + "-fx-background-radius: 50;"
                + "-fx-text-fill: #1f5a9c;"
                + "-fx-font-weight: bold;");
        Label admin = new Label("Administrator");
        admin.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 12px;");
        HBox profileBox = new HBox(10, admin, profile);
        profileBox.setAlignment(Pos.CENTER_RIGHT);

        BorderPane header = new BorderPane();
        header.setLeft(brand);
        header.setRight(profileBox);
        header.setPadding(new Insets(14, 22, 14, 22));
        header.setStyle("-fx-background-color: rgba(18,50,92,0.86);"
                + "-fx-border-color: rgba(255,255,255,0.16);"
                + "-fx-border-width: 0 0 1 0;");

        TabPane tabs = new TabPane();
        tabs.setSide(Side.TOP);
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabs.getTabs().add(createBooksTab());
        tabs.getTabs().add(createStudentsTab());
        tabs.getTabs().add(createIssueTab());
        tabs.getTabs().add(createAboutTab());
        tabs.setStyle("-fx-background-color: transparent;");
        styleTabs(tabs);
        tabs.getSelectionModel().selectedItemProperty().addListener((obs, oldTab, newTab) -> {
            if (newTab != null && newTab.getContent() != null) {
                animateTabContent(newTab.getContent());
            }
        });

        BorderPane root = new BorderPane(tabs);
        root.setTop(header);
        root.setStyle("-fx-background-color: linear-gradient(to bottom right, #eaf2fb, #cbdcf0 58%, #edf5fb);");
        addGlassBackground(root);
        Scene scene = new Scene(root, 1180, 720);
        stage.setTitle("Library Management System");
        stage.setMinWidth(900);
        stage.setMinHeight(620);
        stage.setScene(scene);
        stage.show();
        animateDashboard(root);
        Platform.runLater(() -> styleTabs(tabs));
    }

    private Tab createBooksTab() {
        TableView<Book> table = new TableView<>();
        styleTable(table);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.getColumns().add(column("ID", "id"));
        table.getColumns().add(column("Title", "title"));
        table.getColumns().add(column("Author", "author"));
        table.getColumns().add(column("Category", "category"));
        table.getColumns().add(column("Quantity", "quantity"));
        table.getColumns().add(column("Available", "available"));

        TextField title = modernInput("Book title");
        TextField author = modernInput("Author");
        TextField category = modernInput("Category");
        TextField quantity = modernInput("Quantity");
        TextField search = modernInput("Search title, author or category");
        TextField selectedId = modernInput("Selected book ID");

        Button add = primaryButton("+  Add Book");
        Button update = secondaryButton("Update");
        Button delete = dangerButton("Delete");
        Button find = secondaryButton("Search");
        Button refresh = secondaryButton("Refresh");

        add.setOnAction(e -> run(() -> {
            requireText(title, "Title"); requireText(author, "Author");
            int qty = positiveInt(quantity.getText(), "Quantity");
            bookDAO.add(new Book(title.getText().trim(), author.getText().trim(),
                    category.getText().trim(), qty));
            clear(title, author, category, quantity);
            loadBooks(table, null);
        }));
        update.setOnAction(e -> run(() -> {
            int id = positiveInt(selectedId.getText(), "Book ID");
            int qty = positiveInt(quantity.getText(), "Quantity");
            bookDAO.update(new Book(id, title.getText().trim(), author.getText().trim(),
                    category.getText().trim(), qty, qty));
            loadBooks(table, null);
        }));
        delete.setOnAction(e -> run(() -> {
            int id = positiveInt(selectedId.getText(), "Book ID");
            bookDAO.delete(id);
            loadBooks(table, null);
        }));
        find.setOnAction(e -> run(() -> loadBooks(table, search.getText())));
        refresh.setOnAction(e -> run(() -> loadBooks(table, null)));
        table.getSelectionModel().selectedItemProperty().addListener((obs, old, b) -> {
            if (b != null) {
                selectedId.setText(String.valueOf(b.getId()));
                title.setText(b.getTitle()); author.setText(b.getAuthor());
                category.setText(b.getCategory()); quantity.setText(String.valueOf(b.getQuantity()));
            }
        });

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.add(title, 0, 0);
        form.add(author, 1, 0);
        form.add(category, 0, 1);
        form.add(quantity, 1, 1);
        form.add(selectedId, 0, 2);
        HBox actions = new HBox(8, add, update, delete);
        actions.setAlignment(Pos.CENTER_LEFT);
        form.add(actions, 1, 2);

        VBox formCard = sectionCard("Book Details", "Add or update library inventory", form);
        HBox searchBar = new HBox(10, search, find, refresh);
        searchBar.setAlignment(Pos.CENTER_LEFT);
        search.setPrefWidth(330);
        VBox tableCard = sectionCard("Book Inventory", "Browse and manage all available books",
                new VBox(12, searchBar, table));
        VBox content = new VBox(14, formCard, tableCard);
        content.setPadding(new Insets(16, 18, 18, 18));
        VBox.setVgrow(table, Priority.ALWAYS);
        run(() -> loadBooks(table, null));
        Tab tab = new Tab("  Books  ", content);
        tab.setGraphic(tabIcon("B"));
        return tab;
    }

    private Tab createStudentsTab() {
        TableView<Student> table = new TableView<>();
        styleTable(table);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.getColumns().add(column("ID", "id"));
        table.getColumns().add(column("Name", "name"));
        table.getColumns().add(column("Email", "email"));
        table.getColumns().add(column("Phone", "phone"));

        TextField name = modernInput("Student name");
        TextField email = modernInput("Email address");
        TextField phone = modernInput("Phone number");
        Button add = primaryButton("+  Register Student");
        Button refresh = secondaryButton("Refresh");
        add.setOnAction(e -> run(() -> {
            requireText(name, "Student name");
            studentDAO.add(new Student(name.getText().trim(), email.getText().trim(), phone.getText().trim()));
            clear(name, email, phone);
            loadStudents(table);
        }));
        refresh.setOnAction(e -> run(() -> loadStudents(table)));
        HBox form = new HBox(10, name, email, phone, add, refresh);
        form.setAlignment(Pos.CENTER_LEFT);
        VBox formCard = sectionCard("Student Registration", "Register a library member",
                form);
        VBox tableCard = sectionCard("Registered Students", "Student directory",
                table);
        VBox content = new VBox(14, formCard, tableCard);
        content.setPadding(new Insets(16, 18, 18, 18));
        VBox.setVgrow(table, Priority.ALWAYS);
        run(() -> loadStudents(table));
        Tab tab = new Tab("  Students  ", content);
        tab.setGraphic(tabIcon("S"));
        return tab;
    }

    private Tab createIssueTab() {
        TextField bookId = modernInput("Book ID");
        TextField studentId = modernInput("Student ID");
        TextField issueId = modernInput("Issue record ID");
        Button issue = primaryButton("Issue Book");
        Button ret = secondaryButton("Return Book");
        Label note = new Label("Add a book and register a student first. IDs are shown in their tables.");
        note.setWrapText(true);
        note.setStyle("-fx-text-fill: #607087; -fx-font-size: 13px;");
        issue.setOnAction(e -> run(() -> {
            int recordId = issueDAO.issueBook(positiveInt(bookId.getText(), "Book ID"),
                    positiveInt(studentId.getText(), "Student ID"));
            note.setText("Book issued successfully. Save this Issue Record ID for return: " + recordId);
            note.setStyle("-fx-text-fill: #25804a; -fx-font-size: 13px; -fx-font-weight: bold;");
        }));
        ret.setOnAction(e -> run(() -> {
            issueDAO.returnBook(positiveInt(issueId.getText(), "Issue record ID"));
            note.setText("Book returned successfully.");
            note.setStyle("-fx-text-fill: #25804a; -fx-font-size: 13px; -fx-font-weight: bold;");
        }));
        HBox issueRow = new HBox(10, bookId, studentId, issue);
        issueRow.setAlignment(Pos.CENTER_LEFT);
        HBox returnRow = new HBox(10, issueId, ret);
        returnRow.setAlignment(Pos.CENTER_LEFT);
        VBox issueCard = sectionCard("Issue a Book", "Allocate a copy to a registered student", issueRow);
        VBox returnCard = sectionCard("Return a Book", "Close an active issue record", returnRow);
        VBox content = new VBox(14, issueCard, returnCard, note);
        content.setPadding(new Insets(16, 18, 18, 18));
        Tab tab = new Tab("  Issue / Return  ", content);
        tab.setGraphic(tabIcon("I"));
        return tab;
    }

    private Tab createAboutTab() {
        Button swing = primaryButton("Open Swing Demonstration");
        swing.setOnAction(e -> SwingDemo.show());
        Label info = new Label("A complete JavaFX library workspace built with DAO, JDBC and MySQL.\n\n"
                + "OOP concepts demonstrated:\n"
                + "Encapsulation, abstraction, inheritance, interface implementation and overriding.");
        info.setStyle("-fx-font-size: 15px; -fx-text-fill: #53677e; -fx-line-spacing: 4px;");
        VBox box = sectionCard("About this Project", "Library Management System", new VBox(16, info, swing));
        VBox content = new VBox(box);
        content.setPadding(new Insets(16, 18, 18, 18));
        Tab tab = new Tab("  About / OOP  ", content);
        tab.setGraphic(tabIcon("A"));
        return tab;
    }

    private void styleTabs(TabPane tabs) {
        tabs.lookupAll(".tab-header-area").forEach(node ->
                node.setStyle("-fx-background-color: rgba(235,244,253,0.82);"
                        + "-fx-padding: 8 14 8 14;"
                        + "-fx-border-color: rgba(38,91,145,0.10);"
                        + "-fx-border-width: 0 0 1 0;"
                        + "-fx-effect: dropshadow(gaussian, rgba(24,57,96,0.10), 8, 0, 0, 2);"));
        tabs.lookupAll(".tab").forEach(node -> node.setStyle(
                "-fx-background-color: transparent;"
                + "-fx-background-radius: 9 9 0 0;"
                + "-fx-padding: 7 12 7 12;"
                + "-fx-border-radius: 9 9 0 0;"
                + "-fx-border-color: transparent transparent #b9cadb transparent;"));
    }

    private Label tabIcon(String text) {
        Label icon = new Label(text);
        icon.setAlignment(Pos.CENTER);
        icon.setPrefSize(28, 28);
        icon.setStyle("-fx-background-color: #e9f0f8;"
                + "-fx-background-radius: 8;"
                + "-fx-text-fill: #245a94;"
                + "-fx-font-weight: bold;");
        return icon;
    }

    private VBox sectionCard(String title, String subtitle, Region content) {
        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: #21364d;");
        Label subtitleLabel = new Label(subtitle);
        subtitleLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #8592a3;");
        VBox heading = new VBox(2, titleLabel, subtitleLabel);
        heading.setPadding(new Insets(0, 0, 8, 0));

        VBox card = new VBox(10, heading, content);
        card.setPadding(new Insets(16));
        card.setStyle("-fx-background-color: rgba(255,255,255,0.76);"
                + "-fx-background-radius: 16;"
                + "-fx-border-color: rgba(255,255,255,0.92);"
                + "-fx-border-radius: 16;"
                + "-fx-effect: dropshadow(gaussian, rgba(32,73,118,0.18), 18, 0.12, 0, 6);");
        VBox.setVgrow(content, Priority.ALWAYS);
        return card;
    }

    private TextField modernInput(String prompt) {
        TextField field = new TextField();
        field.setPromptText(prompt);
        field.setPrefHeight(40);
        field.setStyle("-fx-background-color: rgba(255,255,255,0.72);"
                + "-fx-border-color: rgba(93,135,178,0.28);"
                + "-fx-border-radius: 9;"
                + "-fx-background-radius: 9;"
                + "-fx-padding: 9 12 9 12;"
                + "-fx-font-size: 13px;"
                + "-fx-text-fill: #25384b;");
        field.focusedProperty().addListener((obs, oldValue, focused) -> {
            if (focused) {
                field.setStyle(field.getStyle()
                        + "-fx-border-color: #2b67a5;");
            }
        });
        return field;
    }

    private Button primaryButton(String text) {
        Button button = new Button(text);
        button.setPrefHeight(40);
        button.setStyle("-fx-background-color: rgba(37,102,166,0.92);"
                + "-fx-text-fill: white;"
                + "-fx-font-weight: bold;"
                + "-fx-background-radius: 9;"
                + "-fx-padding: 9 15 9 15;");
        button.setOnMouseEntered(e -> {
            button.setScaleX(1.025);
            button.setScaleY(1.025);
        });
        button.setOnMouseExited(e -> {
            button.setScaleX(1);
            button.setScaleY(1);
        });
        return button;
    }

    private Button secondaryButton(String text) {
        Button button = new Button(text);
        button.setPrefHeight(40);
        button.setStyle("-fx-background-color: #edf3f8;"
                + "-fx-text-fill: #315a7d;"
                + "-fx-font-weight: bold;"
                + "-fx-background-radius: 7;"
                + "-fx-padding: 9 15 9 15;");
        return button;
    }

    private Button dangerButton(String text) {
        Button button = new Button(text);
        button.setPrefHeight(40);
        button.setStyle("-fx-background-color: #fff1f1;"
                + "-fx-text-fill: #b53b3b;"
                + "-fx-font-weight: bold;"
                + "-fx-background-radius: 7;"
                + "-fx-padding: 9 15 9 15;");
        return button;
    }

    private <T> void styleTable(TableView<T> table) {
        table.setStyle("-fx-background-color: rgba(255,255,255,0.58);"
                + "-fx-border-color: rgba(255,255,255,0.88);"
                + "-fx-border-radius: 10;"
                + "-fx-background-radius: 10;"
                + "-fx-font-size: 13px;");
        table.setFixedCellSize(38);
    }

    private void addGlassBackground(BorderPane root) {
        Pane decor = new Pane();
        decor.setMouseTransparent(true);
        decor.setPickOnBounds(false);

        Circle first = new Circle(180);
        first.setLayoutX(880);
        first.setLayoutY(120);
        first.setFill(Color.rgb(70, 139, 205, 0.24));

        Circle second = new Circle(250);
        second.setLayoutX(145);
        second.setLayoutY(610);
        second.setFill(Color.rgb(118, 174, 224, 0.20));

        Circle third = new Circle(110);
        third.setLayoutX(1040);
        third.setLayoutY(620);
        third.setFill(Color.rgb(255, 255, 255, 0.30));

        BoxBlur blur = new BoxBlur(18, 18, 3);
        first.setEffect(blur);
        second.setEffect(blur);
        third.setEffect(blur);
        decor.getChildren().addAll(second, first, third);

        root.getChildren().add(decor);
    }

    private void animateDashboard(BorderPane root) {
        root.setOpacity(0);
        root.setTranslateX(18);
        FadeTransition fade = new FadeTransition(Duration.millis(480), root);
        fade.setFromValue(0);
        fade.setToValue(1);
        TranslateTransition slide = new TranslateTransition(Duration.millis(480), root);
        slide.setFromX(18);
        slide.setToX(0);
        fade.play();
        slide.play();
    }

    private void animateTabContent(javafx.scene.Node content) {
        content.setOpacity(0);
        content.setTranslateY(12);
        FadeTransition fade = new FadeTransition(Duration.millis(320), content);
        fade.setFromValue(0);
        fade.setToValue(1);
        TranslateTransition slide = new TranslateTransition(Duration.millis(320), content);
        slide.setFromY(12);
        slide.setToY(0);
        fade.play();
        slide.play();
    }

    private <T> TableColumn<T, String> column(String heading, String property) {
        TableColumn<T, String> col = new TableColumn<>(heading);
        col.setCellValueFactory(data -> {
            try {
                Object value = data.getValue().getClass()
                        .getMethod("get" + Character.toUpperCase(property.charAt(0)) + property.substring(1))
                        .invoke(data.getValue());
                return new javafx.beans.property.SimpleStringProperty(
                        value == null ? "" : value.toString());
            } catch (ReflectiveOperationException ex) {
                return new javafx.beans.property.SimpleStringProperty("");
            }
        });
        return col;
    }

    private void loadBooks(TableView<Book> table, String keyword) throws SQLException {
        table.setItems(FXCollections.observableArrayList(
                keyword == null || keyword.isBlank() ? bookDAO.findAll() : bookDAO.search(keyword.trim())));
    }

    private void loadStudents(TableView<Student> table) throws SQLException {
        table.setItems(FXCollections.observableArrayList(studentDAO.findAll()));
    }

    private void run(SqlAction action) {
        try { action.execute(); }
        catch (Exception ex) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Operation failed");
            alert.setHeaderText("Please check the entered values");
            alert.setContentText(ex.getMessage());
            alert.showAndWait();
        }
    }

    private void requireText(TextField field, String label) {
        if (field.getText() == null || field.getText().isBlank())
            throw new IllegalArgumentException(label + " is required.");
    }

    private int positiveInt(String value, String label) {
        try {
            int number = Integer.parseInt(value.trim());
            if (number <= 0) throw new NumberFormatException();
            return number;
        } catch (Exception ex) {
            throw new IllegalArgumentException(label + " must be a positive whole number.");
        }
    }

    private void clear(TextField... fields) { for (TextField field : fields) field.clear(); }
    @FunctionalInterface private interface SqlAction { void execute() throws Exception; }
}
