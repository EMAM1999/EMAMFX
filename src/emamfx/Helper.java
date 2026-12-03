/*
 To change this license header, choose License Headers in Project Properties.
 To change this template file, choose Tools | Templates
 and open the template in the editor.
 */
package emamfx;

import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Timer;
import java.util.TimerTask;
import javafx.application.*;
import javafx.scene.control.*;
import javafx.scene.image.*;
import javafx.scene.layout.*;
import javafx.scene.text.*;
import javafx.stage.*;

/**

 @author MOHAMMED
 */
public class Helper {

       public static File chooseFile(Window window) {
              FileChooser chooser = new FileChooser();
              chooser.setTitle("Choose File");
              chooser.getExtensionFilters().addAll(
                      new FileChooser.ExtensionFilter(
                              "Files" , "*.*")
              );

              return chooser.showOpenDialog(window);
       }


       public static File chooseImage(Window window) {
              FileChooser chooser = new FileChooser();
              chooser.setTitle("Choose Image");
              chooser.getExtensionFilters().addAll(
                      new FileChooser.ExtensionFilter(
                              "Images" , "*.png" , "*.jpg" , "*.jpeg" , "*.gif")
              );

              return chooser.showOpenDialog(window);
       }


       public static void scheduleAtFixedRate(Runnable runnable , int delay , int time) {
              new Timer(true).scheduleAtFixedRate(
                      new TimerTask() {
                     @Override
                     public void run() {
                            Platform.runLater(runnable);
                     }
              } , delay , time);
       }


       public static ImageView createImage(String path , double width , double height) {
              ImageView imageView = new ImageView();

              Image image = new Image(new File(path).toURI().toString());

              imageView.setImage(image);
              imageView.setFitWidth(width);
              imageView.setFitHeight(height);
              imageView.setPreserveRatio(true);

              return imageView;
       }


       public static ImageView createIcon(Icon path , double width , double height) {
              ImageView imageView = new ImageView();

              Image image = new Image(Helper.class
                      .getResourceAsStream(path.getPath()));

              imageView.setImage(image);
              imageView.setFitWidth(width);
              imageView.setFitHeight(height);
              imageView.setPreserveRatio(true);

              return imageView;
       }


       public static Hyperlink createHyperlink(String string) {
              Hyperlink link = new Hyperlink(string);
              link.setBorder(Border.EMPTY);
              link.setFont(Font.font("System" , FontWeight.NORMAL , 13));
              link.setStyle("-fx-padding: 0;" + "-fx-underline: false;");
              return link;
       }


       public static Hyperlink createHyperlink(String string , Icon icon) {
              Hyperlink link = createHyperlink(string);
              link.setGraphic(Helper.createIcon(icon , 20 , 20));
              return link;
       }


       public static Hyperlink createHyperlink(String string , Icon icon , String linkUrl) {
              Hyperlink link = createHyperlink(string , icon);
              link.setOnAction(e -> {
                     try {
                            Desktop.getDesktop().browse(new URI(linkUrl));
                     } catch ( IOException | URISyntaxException ex ) {
                     }
              });
              return link;
       }

}
