//package  emam1999.emamfx.date_time_picker;
//
//import javafx.scene.Node;
//import javafx.scene.control.Label;
//import javafx.scene.control.Slider;
//import javafx.scene.control.skin.DatePickerSkin;
//import javafx.scene.layout.HBox;
//import javafx.scene.layout.Priority;
//import javafx.scene.layout.VBox;
//
//import java.time.LocalDateTime;
//
//public class DateTimePickerSkin extends DatePickerSkin {
//
//       private final DateTimePicker picker;
//
//
//       public DateTimePickerSkin(DateTimePicker picker) {
//              super(picker);
//              this.picker = picker;
//       }
//
//
//       @Override
//       public Node getPopupContent() {
//
//              Node calendar = super.getPopupContent();
//
//              Slider hours = new Slider(0 , 23 , 0);
//              hours.setMajorTickUnit(1);
//              hours.setMinorTickCount(0);
//              hours.setSnapToTicks(true);
//              hours.setShowTickLabels(true);
//
//              Slider minutes = new Slider(0 , 59 , 0);
//              minutes.setMajorTickUnit(5);
//              minutes.setMinorTickCount(4);
//              minutes.setSnapToTicks(true);
//              minutes.setShowTickLabels(true);
//
//              Label hourValue = new Label();
//              Label minuteValue = new Label();
//
//              hourValue.textProperty().bind(
//                      hours.valueProperty().asString("Hour: %.0f"));
//
//              minuteValue.textProperty().bind(
//                      minutes.valueProperty().asString("Minute: %.0f"));
//
//              updateSliders(hours , minutes);
//
//              picker.dateTimeValueProperty().addListener((obs , oldValue , newValue) -> {
//                     if ( newValue != null ) {
//                            hours.setValue(newValue.getHour());
//                            minutes.setValue(newValue.getMinute());
//                     }
//              });
//
//              hours.valueProperty().addListener((obs , oldValue , newValue) -> {
//
//                     LocalDateTime dt = picker.getDateTimeValue();
//
//                     if ( dt == null ) {
//                            return;
//                     }
//
//                     picker.setDateTimeValue(
//                             dt.withHour(newValue.intValue())
//                     );
//              });
//
//              minutes.valueProperty().addListener((obs , oldValue , newValue) -> {
//
//                     LocalDateTime dt = picker.getDateTimeValue();
//
//                     if ( dt == null ) {
//                            return;
//                     }
//
//                     picker.setDateTimeValue(
//                             dt.withMinute(newValue.intValue())
//                     );
//              });
//
//              VBox timePane = new VBox(
//                      10 ,
//                      new Label("Hours") ,
//                      hours ,
//                      hourValue ,
//                      new Label("Minutes") ,
//                      minutes ,
//                      minuteValue
//              );
//
//              timePane.getStyleClass().add("time-pane");
//
//              HBox.setHgrow(calendar , Priority.ALWAYS);
//
//              HBox root = new HBox(
//                      15 ,
//                      calendar ,
//                      timePane
//              );
//
//              root.getStyleClass().add("datetime-popup");
//
//              return root;
//       }
//
//
//       private void updateSliders(Slider hours , Slider minutes) {
//
//              LocalDateTime value = picker.getDateTimeValue();
//
//              if ( value == null ) {
//                     return;
//              }
//
//              hours.setValue(value.getHour());
//              minutes.setValue(value.getMinute());
//       }
//
//}
