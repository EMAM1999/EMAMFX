/*
 To change this license header, choose License Headers in Project Properties.
 To change this template file, choose Tools | Templates
 and open the template in the editor.
 */
package emamfx;

import databasemanager.exceptions.ConnectionException;
import emamfx.sidebar.SidebarView;
import emamfx.dialog.CustomDialog;
import emamfx.dialog.Mode;
import java.util.Arrays;
import java.util.List;
import javafx.application.*;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

/**

 @author MOHAMMED
 */
public class EMAMFX extends Application {

       @Override
       public void start(Stage stage) throws ConnectionException {

              NavbarView navbar = new NavbarView();

              navbar.setMessage("Dashboard");
              navbar.setProjectName("Project Name");
//              navbar.setLogo(Icons.MENU);

              // Create your custom sidebar view
              SidebarView sidebarView = new SidebarView(200);
              sidebarView.enableCollapse();

              sidebarView.addSeparator();
              sidebarView.addLabel("PEOPLE");

              sidebarView.addSeparator();
              sidebarView.addSection(("السلام عليكم") ,
                      SidebarView.page(("items") , Icon.BOX ,
                              () -> System.out.println("aaaa")) ,
                      SidebarView.page(("categories") , Icon.FOLDER ,
                              () -> System.out.println("aaaa"))
              );
              sidebarView.addSeparator();
              sidebarView.addPage("dashboard" , Icon.LOGOUT , () -> System.out.println("aaaa"));
              sidebarView.addPage("dashboard" , Icon.LOGOUT , () -> System.out.println("aaaa"));
              sidebarView.addPage("dashboard" , Icon.LOGOUT , () -> System.out.println("aaaa"));
              sidebarView.addPage("dashboard" , Icon.LOGOUT , () -> System.out.println("aaaa"));
              sidebarView.addPage("dashboard" , Icon.LOGOUT , () -> System.out.println("aaaa"));
              sidebarView.addPage("dashboard" , Icon.LOGOUT , () -> System.out.println("aaaa"));

              // Root Layout
              BorderPane root = new BorderPane();
              LineChart plot = new LineChart(500 , 250);
              plot.setChartTitle("Daily Income Chart");
              plot.setXTitle("Days");
              plot.setYTitle("Income");
              plot.setData(new Object[] { "1" , 2.0 , true } , new double[] { -10 , -5 , -20 });
////////////////////////////////////
              CustomTable<User> table = new CustomTable<>(User.class);

              table.setHeaders(
                      "ID" ,
                      "Name" ,
                      "Username" ,
                      "Email" ,
                      "Phone" ,
                      "Active"
              );
              table.setPrefWidth(700);
              List<User> users = Arrays.asList(
                      new User("1" , "name1" , "phone1" , "email1" , true) ,
                      new User("2" , "name2" , "phone2" , "email2" , false) ,
                      new User("3" , "name3" , "phone3" , "email3" , false) ,
                      new User("4" , "name4" , "phone4" , "email4" , true) ,
                      new User("5" , "name5" , "phone5" , "email5" , false) ,
                      new User("6" , "name5" , "phone5" , "email5" , false) ,
                      new User("7" , "name5" , "phone5" , "email5" , false) ,
                      new User("8" , "name5" , "phone5" , "email5" , false) ,
                      new User("9" , "name5" , "phone5" , "email5" , false) ,
                      new User("10" , "name5" , "phone5" , "email5" , false) ,
                      new User("1" , "name1" , "phone1" , "email1" , true) ,
                      new User("2" , "name2" , "phone2" , "email2" , false) ,
                      new User("3" , "name3" , "phone3" , "email3" , false) ,
                      new User("4" , "name4" , "phone4" , "email4" , true) ,
                      new User("5" , "name5" , "phone5" , "email5" , false) ,
                      new User("6" , "name5" , "phone5" , "email5" , false) ,
                      new User("7" , "name5" , "phone5" , "email5" , false) ,
                      new User("8" , "name5" , "phone5" , "email5" , false) ,
                      new User("9" , "name5" , "phone5" , "email5" , false) ,
                      new User("10" , "name5" , "phone5" , "email5" , false) ,
                      new User("10" , "name5" , "phone5" , "email5" , false) ,
                      new User("10" , "name5" , "phone5" , "email5" , false) 
              );
              table.setData(
                      users ,
                      user -> Arrays.asList(
                              user.id ,
                              user.name ,
                              user.id + "_" + user.name ,
                              user.email ,
                              user.phone ,
                              user.active
                      )
              );

              table.setMatcher((row , search) -> {
                     return row.values()
                             .stream()
                             .anyMatch(v
                                     -> v != null
                             && v.toString()
                                     .toLowerCase()
                                     .contains(search.toLowerCase())
                             );
              });

              table.setOnImport(null , (data) -> {
                     table.setData(
                             data ,
                             user -> Arrays.asList(
                                     user.id ,
                                     user.name ,
                                     user.id + "_" + user.name ,
                                     user.email ,
                                     user.phone ,
                                     user.active
                             )
                     );
              });
              table.setOnAdd(() -> {
                     CustomDialog<User> dialog = new CustomDialog<>(new User() , stage);
                     dialog.setMode(Mode.ADD);
                     dialog.field("name").setEditable(false);
//                     dialog.field("id").setColspan(1);
                     dialog.addField((ele , refresh) -> {
                            Label label = new Label("11111");
                            label.setCursor(Cursor.HAND);
                            label.setOnMouseReleased((e) -> {
                                   ele.email = "222";
                                   refresh.run();
                            });

                            return label;
                     }).setColspan(5);
                     dialog.showAndWait();
//                     System.out.println("Add");
              });
              table.enableExport(true);
              table.setOnShow(user -> {
                     System.out.println("Show " + user.name);
              });

              table.setOnEdit(user -> {
                     System.out.println("Edit " + user.name);
              });

              table.setOnDelete(user -> {
                     System.out.println("Delete " + user.name);
              });
//////////////////////////////////////////////////
              FlowPane center = new FlowPane();
              center.setHgap(15);
              center.setVgap(20);
              center.getChildren().addAll(
                      new SummaryCard(
                              "Images" ,
                              "437 files" ,
                              //                              "/resources/icons/image.png" ,
                              Icon.LOGOUT ,
                              "#ff6b6b"
                      ) ,
                      //                      plot ,
                      table
              );

              // Put sidebar on the left
              root.setTop(navbar);
              root.setLeft(sidebarView);
              root.setBottom(new FooterView().getView());
              CustomComboBox<User> comboBox = new CustomComboBox<>(users , users.get(0) , (u)
                      -> System.out.println("-> "+u) ,
                      (u) -> {
                             return u == null ? "null" : u.id+" "+u.email+" "+u.name;
                      }
              );
//              comboBox.setSearchable(true);
              root.setCenter(comboBox);

//              Helper.scheduleAtFixedRate(
//                      () -> {
//                             try {
//                                    Subscription data = SubscriptionManager.getInstance().loadSubscription();
//                                    long totalMinutes = data.timeLeft;
//                                    long totalHours = totalMinutes / 60;
//                                    long days = totalHours / 24;
//                                    long hours = totalHours % 24;
//                                    long minutes = totalMinutes % 60;
//
//                                    navbar.setUserData(
//                                            String.format("%s: %02d:%02d:%02d" , "Subscription Ends" , days , hours , minutes)
//                                    );
//                             } catch ( ConnectionException ex ) {
//                                    Logger.getLogger(EMAMFX.class.getName()).log(Level.SEVERE , null , ex);
//                             }
//                      } , 0 , 100);
              // Scene
//              Scene scene = new Scene(new SecurePage(root) , 1200 , 700);
              Scene scene = new Scene(root , 1200 , 700);

              // Stage
              stage.setTitle("Sidebar Test");
              stage.setScene(scene);
              stage.show();
       }


       public static void main(String[] args) throws ConnectionException {
//              String key = SubscriptionManager.getInstance().newSubscriptionKey(DeviceUtils.getDeviceId() , 300);
//              System.out.println(key);

              launch(args);
       }

}
