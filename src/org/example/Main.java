package org.example;

import javafx.application.Application;
import javafx.stage.Stage;
import org.example.Views.StudentView;

public class Main extends Application {

    @Override
    public void start(Stage stage) {
        StudentView view = new StudentView();
        view.show(stage);
    }

    public static void main(String[] args) {
        launch(args);
    }
}