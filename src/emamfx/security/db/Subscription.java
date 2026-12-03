/*
 To change this license header, choose License Headers in Project Properties.
 To change this template file, choose Tools | Templates
 and open the template in the editor.
 */
package emamfx.security.db;

import databasemanager.generic.BaseEntity;
import databasemanager.generic.annotations.DbField;
import databasemanager.generic.annotations.DbTable;
import emamfx.security.DeviceUtils;
import java.util.Date;

/**

 @author MOHAMMED
 */
@DbTable(name = "subscription")
public class Subscription extends BaseEntity {

       @DbField(columnName = "device_id" , nullable = false , defaultValue = DeviceUtils.GENERAL_DEVICE)
       public String deviceId;
       @DbField(columnName = "timestamp")
       public Long timestamp;
       @DbField(columnName = "time_left" , defaultValue = "1440")
       public Long timeLeft;


       public Subscription() {
              timestamp = new Date().getTime();
              timeLeft = (long) (24 * 60);
       }


       public Subscription(String deviceId  , Long timeLeft, Long timestamp) {
              this.deviceId = deviceId;
              this.timeLeft = timeLeft;
              this.timestamp = timestamp;
       }



       @Override
       public void autoCreateVariables() {
       }


       @Override
       public String getValidationErrors() {
              return null;
       }


       public boolean isExpired() {
              return timeLeft <= 0;
       }


       public void minusTime(int i) {
              timeLeft--;
       }

}
