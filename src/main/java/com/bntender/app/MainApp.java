package com.bntender.app;

import com.bntender.ui.MainLayout;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * JavaFX entry point for BN Tender System.
 */
public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        MainLayout root = new MainLayout();

        Scene scene = new Scene(root, 1380, 840);

        // Load stylesheet
        var cssUrl = getClass().getResource("/com/bntender/styles.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        primaryStage.setTitle("BN Tender System — Buyer is King");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(1000);
        primaryStage.setMinHeight(640);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
