/*
 To change this license header, choose License Headers in Project Properties.
 To change this template file, choose Tools | Templates
 and open the template in the editor.
 */
package  emam1999.emamfx.sidebar;

import  emam1999.emamfx.Icon;

/**

 @author MOHAMMED
 */
public class PageItem {

       private final String text;
       private final Icon icon;
       private final Runnable action;


       public PageItem(String text , Icon icon , Runnable action) {
              this.text = text;
              this.icon = icon;
              this.action = action;
       }


       public String getText() {
              return text;
       }


       public Icon getIcon() {
              return icon;
       }


       public Runnable getAction() {
              return action;
       }

}
