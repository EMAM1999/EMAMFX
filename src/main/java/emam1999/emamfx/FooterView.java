/*
 To change this license header, choose License Headers in Project Properties.
 To change this template file, choose Tools | Templates
 and open the template in the editor.
 */
package  emam1999.emamfx;

/**

 @author MOHAMMED
 */
import javafx.geometry.*;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class FooterView {

       private final AnchorPane view;

       private final HBox root;

       private final String primaryHexColor;
       private final String secondaryHexColor;

       private final Label copyright;
       private final Label version;

       private final Label email;
       private final Label phone;

       private final Label developer;


       public FooterView() {
              this(50);
       }


       public FooterView(double height) {
              this(height , true);
       }


       public FooterView(double height , boolean darkMode) {
              this(
                      height ,
                      darkMode ? "#333" : "#ddd" ,
                      darkMode ? "#ddd" : "#333"
              );
       }


       public FooterView(double height ,
               String primaryHexColor ,
               String secondaryHexColor) {

              view = new AnchorPane();

              this.primaryHexColor = primaryHexColor;
              this.secondaryHexColor = secondaryHexColor;

              view.setPrefHeight(height);
              view.setMinHeight(height);
              view.setMaxHeight(height);

              // =====================================================
              // ROOT CONTAINER
              // =====================================================
              root = new HBox();

              root.setAlignment(Pos.CENTER_LEFT);

              root.setPadding(new Insets(10 , 20 , 10 , 20));

              root.setSpacing(20);

              root.setStyle(
                      "-fx-background-color: " + this.primaryHexColor + ";"
                      + "-fx-background-radius: 10;"
              );

              AnchorPane.setTopAnchor(root , 0.0);
              AnchorPane.setBottomAnchor(root , 0.0);
              AnchorPane.setLeftAnchor(root , 0.0);
              AnchorPane.setRightAnchor(root , 0.0);

              // =====================================================
              // LEFT SIDE (COPYRIGHT)
              // =====================================================
              VBox leftBox = new VBox(2);

              leftBox.setAlignment(Pos.CENTER_LEFT);

              copyright = createLabel("© 2026 EMAM Projects - All Rights Reserved");
              version = createLabel("Version 1.1.0");

              leftBox.getChildren().addAll(
                      copyright ,
                      version
              );

              // =====================================================
              // CENTER (CONTACTS)
              // =====================================================
              VBox centerBox = new VBox(2);

              centerBox.setAlignment(Pos.CENTER);

              email = createLabel("Email: moh.ash.ham.998@gmail.com");
              phone = createLabel("Phone: +20 155 255 1432");

              centerBox.getChildren().addAll(
                      email ,
                      phone
              );

              HBox.setHgrow(centerBox , Priority.ALWAYS);

              // =====================================================
              // RIGHT SIDE (DEVELOPER)
              // =====================================================
              VBox rightBox = new VBox(2);

              rightBox.setAlignment(Pos.CENTER_RIGHT);

              developer = createLabel("Developed By Eng.Mohammed Ashraf");

              Hyperlink fb = Helper.createHyperlink(
                      "" ,
                      Icon.FACEBOOK ,
                      "https://web.facebook.com/F.EMAM1999/directory_contact_info");
              fb.setTextFill(Color.web(this.secondaryHexColor));
              Hyperlink whatsapp = Helper.createHyperlink(
                      "" ,
                      Icon.WHATSAPP ,
                      "https://wa.me/+201552551432?text=Hello");
              whatsapp.setTextFill(Color.web(this.secondaryHexColor));
              Hyperlink github = Helper.createHyperlink(
                      "" ,
                      Icon.GITHUB ,
                      "https://github.com/EMAM1999");
              github.setTextFill(Color.web(this.secondaryHexColor));
              HBox contactsApps = new HBox(10 , fb , whatsapp , github);
              contactsApps.setAlignment(Pos.CENTER_RIGHT);

              rightBox.getChildren().addAll(developer , contactsApps);

              // =====================================================
              // ADD EVERYTHING
              // =====================================================
              root.getChildren().addAll(leftBox , centerBox , rightBox);

              HBox.setHgrow(leftBox , Priority.ALWAYS);
              HBox.setHgrow(rightBox , Priority.ALWAYS);

              view.getChildren().add(root);
       }


       public void setHeight(double height) {
              view.setPrefHeight(height);
              view.setMinHeight(height);
              view.setMaxHeight(height);
       }


       public AnchorPane getView() {
              return view;
       }


       // =====================================================
       // HELPER METHOD
       // =====================================================
       private Label createLabel(String text) {

              Label label = new Label(text);

              label.setTextFill(
                      Color.web(this.secondaryHexColor)
              );

              label.setFont(Font.font("System" , FontWeight.NORMAL , 13));

              return label;
       }


       public void setVersion(String v) {
              version.setText("Version " + v);
       }


       public void setCopyRight(String info) {
              copyright.setText("© " + info + " - All Rights Reserved");
       }


       public void setContact(String email , String phone) {
              this.email.setText("Email: " + email);
              this.phone.setText("Phone: " + phone);
       }


       public void setDeveloperName(String name) {
              developer.setText("Developed By " + name);
       }


       public void setDeveloperContactIcons() {
       }

}
