package com.library;

import com.library.database.DBConnection;
import com.library.ui.LoginPage;
import javafx.application.Application;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

public class Main extends Application {
    @Override
    public void start(Stage stage) {
        try {
            DBConnection.initializeDatabase();
            new LoginPage().show(stage);
        } catch (Exception ex) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Database connection error");
            alert.setHeaderText("Could not connect to MySQL");
            alert.setContentText(ex.getMessage()
                    + "\n\nCheck DB_USER and DB_PASSWORD in DBConnection.java,"
                    + "\nand make sure MySQL Server is running.");
            alert.showAndWait();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
