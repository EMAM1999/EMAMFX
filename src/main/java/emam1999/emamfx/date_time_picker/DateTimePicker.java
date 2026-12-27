package emam1999.emamfx.date_time_picker;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class DateTimePicker extends HBox {

//       public static final String DefaultFormat = "yyyy-MM-dd HH:mm";
//
//       private DateTimeFormatter formatter;
//       private ObjectProperty<LocalDateTime> dateTimeValue = new SimpleObjectProperty<>(LocalDateTime.now());
//       private ObjectProperty<String> format = new SimpleObjectProperty<String>() {
//              public void set(String newValue) {
//                     super.set(newValue);
//                     formatter = DateTimeFormatter.ofPattern(newValue);
//              }
//       };
       private final DatePicker datePicker;
       private final TimePicker timePicker;


       public DateTimePicker() {
              datePicker = new DatePicker();
              timePicker = new TimePicker(true);
              setSpacing(10);
              getChildren().addAll(
                      datePicker ,
                      timePicker
              );
       }


       public DatePicker getDatePicker() {
              return datePicker;
       }


       public TimePicker getTimePicker() {
              return timePicker;
       }


       public LocalDateTime getValue() {
              return getDate().atTime(getTime());
       }


       public LocalDate getDate() {
              return datePicker.getValue();
       }


       public LocalTime getTime() {
              return timePicker.getValue();
       }


       public void setValue(LocalDateTime dateTime) {
              setDate(dateTime.toLocalDate());
              setTime(dateTime.toLocalTime());
       }


       public void setDate(LocalDate date) {
              datePicker.setValue(date);
       }


       public void setTime(LocalTime time) {
              timePicker.setValue(time);
       }

}
