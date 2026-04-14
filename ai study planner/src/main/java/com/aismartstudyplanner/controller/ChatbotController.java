package com.aismartstudyplanner.controller;

import com.aismartstudyplanner.utils.OpenAIAPI;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;

public class ChatbotController {
    @FXML
    private VBox chatBoxContainer;
    @FXML
    private TextField messageInput;
    @FXML
    private Button sendButton;

    @FXML
    private void initialize() {
        try {
            if (sendButton != null) {
                sendButton.setOnAction(event -> sendMessage());
            }
            if (messageInput != null) {
                messageInput.setOnAction(event -> sendMessage());
            }
            
            // Welcome message with API status
            String welcomeMsg = "👋 Hello! I'm your AI Study Assistant powered by ChatGPT. Ask me any question about your subjects!";
            addBotMessage(welcomeMsg);
            
            // Show API status
            if (!OpenAIAPI.isConfigured()) {
                addBotMessage("⚠️ " + OpenAIAPI.getStatusMessage());
            }
        } catch (Exception e) {
            System.err.println("Error initializing Chatbot: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void sendMessage() {
        try {
            if (messageInput == null || sendButton == null) return;
            
            String userMessage = messageInput.getText().trim();
            if (userMessage.isEmpty()) return;

            addUserMessage(userMessage);
            messageInput.clear();
            sendButton.setDisable(true);

            // Show loading indicator
            Label loadingLabel = addLoadingMessage();

            // Fetch AI response in background thread
            Thread aiThread = new Thread(() -> {
                try {
                    String response = OpenAIAPI.chat(userMessage);
                    
                    // Update UI on JavaFX thread
                    javafx.application.Platform.runLater(() -> {
                        try {
                            chatBoxContainer.getChildren().remove(loadingLabel.getParent());
                            addBotMessage(response);
                        } catch (Exception e) {
                            System.err.println("Error updating UI: " + e.getMessage());
                        }
                        sendButton.setDisable(false);
                    });
                } catch (Exception e) {
                    System.err.println("Error getting AI response: " + e.getMessage());
                    javafx.application.Platform.runLater(() -> {
                        chatBoxContainer.getChildren().remove(loadingLabel.getParent());
                        addBotMessage("❌ Error: " + e.getMessage());
                        sendButton.setDisable(false);
                    });
                }
            });
            aiThread.setDaemon(true);
            aiThread.start();

        } catch (Exception e) {
            System.err.println("Error sending message: " + e.getMessage());
            sendButton.setDisable(false);
        }
    }

    private void addUserMessage(String message) {
        try {
            if (chatBoxContainer == null) return;
            
            HBox messageBox = new HBox();
            messageBox.setAlignment(Pos.CENTER_RIGHT);
            messageBox.setSpacing(8);
            messageBox.setPrefWidth(600);
            messageBox.setStyle("-fx-padding: 0 0 12 0");

            Label msgLabel = new Label(message);
            msgLabel.setStyle(
                    "-fx-background-color: #0d9488;" +
                    "-fx-text-fill: #ffffff;" +
                    "-fx-padding: 10 16;" +
                    "-fx-background-radius: 16;" +
                    "-fx-font-size: 13px;" +
                    "-fx-font-family: '-apple-system', 'San Francisco Pro', sans-serif;" +
                    "-fx-wrap-text: true"
            );
            msgLabel.setPrefWidth(300);

            messageBox.getChildren().add(msgLabel);
            chatBoxContainer.getChildren().add(messageBox);
        } catch (Exception e) {
            System.err.println("Error adding user message: " + e.getMessage());
        }
    }

    private void addBotMessage(String message) {
        try {
            if (chatBoxContainer == null) return;
            
            HBox messageBox = new HBox();
            messageBox.setAlignment(Pos.CENTER_LEFT);
            messageBox.setSpacing(8);
            messageBox.setPrefWidth(600);
            messageBox.setStyle("-fx-padding: 0 0 12 0");

            Label msgLabel = new Label("🤖 " + message);
            msgLabel.setStyle(
                    "-fx-background-color: #f0f8f7;" +
                    "-fx-text-fill: #1f2937;" +
                    "-fx-padding: 10 16;" +
                    "-fx-background-radius: 16;" +
                    "-fx-font-size: 13px;" +
                    "-fx-font-family: '-apple-system', 'San Francisco Pro', sans-serif;" +
                    "-fx-wrap-text: true"
            );
            msgLabel.setPrefWidth(300);

            messageBox.getChildren().add(msgLabel);
            chatBoxContainer.getChildren().add(messageBox);
        } catch (Exception e) {
            System.err.println("Error adding bot message: " + e.getMessage());
        }
    }

    private Label addLoadingMessage() {
        try {
            if (chatBoxContainer == null) return null;
            
            HBox messageBox = new HBox();
            messageBox.setAlignment(Pos.CENTER_LEFT);
            messageBox.setSpacing(8);
            messageBox.setPrefWidth(600);
            messageBox.setStyle("-fx-padding: 0 0 12 0");

            Label msgLabel = new Label("🤖 Thinking...");
            msgLabel.setStyle(
                    "-fx-background-color: #f0f8f7;" +
                    "-fx-text-fill: #0d9488;" +
                    "-fx-padding: 10 16;" +
                    "-fx-background-radius: 16;" +
                    "-fx-font-size: 13px;" +
                    "-fx-font-family: '-apple-system', 'San Francisco Pro', sans-serif;" +
                    "-fx-font-style: italic"
            );
            msgLabel.setPrefWidth(300);

            messageBox.getChildren().add(msgLabel);
            chatBoxContainer.getChildren().add(messageBox);
            
            return msgLabel;
        } catch (Exception e) {
            System.err.println("Error adding loading message: " + e.getMessage());
            return null;
        }
    }
}

