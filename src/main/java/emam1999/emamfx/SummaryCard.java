package  emam1999.emamfx;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class SummaryCard extends VBox {

       private final Label titleLabel;
       private final Label dataLabel;

       private final StackPane iconContainer;


       public SummaryCard(String title , String data , Icon iconPath , String mainColor) {

              // =====================================================
              // ROOT
              // =====================================================
              setSpacing(12);

              setAlignment(Pos.TOP_LEFT);

              setPadding(new Insets(14));

              setPrefHeight(110);
              setMinSize(120 , 120);

              setMaxHeight(120);
//              setMaxSize(120 , 110);

              setStyle(
                      "-fx-background-color: " + transparent(mainColor , 0.08) + ";"
                      + "-fx-border-color: " + transparent(mainColor , 0.5) + ";"
                      + "-fx-border-width: 1.5;"
                      + "-fx-background-radius: 14;"
                      + "-fx-border-radius: 14;"
              );

              // =====================================================
              // ICON
              // =====================================================
              iconContainer = new StackPane();

              iconContainer.setPrefSize(36 , 36);
              iconContainer.setMinSize(36 , 36);
              iconContainer.setMaxSize(36 , 36);

              iconContainer.setStyle(
                      "-fx-background-color: " + transparent(mainColor , 0.25) + ";"
                      + "-fx-background-radius: 10;"
              );

              ImageView icon = createIcon(iconPath , 20 , 20);
              iconContainer.getChildren().add(icon);

              // =====================================================
              // TITLE
              // =====================================================
              titleLabel = new Label(title);

              titleLabel.setFont(Font.font("System" , FontWeight.BOLD , 14)
              );

              titleLabel.setTextFill(Color.web("#111"));

              // =====================================================
              // DATA
              // =====================================================
              dataLabel = new Label(data);

              dataLabel.setFont(Font.font("System" , FontWeight.NORMAL , 12));

              dataLabel.setTextFill(Color.web("#222"));

              // =====================================================
              // ADD
              // =====================================================
              getChildren().addAll(
                      iconContainer ,
                      titleLabel ,
                      dataLabel
              );
       }


       // =========================================================
       // HELPER METHODS
       // =========================================================
       private ImageView createIcon(Icon icon ,
               double width ,
               double height) {

              ImageView imageView = new ImageView();

              Image image = new Image(
                      getClass().getResourceAsStream(icon.getPath())
              );

              imageView.setImage(image);

              imageView.setFitWidth(width);
              imageView.setFitHeight(height);

              imageView.setPreserveRatio(true);

              return imageView;
       }


       /*
        Converts:
        #ff0000 + 0.1 opacity
        =>
        rgba(255,0,0,0.1)
        */
       private String transparent(String hexColor , double opacity) {

              Color color = Color.web(hexColor);

              int r = (int) (color.getRed() * 255);
              int g = (int) (color.getGreen() * 255);
              int b = (int) (color.getBlue() * 255);

              return String.format("rgba(%d,%d,%d,%.2f)" , r , g , b , opacity);
       }

}
