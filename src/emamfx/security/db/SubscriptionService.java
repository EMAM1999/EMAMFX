package emamfx.security.db;

import databasemanager.exceptions.ConnectionException;
import databasemanager.generic.GenericService;
import java.sql.Connection;

public class SubscriptionService extends GenericService<Subscription> {

       public SubscriptionService(Connection connection) throws ConnectionException {
              super(connection , Subscription.class);
       }


       public boolean existsNonce(String deviceId , String nonce) {
              return getByColumn("device_id" , deviceId)
                      .where("nonce=?" , nonce)
                      .count() > 0;
       }


       public Subscription getMostRecent() {
              return getAllActive()
                      .orderBy("id DESC")
                      .first();
       }

}
