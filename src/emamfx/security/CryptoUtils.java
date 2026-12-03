/*
 To change this license header, choose License Headers in Project Properties.
 To change this template file, choose Tools | Templates
 and open the template in the editor.
 */
package emamfx.security;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**

 @author MOHAMMED
 */
public class CryptoUtils {

       private static String encryptLoop(String text , int times) {
              String str = text;
              for ( int i = 0 ; i < times ; i++ ) {
                     str = Base64.getEncoder().encodeToString(str.getBytes(StandardCharsets.UTF_8));
              }
              return str;
       }


       public static String encrypt(String text) {
              int times = (int) (Math.random() * 3 + 1);
              return times + encryptLoop(text , times);
       }


       private static String decryptLoop(String encrypted , int times) {
              String str = encrypted;
              for ( int i = 0 ; i < times ; i++ ) {
                     str = new String(
                             Base64.getDecoder().decode(str) ,
                             StandardCharsets.UTF_8
                     );
              }
              return str;
       }


       public static String decrypt(String encrypted) {
              int times = encrypted.charAt(0) - '0';
              encrypted = encrypted.substring(1);
              return decryptLoop(encrypted , times);
       }

}
