// Add these new classes at the top of the file (after imports)
package  emam1999.emamfx.sidebar;

// ... existing imports ...
import  emam1999.emamfx.Icon;
import java.util.ArrayList;
import java.util.List;
import javafx.geometry.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.*;

// New class to represent a collapsible section
public final class Section {

       private final String title;
       private final double width;
       private final String primaryHexColor;
       private final String secondaryHexColor;
       private final VBox content;
       private final Button sectionButton;
       private final List<Button> sectionButtons;
       private boolean expanded;


       public Section(String title , double width , String primaryHexColor , String secondaryHexColor) {
              this.title = title;
              this.width = width;
              this.primaryHexColor = primaryHexColor;
              this.secondaryHexColor = secondaryHexColor;
              this.content = new VBox(2);
              this.content.setStyle("-fx-background-color: transparent;");
              this.sectionButtons = new ArrayList<>();

              // Create section button
              this.sectionButton = new Button(" " + title);
              this.sectionButton.setPrefWidth(250);
              MenuButton.applyActionActivation(
                      sectionButton , secondaryHexColor , true ,
                      (btn) -> toggleSection()
              );

              // Add arrow indicator
              Label arrowLabel = new Label("▼");
              arrowLabel.setTextFill(Color.web(secondaryHexColor));
              arrowLabel.setStyle("-fx-font-size: 10px;");

              HBox headerBox = new HBox(5);
              headerBox.setAlignment(Pos.CENTER_LEFT);
              headerBox.getChildren().addAll(arrowLabel);
              this.sectionButton.setGraphic(headerBox);

              setExpanded(false);
       }


       public void toggleSection() {
              expanded = !expanded;
              content.setVisible(expanded);
              content.setManaged(expanded);

              // Update arrow direction
              Label arrowLabel = (Label) ((HBox) sectionButton.getGraphic()).getChildren().get(0);
              arrowLabel.setText(expanded ? "▼" : "►");
       }


       public void setExpanded(boolean expanded) {
              this.expanded = expanded;
              content.setVisible(expanded);
              content.setManaged(expanded);
              Label arrowLabel = (Label) ((HBox) sectionButton.getGraphic()).getChildren().get(0);
              arrowLabel.setText(expanded ? "▼" : "►");
       }


       public Button getSectionButton() {
              return sectionButton;
       }


       public VBox getContent() {
              return content;
       }


       public List<Button> getSectionButtons() {
              return sectionButtons;
       }


       public void addPage(String text , Icon icon , Runnable action) {
              SidebarView.page(text , icon , action);
              Button actionBtn = SidebarView.createMenuButton(text , icon , action , width);
              sectionButtons.add(actionBtn);
              content.getChildren().add(actionBtn);
       }


       public void addSeparator() {
              Separator separator = new Separator();
              separator.setStyle("-fx-padding: 5 0;");
              content.getChildren().add(separator);
       }


       public void addLabel(String text) {
              Label label = new Label(text);
              label.setStyle("    -fx-font-size: 11px;\n    -fx-font-weight: bold;\n    -fx-padding: 10 0 5 15;\n    -fx-letter-spacing: 1px;\n    -fx-text-fill: " + secondaryHexColor + ";");
              content.getChildren().add(label);
       }

}
