/*
 To change this license header, choose License Headers in Project Properties.
 To change this template file, choose Tools | Templates
 and open the template in the editor.
 */
package emamfx.security;

import databasemanager.DatabaseConnection;
import databasemanager.exceptions.ConnectionException;
import databasemanager.generic.TableManager;
import emamfx.security.db.Subscription;
import emamfx.security.db.SubscriptionService;
import java.io.File;
import java.io.IOException;
import java.util.Date;

/**

 @author MOHAMMED
 */
public class SubscriptionManager {

       public final DatabaseConnection subDBConnection;
       public final SubscriptionService subscriptionService;
       private static SubscriptionManager instance;


       static {

       }


       public static SubscriptionManager getInstance() throws ConnectionException {
              return getInstance("C:\\Windows\\System32\\.shop\\subscription.db");
       }


       public static SubscriptionManager getInstance(String databasePath) throws ConnectionException {
              if ( instance == null ) {
                     instance = new SubscriptionManager(databasePath);
              }
              return instance;
       }


       private SubscriptionManager(String databasePath) throws ConnectionException {
              boolean isNew = ensureFileExists(new File(databasePath));

              subDBConnection = new DatabaseConnection(databasePath);
              subDBConnection.startConnection();
              subscriptionService = new SubscriptionService(subDBConnection.getConnection());

              if ( isNew ) {
                     new TableManager(subDBConnection.getConnection())
                             .createTableForEntity(Subscription.class);
              }
       }


       public static String newSubscriptionKey() {
              return newSubscriptionKey(DeviceUtils.GENERAL_DEVICE);
       }


       public static String newSubscriptionKey(long expirationTime) {
              return newSubscriptionKey(DeviceUtils.GENERAL_DEVICE , expirationTime);
       }


       public static String newSubscriptionKey(String deviceId) {
              String raw = deviceId + "||" + new Date().getTime();
              return CryptoUtils.encrypt(raw);
       }


       public static String newSubscriptionKey(String deviceId , long expirationTime) {
              String raw = deviceId + "|" + expirationTime + "|" + new Date().getTime();
              return CryptoUtils.encrypt(raw);
       }


       public Subscription loadSubscription() {
              Subscription subscription = subscriptionService.getAllActive().first();
              if ( subscription == null ) {
                     return null;
              }
              return subscription;
       }


       public void saveSubscription(Subscription data) {
              if ( data.timeLeft == null ) {
                     subscriptionService.save(data);
              } else if ( data.timeLeft <= 0 ) {
                     clearSubscription(data);
              } else {
                     subscriptionService.save(data);
              }
       }


       public boolean clearSubscription(Subscription data) {
              return subscriptionService.delete(data.id);
       }


       private boolean ensureFileExists(File file) {
              if ( file.exists() ) {
                     return false; // File already existed
              }

              // Create parent directories if needed
              File parentDir = file.getParentFile();
              if ( parentDir != null && !parentDir.exists() ) {
                     parentDir.mkdirs();
              }

              // Create the file
              try {
                     return file.createNewFile(); // Returns true if file was created
              } catch ( IOException e ) {
                     return false;
              }
       }

}
