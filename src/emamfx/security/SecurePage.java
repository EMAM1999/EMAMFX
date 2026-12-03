/*
 To change this license header, choose License Headers in Project Properties.
 To change this template file, choose Tools | Templates
 and open the template in the editor.
 */
package emamfx.security;

import databasemanager.exceptions.ConnectionException;
import emamfx.security.db.Subscription;
import java.util.Date;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.Timer;
import java.util.TimerTask;

/**

 @author MOHAMMED
 */
public class SecurePage extends StackPane {

       private final Node content;

       private final VBox secureOverlay = new VBox(20);

       private final PasswordField keyField
               = new PasswordField();

       private final Label errorLabel
               = new Label();

       private final Timer timer = new Timer(true);


       public SecurePage(Node content) throws ConnectionException {
              this.content = content;
              initialize();
              startBackgroundValidation();
       }

       // =====================================================
       // Initialization
       // =====================================================

       private void initialize() throws ConnectionException {

              getChildren().add(content);

              secureOverlay.setAlignment(Pos.CENTER);

              secureOverlay.setStyle(
                      "-fx-background-color: #123f;"
                      + "-fx-padding: 50;"
              );

              Label lock = new Label("🔒");
              lock.setStyle(
                      "-fx-font-size: 80px;"
                      + "-fx-text-fill: #aaa;"
                      + "-fx-font-weight: bold;"
              );

              Label title = new Label("Your subscription is over");

              title.setStyle(
                      "-fx-font-size: 26px;"
                      + "-fx-text-fill: white;"
                      + "-fx-font-weight: bold;"
              );

              keyField.setPromptText("Enter new subscription key");
              keyField.setMaxWidth(300);

              Button activateButton = new Button("Activate");
              activateButton.setOnAction(e -> {
                     try {
                            activate();
                     } catch ( ConnectionException ex ) {
                     }
              });

              errorLabel.setStyle("-fx-text-fill: red;");

              secureOverlay.getChildren().addAll(
                      lock ,
                      title ,
                      keyField ,
                      activateButton ,
                      errorLabel
              );

              validateSubscription();
       }

       // =====================================================
       // Activation
       // =====================================================

       private void activate() throws ConnectionException {
              try {

                     String encrypted = keyField.getText();
                     keyField.clear();
                     String decrypted
                             = CryptoUtils.decrypt(encrypted);

                     String[] parts = decrypted.split("\\|");

                     String deviceId = parts[0];
                     System.out.println("decrypted");
                     System.out.println(decrypted);
                     System.out.println("==========");
                     Long minutes = null;
                     try {
                            minutes = Long.parseLong(parts[1]);
                     } catch ( NumberFormatException e ) {
                     }
                     long timestamp = Long.parseLong(parts[2]);

                     String currentDevice = DeviceUtils.getDeviceId();
                     if ( !(deviceId.equals(DeviceUtils.GENERAL_DEVICE)
                             || deviceId.equals(currentDevice)) ) {
                            errorLabel.setText("Invalid device subscription");
                            return;
                     }
                     // Check if the subscription exists in database
                     Subscription subscription = new Subscription(deviceId , minutes , timestamp);
                     if ( SubscriptionManager.getInstance().subscriptionService.isExist(subscription) ) {
                            errorLabel.setText("Invalid old subscription");
                            return;
                     }
                     long lifeTime = deviceId.equals(DeviceUtils.GENERAL_DEVICE) ? 43200 : 60;
                     // Check if the subscription is expired (life-time = 1 hour)
                     if ( (new Date().getTime() - timestamp) / 1000 > (lifeTime * 60) ) {
                            errorLabel.setText("Invalid expired subscription");
                            return;
                     }

                     SubscriptionManager.getInstance().saveSubscription(subscription);

                     validateSubscription();

              } catch ( NumberFormatException ex ) {
                     errorLabel.setText("Invalid subscription key");
              }
       }


       // =====================================================
       // Validation
       // =====================================================
       private Subscription validateSubscription() throws ConnectionException {
              Subscription data
                      = SubscriptionManager.getInstance().loadSubscription();

              boolean valid = false;

              if ( data != null ) {
                     valid = !data.isExpired()
                             && (data.deviceId.equals(
                                     DeviceUtils.getDeviceId()
                             ) || data.deviceId.equals(
                             DeviceUtils.GENERAL_DEVICE
                     ));
              }

              if ( valid ) {
                     getChildren().remove(secureOverlay);
              } else {
                     showSecureOverlay();
              }
              return valid ? data : null;
       }


       // =====================================================
       // Background Monitoring
       // =====================================================
       private void startBackgroundValidation() {
              timer.scheduleAtFixedRate(
                      new TimerTask() {
                     @Override
                     public void run() {

                            Platform.runLater(() -> {
                                   try {
                                          Subscription data = validateSubscription();

                                          if ( data == null ) {
                                                 return;
                                          }
                                          data.minusTime(1);
                                          SubscriptionManager.getInstance().saveSubscription(data);

                                   } catch ( ConnectionException ex ) {
                                   }
                            }
                            );
                     }
              } ,
                      0 ,
                      60000
              );
       }


       private void showSecureOverlay() {
              if ( !getChildren().contains(secureOverlay) ) {
                     getChildren().add(secureOverlay);
              }
       }


       public static Subscription getSubscription() throws ConnectionException {
              return SubscriptionManager.getInstance().loadSubscription();
       }

}
