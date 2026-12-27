package emam1999.emamfx.date_time_picker;

import emam1999.emamfx.CustomComboBox;
import java.time.LocalTime;

public class TimePicker extends CustomComboBox<LocalTime> {

       private boolean is24Format;


       public TimePicker() {
              this(true);
       }


       public TimePicker(boolean is24) {
              setIs24Format(is24);
              for ( int i = 0 ; i < 24 ; i++ ) {
                     for ( int j = 0 ; j < 60 ; j += 15 ) {
                            getItems().add(LocalTime.of(i , j));
                     }
              }
       }


       public boolean is24Format() {
              return is24Format;
       }


       public final void setIs24Format(boolean is24) {
              this.is24Format = is24;
              if ( is24Format ) {
                     super.setFactory(
                             (time)
                             -> (time == null)
                                     ? ""
                                     : String.format("%02d : %02d" , time.getHour() , time.getMinute())
                     );
              } else {
                     super.setFactory(
                             (time) -> {
                                    if ( time == null ) {
                                           return "";
                                    }
                                    int hours = time.getHour();
                                    int minutes = time.getMinute();
                                    String A_P = (hours >= 0 && hours <= 11) ? "am" : "pm";
//                                     + " : " + time.getMinute() +;
                                    return String.format("%02d : %02d %S" , (hours + 11) % 12 + 1 , minutes , A_P);
                             }
                     );
              }
       }

}
