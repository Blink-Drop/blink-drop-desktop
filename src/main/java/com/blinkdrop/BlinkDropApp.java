package com.blinkdrop;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;

public class BlinkDropApp extends Application {

    private Receiver receiverService;
    private boolean isRunning = false;

    public static void main(String[] args) {
        Platform.setImplicitExit(true);
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        setupControlWindow(primaryStage);
    }

    private void setupControlWindow(Stage primaryStage) {
        Label titleLabel = new Label("Welcome to BlinkDrop");
        titleLabel.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #58a6ff;");

        Label subtitleLabel = new Label("Seamless file sharing. Directly from Android to macOS.");
        subtitleLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #c9d1d9;");

        Button toggleButton = new Button("Start Service");
        toggleButton.setPrefWidth(160);
        toggleButton.setOnAction(event -> {
            if (!isRunning) {
                startReceiverService();
                subtitleLabel.setText("Service is running...");
                toggleButton.setText("Stop Service");
                isRunning = true;
            } else {
                stopReceiverService();
                subtitleLabel.setText("Service is stopped.");
                toggleButton.setText("Start Service");
                isRunning = false;
            }
        });

        VBox layout = new VBox(15, titleLabel, subtitleLabel, toggleButton);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(40));
        layout.setStyle("-fx-background-color: #0d1117;");

        Scene scene = new Scene(layout, 400, 200);
        scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());

        primaryStage.setTitle("BlinkDrop");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.setOnCloseRequest((WindowEvent e) -> {
            stopReceiverService();
            Platform.exit();
            System.exit(0);
        });

        primaryStage.show();
    }

    private void startReceiverService() {
        if (receiverService == null) {
            receiverService = new Receiver();
            Thread receiverThread = new Thread(receiverService::start);
            receiverThread.setDaemon(true);
            receiverThread.start();
        }
    }

    private void stopReceiverService() {
        if (receiverService != null) {
            receiverService.stop();
            receiverService = null;
        }
    }
}
