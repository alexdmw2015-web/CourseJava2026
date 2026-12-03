package com.example.library;

import java.io.File;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        System.out.println("Рабочая папка (user.dir): " + System.getProperty("user.dir"));
        System.out.println("Абсолютный путь к books.json: " + new File("books.json").getAbsolutePath());
        FXMLLoader loader = new FXMLLoader(
                Main.class.getResource("/com/example/library/main.fxml"));
        Scene scene = new Scene(loader.load(), 1000, 650);
        stage.setTitle("Библиотека книг");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}