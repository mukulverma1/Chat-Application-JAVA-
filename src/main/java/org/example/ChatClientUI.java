package org.example;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class ChatClientUI extends Application {

    ScrollPane scrollPane = new ScrollPane();
    VBox messageContainer = new VBox(5);
    TextField messageField = new TextField();
    Button sendButton = new Button("Send");
    
    ChatClient client;
    boolean isSender = true;

    @Override
    public void start(Stage stage) {
        stage.setTitle("Chat");
        
        scrollPane.setContent(messageContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);
        scrollPane.setStyle("-fx-background: #e5ddd5; -fx-border: none;");
        
        messageContainer.setPadding(new Insets(10));
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        
        messageField.setPromptText("Type a message...");
        messageField.setFont(new Font(14));
        messageField.setPrefHeight(45);
        HBox.setHgrow(messageField, Priority.ALWAYS);
        
        sendButton.setStyle("-fx-background-color: #25D366; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-cursor: hand;");
        sendButton.setPrefHeight(45);
        sendButton.setPrefWidth(80);
        
        sendButton.setOnAction(e -> sendMessage());
        messageField.setOnAction(e -> sendMessage());
        
        HBox inputBox = new HBox(10, messageField, sendButton);
        inputBox.setPadding(new Insets(10));
        inputBox.setStyle("-fx-background-color: #f0f0f0;");
        
        StackPane header = new StackPane();
        header.setPrefHeight(50);
        header.setStyle("-fx-background-color: #075E54;");
        
        Label titleLabel = new Label("Chat App");
        titleLabel.setTextFill(javafx.scene.paint.Color.WHITE);
        titleLabel.setFont(new Font(18));
        header.getChildren().add(titleLabel);
        
        VBox mainBox = new VBox(header, scrollPane, inputBox);
        
        stage.setScene(new Scene(mainBox, 400, 500));
        stage.show();
        
        client = new ChatClient(this);
        client.start();
        
        stage.setOnCloseRequest(e -> {
            Platform.exit();
            System.exit(0);
        });
    }

    void sendMessage() {
        String msg = messageField.getText();
        if (!msg.isEmpty()) {
            client.send(msg);
            addMessage(msg, true);
            messageField.clear();
        }
    }

    public void addMessage(String text, boolean isMe) {
        Platform.runLater(() -> {
            Label messageLabel = new Label(text);
            messageLabel.setFont(new Font(14));
            messageLabel.setWrapText(true);
            messageLabel.setMaxWidth(250);
            
            if (isMe) {
                messageLabel.setStyle("-fx-background-color: #25D366; -fx-text-fill: white; -fx-padding: 10; -fx-background-radius: 15 15 0 15;");
            } else {
                messageLabel.setStyle("-fx-background-color: white; -fx-text-fill: black; -fx-padding: 10; -fx-background-radius: 15 15 15 0;");
            }
            
            HBox box = new HBox();
            box.setAlignment(isMe ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
            box.getChildren().add(messageLabel);
            
            messageContainer.getChildren().add(box);
            
            scrollPane.setVvalue(1.0);
        });
    }

    public void showMessage(String msg, boolean isFromMe) {
        addMessage(msg, isFromMe);
    }

    public static void main(String[] args) {
        launch();
    }
}