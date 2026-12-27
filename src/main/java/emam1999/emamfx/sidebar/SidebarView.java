/*
 To change this license header, choose License Headers in Project Properties.
 To change this template file, choose Tools | Templates
 and open the template in the editor.
 */
package  emam1999.emamfx.sidebar;

/**

 @author MOHAMMED
 */
import  emam1999.emamfx.Helper;
import  emam1999.emamfx.Icon;
import java.util.ArrayList;
import java.util.List;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.*;

public class SidebarView extends AnchorPane {

       private final VBox pagesList;
       private final VBox mainContainer;

       private final double width;

       private boolean collapsed;
       private boolean collapseEnabled;
       private boolean logoutEnabled;

       private static String primaryHexColor;
       private static String secondaryHexColor;

       private static List<Region> allBtns = new ArrayList<>();

       private static List<Section> sections = new ArrayList<>();


       public SidebarView() {
              this(250);
       }


       public SidebarView(double width) {
              this(width , true);
       }


       public SidebarView(double width , boolean darkMode) {
//              this(width , 500 , darkMode?"#34495e" :"#222", "white");
              this(width , 500 , darkMode ? "#333" : "#ddd" , darkMode ? "#ddd" : "#333");
       }


       public SidebarView(double width , double height , String primaryHexColor , String secondaryHexColor) {
              this.width = width;
              setPrefWidth(width);
              allBtns.add(this);
              setPrefHeight(height);
              this.collapsed = false;
              this.collapseEnabled = false;
              this.logoutEnabled = false;

              SidebarView.primaryHexColor = primaryHexColor;
              SidebarView.secondaryHexColor = secondaryHexColor;

              mainContainer = new VBox();
              mainContainer.setLayoutX(10);
              mainContainer.setStyle(
                      "-fx-background-color: " + primaryHexColor + ";"
                      + "-fx-padding: 10 0;"
                      + "-fx-background-radius: 10;"
              );
              VBox.setVgrow(mainContainer , Priority.ALWAYS);

              // =========================
              // Navigation Menu
              // =========================
              pagesList = new VBox(2);
              pagesList.setStyle("-fx-background-color: transparent;");

              // =========================
              // Add Everything
              // =========================
              mainContainer.getChildren().add(pagesList);

              // =========================
              // ScrollPane
              // =========================
              ScrollPane scrollPane = new ScrollPane(mainContainer);
              scrollPane.setStyle(
                      "-fx-background-color: " + primaryHexColor + ";"
                      + "-fx-background-radius: 10;"
              );
              scrollPane.setFitToWidth(true);

              // only show vertical scrollbar when needed
              scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
              scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

              // transparent background
              scrollPane.setStyle(
                      "-fx-background: transparent;"
                      + "-fx-background-color: transparent;"
                      + "-fx-focus-color: transparent;"
                      + "-fx-faint-focus-color: transparent;"
              );
              scrollPane.prefHeightProperty().bind(heightProperty());
              scrollPane.prefWidthProperty().bind(widthProperty());
              AnchorPane.setTopAnchor(scrollPane , 0.0);
              AnchorPane.setBottomAnchor(scrollPane , 0.0);
              AnchorPane.setLeftAnchor(scrollPane , 0.0);
              AnchorPane.setRightAnchor(scrollPane , 0.0);

              // make viewport transparent too
              scrollPane.viewportBoundsProperty().addListener((obs , oldVal , newVal) -> {
                     scrollPane.lookup(".viewport")
                             .setStyle("-fx-background-color: transparent;");
              });
              scrollPane.setPannable(true);
              // =========================
              // Root
              // =========================
              getChildren().add(scrollPane);
       }


       public static PageItem page(String text , Icon icon , Runnable action) {
              return new PageItem(text , icon , action);
       }


       public void setLogoutAction(Runnable action) {
              if ( logoutEnabled ) {
                     return;
              }
              // =========================
              // Logout Section
              // =========================
              String style = "-fx-text-fill: " + secondaryHexColor + ";"
                      + "-fx-background-radius: 5;"
                      + "-fx-padding: 12;"
                      + "-fx-cursor: hand;";
              VBox logoutBox = new VBox(5);
              logoutBox.setAlignment(Pos.CENTER);
              logoutBox.setStyle("-fx-padding: 20 0 0 0;");

              Separator separator = new Separator();
              separator.setStyle("-fx-background-color: #4a6278;");

              Button logoutBtn = new Button("Logout");
              logoutBtn.setPrefWidth(this.width);
              logoutBtn.setGraphic(Helper.createIcon(Icon.LOGOUT , 18 , 18));
              logoutBtn.setFont(Font.font("System Bold" , 14));
              logoutBtn.setStyle("-fx-background-color: #e74c3c;" + style);

              logoutBtn.setOnAction(e -> action.run());
              logoutBtn.setOnMouseEntered(e -> logoutBtn.setStyle("-fx-background-color: #e74c3cba;" + style));
              logoutBtn.setOnMouseExited(e -> logoutBtn.setStyle("-fx-background-color: #e74c3c;" + style));

              logoutBox.getChildren().addAll(separator , logoutBtn);
              mainContainer.getChildren().add(logoutBox);

              allBtns.add(logoutBtn);
              logoutEnabled = true;
       }


       public void addPage(String text , Icon icon , Runnable action) {
              Button actionBtn = createMenuButton(text , icon , action , width);

              pagesList.getChildren().add(actionBtn);
              allBtns.add(actionBtn);
       }


       public void enableCollapse() {
              if ( collapseEnabled ) {
                     return;
              }
              // =========================
              // Collapse Section
              // =========================
              String style = "-fx-padding: 17;"
                      + "-fx-cursor: hand;";
              HBox collapseBox = new HBox(5);
              collapseBox.setAlignment(Pos.CENTER_LEFT);

              Label collapseBtn = new Label();
              collapseBtn.setGraphic(Helper.createIcon(Icon.MENU , 26 , 26));
              collapseBtn.setStyle(style);

              collapseBtn.setOnMouseClicked(e -> handleCollapse());

              collapseBox.getChildren().add(collapseBtn);
              mainContainer.getChildren().add(0 , collapseBox);
              collapseEnabled = true;
       }


       public void addLabel(String text) {
              Label label = new Label(text);
              label.setStyle("    -fx-font-size: 11px;\n"
                      + "    -fx-font-weight: bold;\n"
                      //                      + "    -fx-text-fill: -light-color;\n"
                      + "    -fx-padding: 10 0 5 10;\n"
                      + "    -fx-letter-spacing: 1px;");
              pagesList.getChildren().add(label);
       }


       public void addSeparator() {
              Separator separator = new Separator();
              separator.setStyle("-fx-padding: 10 0;");
              pagesList.getChildren().add(separator);
       }


       // =========================================================
       // Helper
       // =========================================================
       public static MenuButton createMenuButton(String text , Icon icon , Runnable action , double width) {
              return new MenuButton(text , icon , (activeBtn) -> {
                     allBtns.forEach((btn) -> {
                            if ( btn.equals(activeBtn) ) {
                                   btn.setId("active");
                            } else {
                                   btn.setId("inactive");
                            }
                     });
                     sections.forEach((section) -> {
                            section.getSectionButton().setId("inactive");
                            section.getSectionButtons().forEach((btn) -> {
                                   if ( btn.equals(activeBtn) ) {
                                          btn.setId("active");
                                          section.getSectionButton().setId("active");
                                   } else {
                                          btn.setId("inactive");
                                   }
                            });
                     });
                     action.run();
              } , width , secondaryHexColor);

       }
       // =========================================================
       // Actions
       // =========================================================


       private void handleCollapse() {
              double newWidth = collapsed ? width : 75;

              for ( Region btn : allBtns ) {
                     btn.setPrefWidth(newWidth);
              }
              for ( Section section : sections ) {
                     section.setExpanded(collapsed);
                     for ( Button btn : section.getSectionButtons() ) {
                            btn.setPrefWidth(newWidth);
                     }
              }
              collapsed = !collapsed;
       }


       /**
        Adds a collapsible section with a title and list of pages

        @param title the section title
        @param pages a varargs array of PageItem objects or use addPage methods on the returned Section

        @return the created Section object for further customization
        */
       public Section addSection(String title , PageItem... pages) {
              Section section = new Section(title , width , primaryHexColor , secondaryHexColor);

              // Add section button
              pagesList.getChildren().add(section.getSectionButton());

              // Add section content
              pagesList.getChildren().add(section.getContent());

              // Add pages to section
              for ( PageItem page : pages ) {
                     section.addPage(page.getText() , page.getIcon() , page.getAction());
              }

              sections.add(section);
              return section;
       }


       /**
        Adds a collapsible section with a title (empty section, add pages later)

        @param title the section title

        @return the created Section object
        */
       public Section addSection(String title) {
              Section section = new Section(title , width , primaryHexColor , secondaryHexColor);
              pagesList.getChildren().add(section.getSectionButton());
              pagesList.getChildren().add(section.getContent());
              sections.add(section);
              return section;
       }

}
