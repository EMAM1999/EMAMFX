/*
 To change this license header, choose License Headers in Project Properties.
 To change this template file, choose Tools | Templates
 and open the template in the editor.
 */
package emam1999.emamfx.dialog;

import javafx.scene.control.*;
import javafx.scene.layout.*;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import javafx.scene.Node;

/**

 @author MOHAMMED
 @param <T>
 */
public class Popup {

       // =====================================================
       // Fields
       // =====================================================
       private final Stage stage;

       private Pane content;

       private final ScrollPane scrollPane;


       // =====================================================
       // Constructor
       // =====================================================
       public Popup(Stage owner , Node... nodes) {
              this.content = new Pane(nodes);
              this.scrollPane = new ScrollPane(this.content);

              this.stage = new Stage();
              stage.initOwner(owner);
              stage.initModality(Modality.WINDOW_MODAL);
              stage.initStyle(StageStyle.UTILITY);

              stage.setResizable(false);

              initialize();
       }

       // =====================================================
       // Initialize
       // =====================================================

       private void initialize() {
              content.setPadding(new Insets(25));

//              content.setStyle(
//                      "-fx-background-color: white;"
//              );
//              content.setPrefWidth(500);
//              content.setMinWidth(500);
//              content.setMaxWidth(500);
              // =================================================
              // Scroll
              // =================================================
              scrollPane.setFitToWidth(true);
              scrollPane.setStyle("-fx-background-color: transparent;");

//              scrollPane.setPrefViewportHeight(50);
              // =================================================
              // Scene
              // =================================================
              Scene scene = new Scene(scrollPane);

              stage.setScene(scene);

              stage.sizeToScene();
       }


       public void setTitle(String title) {
              stage.setTitle(title);
       }


       public void setContent(Region content) {
              this.content.getChildren().clear();
              this.content.getChildren().add(content);
       }


       public void show() {
              stage.show();
       }


       public void showAndWait() {
              stage.showAndWait();
       }


       public Stage getStage() {
              return stage;
       }

}
