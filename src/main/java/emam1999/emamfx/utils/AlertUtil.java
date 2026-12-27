package  emam1999.emamfx.utils;

import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.scene.layout.VBox;
import javafx.scene.control.Label;
import javafx.geometry.Insets;

import java.util.Optional;
import javafx.stage.*;

/**
 * Utility class for showing various alert dialogs throughout the application
 * Provides consistent styling and behavior for all popup messages
 * 
 * @author MOHAMMED
 * @version 1.0
 */
public class AlertUtil {
    
    /**
     * Shows an information dialog with the specified title and message
     * 
     * @param title dialog title
     * @param message dialog content message
     */
    public static void showInfo(String title, String message) {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        applyDialogStyle(alert);
        alert.showAndWait();
    }
    
    /**
     * Shows a warning dialog with the specified title and message
     * 
     * @param title dialog title
     * @param message dialog content message
     */
    public static void showWarning(String title, String message) {
        Alert alert = new Alert(AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        applyDialogStyle(alert);
        alert.showAndWait();
    }
    
    /**
     * Shows an error dialog with the specified title and message
     * 
     * @param title dialog title
     * @param message dialog content message
     */
    public static void showError(String title, String message) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        applyDialogStyle(alert);
        alert.showAndWait();
    }
    
    /**
     * Shows a confirmation dialog and returns user's choice
     * 
     * @param title dialog title
     * @param message confirmation message
     * @return true if user clicked OK/Yes, false otherwise
     */
    public static boolean showConfirmation(String title, String message) {
        Alert alert = new Alert(AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        applyDialogStyle(alert);
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }
    
    /**
     * Shows a custom confirmation dialog with Yes/No buttons
     * 
     * @param title dialog title
     * @param message confirmation message
     * @return true if user clicked Yes, false otherwise
     */
    public static boolean showYesNoConfirmation(String title, String message) {
        Alert alert = new Alert(AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        
        ButtonType yesButton = new ButtonType("Yes");
        ButtonType noButton = new ButtonType("No");
        alert.getButtonTypes().setAll(yesButton, noButton);
        
        applyDialogStyle(alert);
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == yesButton;
    }
    
    /**
     * Shows a detailed error dialog with stack trace
     * 
     * @param title dialog title
     * @param message error message
     * @param exception the exception to display
     */
    public static void showDetailedError(String title, String message, Exception exception) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(message);
        
        VBox content = new VBox();
        content.setPadding(new Insets(10));
        content.setSpacing(10);
        
        Label errorLabel = new Label("Error Details:");
        errorLabel.setStyle("-fx-font-weight: bold;");
        
        Text errorText = new Text(exception.toString());
        errorText.setFont(Font.font("Monospaced", 12));
        
        content.getChildren().addAll(errorLabel, errorText);
        alert.getDialogPane().setContent(content);
        
        applyDialogStyle(alert);
        alert.showAndWait();
    }
    
    /**
     * Applies custom styling to dialog windows
     * 
     * @param alert the alert to style
     */
    private static void applyDialogStyle(Alert alert) {
        Stage stage = (Stage) alert.getDialogPane().getScene().getWindow();
        try {
            stage.getScene().getStylesheets().add(
                alert.getClass().getResource("/resources/css/styles.css").toExternalForm()
            );
        } catch (Exception e) {
            // Stylesheet not found, use default
        }
        alert.getDialogPane().setStyle("-fx-font-family: 'Segoe UI'; -fx-font-size: 13px;");
    }
}