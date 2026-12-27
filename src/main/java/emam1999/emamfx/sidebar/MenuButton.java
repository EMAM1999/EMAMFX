/*
 To change this license header, choose License Headers in Project Properties.
 To change this template file, choose Tools | Templates
 and open the template in the editor.
 */
package  emam1999.emamfx.sidebar;

import  emam1999.emamfx.Helper;
import  emam1999.emamfx.Icon;
import java.util.function.Consumer;
import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.*;

/**

 @author MOHAMMED
 */
public class MenuButton extends Button {

       String text;
       Icon icon;
       Consumer<Region> action;
       double btnWidth;


       public MenuButton(String text , Icon icon , Consumer<Region> action , double btnWidth , String textColor) {
              this.text = text;
              this.icon = icon;
              this.action = action;
              this.btnWidth = btnWidth;

              setText(" " + text);
              setPrefWidth(btnWidth);

              setGraphic(Helper.createIcon(icon , 18 , 18));

              applyActionActivation(this , textColor , false , action);
       }


       public static void applyActionActivation(Button btn , String textColor , boolean isSection , Consumer<Region> action) {
              String style
                      = "-fx-text-fill: " + textColor + ";"
                      + "-fx-background-radius: 5;"
                      + "-fx-cursor: hand;";

              btn.setAlignment(Pos.TOP_LEFT);
              btn.setStyle("-fx-background-color: #0000;" + style);
              btn.setFont(
                      isSection
                              ? Font.font("System" , 12)
                              : Font.font("System" , FontWeight.BOLD , 14)
              );

              btn.setPadding(new Insets(12 , 15 , 12 , isSection ? 15 : 40));

              btn.idProperty().addListener((id) -> {
                     if ( "active".equals(btn.getId()) ) {
                            btn.setStyle("-fx-padding: 12 10 12 "
                                    + (isSection
                                            ? "20" : "45")
                                    + " ;-fx-background-color: #0003;" + style);
                     } else {
                            btn.setStyle("-fx-background-color: transparent;" + style);
                     }
              });

              btn.setOnAction(e -> action.accept(btn));
              btn.setOnMouseEntered(e -> {
                     btn.setStyle("-fx-padding: 12 10 12 "
                             + (isSection
                                     ? "20" : "45")
                             + ";-fx-background-color: #0003;" + style);
              });
              btn.setOnMouseExited(e -> {
                     if ( "active".equals(btn.getId()) ) {
                            if ( isSection ) {
                                   btn.setPadding(new Insets(12 , 15 , 12 , 15));
                            } else {
                                   btn.setPadding(new Insets(12 , 15 , 12 , 40));
                            }
                            btn.setStyle("-fx-padding: 12 10 12 "
                                    + (isSection
                                            ? "20" : "45")
                                    + ";-fx-background-color: #0003;" + style);
                     } else {
                            btn.setStyle("-fx-background-color: transparent;" + style);
                     }
              });

       }

}
