/*
 To change this license header, choose License Headers in Project Properties.
 To change this template file, choose Tools | Templates
 and open the template in the editor.
 */
package emamfx.security;


import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**

 @author MOHAMMED
 */

public class DeviceUtils {

       public static final String GENERAL_DEVICE = "EMAM_1999";


       public DeviceUtils() {
       }


       public static String getDeviceId() {
              try {
                     List<String> macAddresses = new ArrayList<>();

                     for ( NetworkInterface ni : Collections.list(NetworkInterface.getNetworkInterfaces()) ) {
                            byte[] mac = ni.getHardwareAddress();
                            if ( mac != null && mac.length > 0 ) {
                                   StringBuilder macBuilder = new StringBuilder();
                                   for ( byte b : mac ) {
                                          macBuilder.append(String.format("%02X" , b));
                                   }
                                   macAddresses.add(macBuilder.toString());
                            }
                     }

                     // Sort alphabetically to ensure consistent order
                     Collections.sort(macAddresses);

                     // Join with a separator for clarity (optional but recommended)
                     return String.join("" , macAddresses);

              } catch ( SocketException var8 ) {
                     return GENERAL_DEVICE;
              }
       }

}
