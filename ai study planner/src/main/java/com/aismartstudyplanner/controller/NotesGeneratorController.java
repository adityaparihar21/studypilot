package com.aismartstudyplanner.controller;

import com.aismartstudyplanner.utils.OpenAIAPI;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class NotesGeneratorController {
    @FXML
    private TextField topicInput;
    @FXML
    private TextArea generatedNotesArea;
    @FXML
    private Button generateButton;
    @FXML
    private Label statusLabel;

    @FXML
    private void initialize() {
        try {
            if (generateButton != null) {
                generateButton.setOnAction(event -> generateNotes());
            }
        } catch (Exception e) {
            System.err.println("Error initializing Notes Generator: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void generateNotes() {
        try {
            if (topicInput == null || generatedNotesArea == null || statusLabel == null) {
                return;
            }
            
            String topic = topicInput.getText().trim();
            if (topic.isEmpty()) {
                if (statusLabel != null) statusLabel.setText("❌ Please enter a topic");
                return;
            }

            if (statusLabel != null) statusLabel.setText("⏳ Generating notes from ChatGPT...");
            if (generateButton != null) generateButton.setDisable(true);
            
            // Generate notes in background thread
            Thread notesThread = new Thread(() -> {
                try {
                    String notes = OpenAIAPI.generateNotes(topic);
                    
                    // Update UI on JavaFX thread
                    javafx.application.Platform.runLater(() -> {
                        try {
                            generatedNotesArea.setText(notes);
                            if (statusLabel != null) statusLabel.setText("✅ Notes generated successfully!");
                        } catch (Exception e) {
                            System.err.println("Error updating UI: " + e.getMessage());
                        }
                        if (generateButton != null) generateButton.setDisable(false);
                    });
                } catch (Exception e) {
                    System.err.println("Error generating notes: " + e.getMessage());
                    javafx.application.Platform.runLater(() -> {
                        if (statusLabel != null) statusLabel.setText("❌ Error: " + e.getMessage());
                        if (generatedNotesArea != null) 
                            generatedNotesArea.setText("Failed to generate notes. Please ensure OpenAI API key is set.");
                        if (generateButton != null) generateButton.setDisable(false);
                    });
                }
            });
            notesThread.setDaemon(true);
            notesThread.start();

        } catch (Exception e) {
            System.err.println("Error in note generation: " + e.getMessage());
            if (statusLabel != null) statusLabel.setText("❌ Error generating notes");
            if (generateButton != null) generateButton.setDisable(false);
        }
    }
}

