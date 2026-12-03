/*
 To change this license header, choose License Headers in Project Properties.
 To change this template file, choose Tools | Templates
 and open the template in the editor.
 */
package emamfx.security.db;

import databasemanager.exceptions.ConnectionException;
import databasemanager.generic.GenericService;
import java.sql.Connection;

/**

 @author MOHAMMED
 */
public class SubscriptionService extends GenericService<Subscription> {

       public SubscriptionService(Connection connection) throws ConnectionException {
              super(connection , Subscription.class);
       }


       public boolean isExist(Subscription s) {
              return getByColumn("device_id" , s.deviceId)
                      .where("timestamp=?" , s.timestamp)
                      .count() > 0;
       }

}
