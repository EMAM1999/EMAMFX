/*
 To change this license header, choose License Headers in Project Properties.
 To change this template file, choose Tools | Templates
 and open the template in the editor.
 */
package  emam1999.emamfx;

import javafx.scene.control.ToggleButton;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Circle;
import javafx.scene.paint.Color;
import javafx.animation.TranslateTransition;
import javafx.animation.FadeTransition;
import javafx.util.Duration;
import javafx.scene.effect.DropShadow;
import javafx.scene.input.MouseEvent;

/**
 A stylish custom toggle button with smooth animations

 @author MOHAMMED
 */
public class CustomToggleButton extends StackPane {

       private ToggleButton toggleButton;
       private Rectangle background;
       private Circle thumb;
       private Color selectColor = Color.web("#4CAF50");    // Green
       private Color unSelectColor = Color.web("#E0E0E0"); // Light gray
       private Color selectThumbColor = Color.WHITE;
       private Color unSelectThumbColor = Color.WHITE;
       private boolean isSelected = false;

       // Animation transitions
       private TranslateTransition thumbTransition;
       private FadeTransition backgroundTransition;

       // Dimensions
       private static final double WIDTH = 60;
       private static final double HEIGHT = 30;
       private static final double THUMB_SIZE = 24;
       private static final double THUMB_OFFSET = 2;


       public CustomToggleButton() {
              initializeComponents();
              setupLayout();
              setupAnimations();
              setupEventHandlers();
              applyStyle();
       }


       private void initializeComponents() {
              // Create background rectangle with rounded corners
              background = new Rectangle(WIDTH , HEIGHT);
              background.setArcWidth(HEIGHT);
              background.setArcHeight(HEIGHT);
              background.setFill(unSelectColor);
              background.setEffect(new DropShadow(5 , Color.rgb(0 , 0 , 0 , 0.3)));

              // Create thumb circle
              thumb = new Circle(THUMB_SIZE / 2);
              thumb.setFill(unSelectThumbColor);
              thumb.setEffect(new DropShadow(3 , Color.rgb(0 , 0 , 0 , 0.4)));

              // Create hidden toggle button for state management
              toggleButton = new ToggleButton();
              toggleButton.setVisible(false);
              toggleButton.setManaged(false);

              // Set initial position
              thumb.setTranslateX(-WIDTH / 2 + THUMB_SIZE / 2 + THUMB_OFFSET);
       }


       private void setupLayout() {
              this.getChildren().addAll(background , thumb);
              this.setPrefSize(WIDTH , HEIGHT);
              this.setMinSize(WIDTH , HEIGHT);
              this.setMaxSize(WIDTH , HEIGHT);
              this.setCursor(javafx.scene.Cursor.HAND);
       }


       private void setupAnimations() {
              // Thumb slide animation
              thumbTransition = new TranslateTransition(Duration.millis(300) , thumb);
              thumbTransition.setInterpolator(javafx.animation.Interpolator.EASE_BOTH);

              // Background color transition
              backgroundTransition = new FadeTransition(Duration.millis(300) , background);
              backgroundTransition.setInterpolator(javafx.animation.Interpolator.EASE_BOTH);
       }


       private void setupEventHandlers() {
              this.setOnMouseClicked((MouseEvent event) -> {
                     toggle();
              });

              // Hover effects
              this.setOnMouseEntered((MouseEvent event) -> {
                     this.setScaleX(1.05);
                     this.setScaleY(1.05);
              });

              this.setOnMouseExited((MouseEvent event) -> {
                     this.setScaleX(1.0);
                     this.setScaleY(1.0);
              });

              // Press effect
              this.setOnMousePressed((MouseEvent event) -> {
                     this.setScaleX(0.95);
                     this.setScaleY(0.95);
              });

              this.setOnMouseReleased((MouseEvent event) -> {
                     this.setScaleX(1.0);
                     this.setScaleY(1.0);
              });
       }


       private void applyStyle() {
              // Add smooth transitions for scaling
              this.styleProperty().set(
                      "-fx-transition: all 0.2s ease-in-out;"
                      + "-fx-cursor: hand;"
              );
       }


       /**
        Toggle the button state
        */
       public void toggle() {
              setSelected(!isSelected);
       }


       /**
        Set the selection state of the toggle button

        @param selected true for selected, false for unselected
        */
       public void setSelected(boolean selected) {
              this.isSelected = selected;
              toggleButton.setSelected(selected);
              updateVisuals();
       }


       /**
        Get the current selection state

        @return true if selected, false otherwise
        */
       public boolean isSelected() {
              return isSelected;
       }


       /**
        Set the color when button is selected

        @param color The color to use when selected
        */
       public void setSelectColor(Color color) {
              this.selectColor = color;
              if ( isSelected ) {
                     updateVisuals();
              }
       }


       /**
        Set the color when button is unselected

        @param color The color to use when unselected
        */
       public void setUnSelectColor(Color color) {
              this.unSelectColor = color;
              if ( !isSelected ) {
                     updateVisuals();
              }
       }


       /**
        Set the thumb color when selected

        @param color The color for the thumb when selected
        */
       public void setSelectThumbColor(Color color) {
              this.selectThumbColor = color;
              if ( isSelected ) {
                     updateVisuals();
              }
       }


       /**
        Set the thumb color when unselected

        @param color The color for the thumb when unselected
        */
       public void setUnSelectThumbColor(Color color) {
              this.unSelectThumbColor = color;
              if ( !isSelected ) {
                     updateVisuals();
              }
       }


       /**
        Set both select and unselect colors at once

        @param selectColor Color when selected
        @param unSelectColor Color when unselected
        */
       public void setColors(Color selectColor , Color unSelectColor) {
              this.selectColor = selectColor;
              this.unSelectColor = unSelectColor;
              updateVisuals();
       }


       /**
        Get the background color when selected

        @return The select color
        */
       public Color getSelectColor() {
              return selectColor;
       }


       /**
        Get the background color when unselected

        @return The unselect color
        */
       public Color getUnSelectColor() {
              return unSelectColor;
       }


       private void updateVisuals() {
              if ( isSelected ) {
                     // Move thumb to right
                     thumbTransition.setToX(WIDTH / 2 - THUMB_SIZE / 2 - THUMB_OFFSET);
                     // Change background color to select color
                     background.setFill(selectColor);
                     // Change thumb color
                     thumb.setFill(selectThumbColor);
              } else {
                     // Move thumb to left
                     thumbTransition.setToX(-WIDTH / 2 + THUMB_SIZE / 2 + THUMB_OFFSET);
                     // Change background color to unselect color
                     background.setFill(unSelectColor);
                     // Change thumb color
                     thumb.setFill(unSelectThumbColor);
              }
              // Play animation
              thumbTransition.play();
       }


       /**
        Enable or disable the toggle button

        @param enable
        */
       public void setEnable(boolean enable) {
              boolean disabled = !enable;
              this.setDisable(disabled);
              if ( disabled ) {
                     this.setOpacity(0.5);
                     this.setCursor(javafx.scene.Cursor.DEFAULT);
              } else {
                     this.setOpacity(1.0);
                     this.setCursor(javafx.scene.Cursor.HAND);
              }
       }


       /**
        Get the underlying ToggleButton for additional functionality

        @return The ToggleButton instance
        */
       public ToggleButton getToggleButton() {
              return toggleButton;
       }

}
