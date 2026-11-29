package com.library.ui;

import com.library.dao.AdminDAO;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.effect.BoxBlur;
import javafx.stage.Stage;
import javafx.util.Duration;

public class LoginPage {
    private final AdminDAO adminDAO = new AdminDAO();

    public void show(Stage stage) {
        stage.setTitle("Library Management System - Welcome");
        stage.setMinWidth(900);
        stage.setMinHeight(620);

        Label logo = new Label("LMS");
        logo.setStyle("-fx-background-color: #ffffff;"
                + "-fx-text-fill: #204b88;"
                + "-fx-font-size: 18px;"
                + "-fx-font-weight: bold;"
                + "-fx-background-radius: 50;"
                + "-fx-alignment: center;"
                + "-fx-pref-width: 58px;"
                + "-fx-pref-height: 58px;");

        Label welcome = new Label("WELCOME TO");
        welcome.setStyle("-fx-text-fill: #dbe8ff; -fx-font-size: 15px; -fx-font-weight: bold;");
        Label title = new Label("Library\nManagement\nSystem");
        title.setStyle("-fx-text-fill: white; -fx-font-size: 38px; -fx-font-weight: bold;");
        Label description = new Label(
                "Manage books, students, issue records,\n"
                + "and returns from one modern workspace.");
        description.setStyle("-fx-text-fill: #dfeaff; -fx-font-size: 15px;");

        VBox welcomeContent = new VBox(18, logo, welcome, title, description);
        welcomeContent.setAlignment(Pos.CENTER_LEFT);
        welcomeContent.setPadding(new Insets(52));
        welcomeContent.setPrefWidth(390);
        welcomeContent.setStyle("-fx-background-color: rgba(18,55,105,0.86);"
                + "-fx-border-color: rgba(255,255,255,0.16);"
                + "-fx-border-width: 0 1 0 0;");

        Label loginTitle = new Label("Admin Login");
        loginTitle.setStyle("-fx-text-fill: #183a70; -fx-font-size: 30px; -fx-font-weight: bold;");
        Label loginSubtitle = new Label("Sign in to continue to your dashboard");
        loginSubtitle.setStyle("-fx-text-fill: #7b8798; -fx-font-size: 13px;");

        TextField username = new TextField();
        username.setPromptText("Username");
        styleInput(username);

        PasswordField password = new PasswordField();
        password.setPromptText("Password");
        styleInput(password);

        Label message = new Label();
        message.setStyle("-fx-text-fill: #c62828; -fx-font-size: 13px;");
        message.setMinHeight(24);

        Button login = new Button("LOGIN");
        login.setDefaultButton(true);
        login.setPrefWidth(330);
        login.setPrefHeight(46);
        login.setStyle("-fx-background-color: #225a9e;"
                + "-fx-text-fill: white;"
                + "-fx-font-size: 14px;"
                + "-fx-font-weight: bold;"
                + "-fx-background-radius: 8;");
        login.setOnMouseEntered(event -> {
            login.setScaleX(1.025);
            login.setScaleY(1.025);
        });
        login.setOnMouseExited(event -> {
            login.setScaleX(1);
            login.setScaleY(1);
        });

        Label credentials = new Label("Demo account  |  admin / admin123");
        credentials.setStyle("-fx-text-fill: #8290a3; -fx-font-size: 12px;");

        VBox form = new VBox(14, loginTitle, loginSubtitle, username, password, message, login, credentials);
        form.setAlignment(Pos.CENTER);
        form.setPrefWidth(510);
        form.setMaxWidth(510);
        form.setPadding(new Insets(60, 70, 50, 70));

        DropShadow shadow = new DropShadow();
        shadow.setRadius(18);
        shadow.setOffsetY(8);
        shadow.setColor(Color.rgb(22, 48, 82, 0.18));
        form.setEffect(shadow);
        form.setStyle("-fx-background-color: rgba(255,255,255,0.72);"
                + "-fx-background-radius: 22;"
                + "-fx-border-color: rgba(255,255,255,0.95);"
                + "-fx-border-radius: 22;"
                + "-fx-border-width: 1;");

        StackPane loginSide = new StackPane(form);
        loginSide.setStyle("-fx-background-color: linear-gradient(to bottom right,"
                + " rgba(220,234,248,0.96), rgba(239,246,252,0.92));");
        addLoginBackground(loginSide);

        BorderPane root = new BorderPane();
        root.setLeft(welcomeContent);
        root.setCenter(loginSide);

        Scene scene = new Scene(root, 1000, 620);

        login.setOnAction(event -> attemptLogin(stage, username, password, message));
        password.setOnAction(event -> attemptLogin(stage, username, password, message));

        stage.setScene(scene);
        stage.show();
        animateEntrance(welcomeContent, form);
    }

    private void styleInput(TextField field) {
        field.setPrefWidth(330);
        field.setPrefHeight(44);
        field.setStyle("-fx-background-color: rgba(255,255,255,0.82);"
                + "-fx-background-radius: 10;"
                + "-fx-border-color: rgba(83,125,168,0.24);"
                + "-fx-border-radius: 10;"
                + "-fx-padding: 10 14 10 14;"
                + "-fx-font-size: 14px;");
    }

    private void attemptLogin(Stage stage, TextField username, PasswordField password, Label message) {
        String user = username.getText() == null ? "" : username.getText().trim();
        String pass = password.getText() == null ? "" : password.getText();

        if (user.isEmpty() || pass.isEmpty()) {
            message.setText("Please enter your username and password.");
            shake(message);
            return;
        }

        try {
            if (adminDAO.authenticate(user, pass)) {
                message.setText("");
                FadeTransition fade = new FadeTransition(Duration.millis(280), stage.getScene().getRoot());
                fade.setFromValue(1);
                fade.setToValue(0);
                fade.setOnFinished(event -> new Dashboard().show(stage));
                fade.play();
            } else {
                message.setText("Invalid username or password.");
                shake(message);
            }
        } catch (Exception ex) {
            message.setText("Login failed: " + ex.getMessage());
            shake(message);
        }
    }

    private void addLoginBackground(StackPane loginSide) {
        Pane decor = new Pane();
        decor.setMouseTransparent(true);

        Circle first = new Circle(170);
        first.setLayoutX(480);
        first.setLayoutY(80);
        first.setFill(Color.rgb(82, 150, 209, 0.18));
        first.setEffect(new BoxBlur(22, 22, 3));

        Circle second = new Circle(210);
        second.setLayoutX(40);
        second.setLayoutY(560);
        second.setFill(Color.rgb(255, 255, 255, 0.42));
        second.setEffect(new BoxBlur(20, 20, 3));

        decor.getChildren().addAll(first, second);
        loginSide.getChildren().add(decor);
    }

    private void animateEntrance(javafx.scene.Node welcome, javafx.scene.Node form) {
        welcome.setOpacity(0);
        welcome.setTranslateX(-30);
        FadeTransition welcomeFade = new FadeTransition(Duration.millis(650), welcome);
        welcomeFade.setFromValue(0);
        welcomeFade.setToValue(1);
        TranslateTransition welcomeSlide = new TranslateTransition(Duration.millis(650), welcome);
        welcomeSlide.setFromX(-30);
        welcomeSlide.setToX(0);
        welcomeSlide.setInterpolator(Interpolator.EASE_OUT);

        form.setOpacity(0);
        form.setTranslateY(20);
        FadeTransition formFade = new FadeTransition(Duration.millis(650), form);
        formFade.setDelay(Duration.millis(180));
        formFade.setFromValue(0);
        formFade.setToValue(1);
        TranslateTransition formSlide = new TranslateTransition(Duration.millis(650), form);
        formSlide.setDelay(Duration.millis(180));
        formSlide.setFromY(20);
        formSlide.setToY(0);
        formSlide.setInterpolator(Interpolator.EASE_OUT);

        welcomeFade.play();
        welcomeSlide.play();
        formFade.play();
        formSlide.play();
    }

    private void shake(Label message) {
        TranslateTransition shake = new TranslateTransition(Duration.millis(55), message);
        shake.setFromX(-7);
        shake.setByX(14);
        shake.setCycleCount(4);
        shake.setAutoReverse(true);
        shake.play();
    }
}
