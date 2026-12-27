/*
 To change this license header, choose License Headers in Project Properties.
 To change this template file, choose Tools | Templates
 and open the template in the editor.
 */
package  emam1999.emamfx;

/**

 @author MOHAMMED
 */
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class NavbarView extends AnchorPane {

       private final HBox root;

       private final String primaryHexColor;
       private final String secondaryHexColor;
       private final Label centerMessage;
       private final Label projectName;
       ///
       private final Label userData;

       private final HBox leftBox;


       public NavbarView() {
              this(70);
       }


       public NavbarView(double height) {
              this(height , true);
       }


       public NavbarView(double height , boolean darkMode) {
              this(height , darkMode ? "#333" : "#ddd" , darkMode ? "#ddd" : "#333");
       }


       public NavbarView(double height , String primaryHexColor , String secondaryHexColor) {

              this.primaryHexColor = primaryHexColor;
              this.secondaryHexColor = secondaryHexColor;

              setPrefHeight(height);
              setMinHeight(height);
              setMaxHeight(height);

              // =====================================================
              // Root Container
              // =====================================================
              root = new HBox();
              root.setAlignment(Pos.CENTER_LEFT);

              root.setPadding(new Insets(10 , 20 , 10 , 20));

              root.setSpacing(10);

              root.setStyle(
                      "-fx-background-color: " + this.primaryHexColor + ";"
                      + "-fx-background-radius: 10;"
              );

              AnchorPane.setTopAnchor(root , 0.0);
              AnchorPane.setBottomAnchor(root , 0.0);
              AnchorPane.setLeftAnchor(root , 0.0);
              AnchorPane.setRightAnchor(root , 0.0);

              // =====================================================
              // LEFT SIDE (LOGO)
              // =====================================================
              leftBox = new HBox(10);
              leftBox.setAlignment(Pos.CENTER_LEFT);

              projectName = new Label("My Project");
              projectName.setTextFill(Color.web(this.secondaryHexColor));
              projectName.setFont(Font.font("System" , FontWeight.BOLD , 20));

              leftBox.getChildren().addAll(
                      Helper.createIcon(Icon.COMPANY , 50 , 50) ,
                      projectName
              );

              // =====================================================
              // CENTER MESSAGE
              // =====================================================
              centerMessage = new Label("Welcome Back");

              centerMessage.setTextFill(Color.web(this.secondaryHexColor));

              centerMessage.setFont(Font.font("System" , FontWeight.BOLD , 18));

              StackPane centerPane = new StackPane(centerMessage);

              centerPane.setAlignment(Pos.CENTER);

              HBox.setHgrow(centerPane , Priority.ALWAYS);

              // =====================================================
              // RIGHT SIDE (USER)
              // =====================================================
              HBox rightBox = new HBox();

              rightBox.setAlignment(Pos.CENTER_RIGHT);

              userData = new Label();
              userData.setTextFill(Color.web(this.secondaryHexColor));
              userData.setFont(Font.font("System" , FontWeight.BOLD , 14));

              rightBox.getChildren().add(userData);
              // =====================================================
              // USER AVATAR (COMMENTED FOR NOW)
              // =====================================================
              /*
               ImageView avatar = createIcon(
               Icons.AVATAR,
               42,
               42
               );

               Circle clip = new Circle(21, 21, 21);
               avatar.setClip(clip);

               rightBox.getChildren().add(avatar);
               */
              // =====================================================
              // ADD EVERYTHING
              // =====================================================
              root.getChildren().addAll(leftBox , centerPane , rightBox);

              getChildren().add(root);
       }


       public HBox getView() {
              return root;
       }


       // =====================================================
       // PUBLIC METHODS
       // =====================================================
       public void setUserData(String text) {
              userData.setText(text);
       }


       public void setMessage(String text) {
              centerMessage.setText(text);
       }


       public void setProjectName(String name) {
              projectName.setText(name);
       }


       public void setLogo(String path) {
              leftBox.getChildren().set(0 , Helper.createImage(path , 50 , 50));
       }

}
