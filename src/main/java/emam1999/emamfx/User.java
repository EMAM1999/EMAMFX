/*
 To change this license header, choose License Headers in Project Properties.
 To change this template file, choose Tools | Templates
 and open the template in the editor.
 */
package  emam1999.emamfx;

import java.time.LocalDate;
import java.time.LocalTime;

/**

 @author MOHAMMED
 */
public class User {
       String id;
       String name;
       String phone;
       String email;
       boolean active;
       LocalDate date;
       LocalTime time;



       public User(String id , String name , String phone , String email , boolean active) {
              this.id = id;
              this.name = name;
              this.phone = phone;
              this.email = email;
              this.active = active;
       }


       public User() {
       }
       
}
