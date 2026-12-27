/*
 To change this license header, choose License Headers in Project Properties.
 To change this template file, choose Tools | Templates
 and open the template in the editor.
 */
package emam1999.emamfx.dialog;

import emam1999.emamfx.CustomSpinner;
import emam1999.emamfx.date_time_picker.TimePicker;
//import emamfx.date_time_picker.DateTimePicker;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.lang.reflect.Field;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import javafx.scene.Node;
import java.util.function.Function;

/**

 @author MOHAMMED
 @param <T>
 */
public class CustomDialog<T> {

       // =====================================================
       // Fields
       // =====================================================
       private final T entity;

       private final Stage stage;

       private final VBox root;

       private final GridPane form;

       private final ScrollPane scrollPane;

       private final Label titleLabel;

       private final Button saveButton;

       private final Button cancelButton;

       private final Map<Field , Control> controls;
       private final Map<String , Control> nodes;

       private final Map<String , DialogFieldConfig<T>> fieldConfigs;

       private Function<T , Boolean> onSave;

       private Mode mode = Mode.ADD;
       private boolean editable = true;

       private final Map<BiFunction<T , Runnable , Node> , DialogFieldConfig<T>> customFields = new HashMap<>();

       // =====================================================
       // Constructor
       // =====================================================

       public CustomDialog(T item , Stage owner) {

              this.entity = item;

              this.controls = new HashMap<>();
              this.nodes = new HashMap<>();

              this.fieldConfigs = new HashMap<>();

              this.root = new VBox(20);

              this.form = new GridPane();

              this.scrollPane = new ScrollPane(form);

              this.titleLabel = new Label();

              this.saveButton = new Button();

              this.cancelButton = new Button("Cancel");

              this.stage = new Stage();

              stage.initOwner(owner);

              stage.initModality(Modality.APPLICATION_MODAL);

              stage.initStyle(StageStyle.UTILITY);

              stage.setResizable(false);

              initialize();
       }


       // =====================================================
       // Initialize
       // =====================================================
       private void initialize() {

              root.setPadding(new Insets(25));
              root.setAlignment(Pos.CENTER);
              root.setSpacing(20);

//              root.setStyle(
//                      "-fx-background-color: white;"
//              );
//              root.setPrefWidth(500);
//              root.setMinWidth(500);
//              root.setMaxWidth(500);
              // =================================================
              // Title
              // =================================================
              titleLabel.setStyle(
                      "-fx-font-size: 20px;"
                      + "-fx-font-weight: bold;"
              );

              // =================================================
              // Form
              // =================================================
              form.setHgap(15);
              form.setVgap(12);
              form.setPadding(new Insets(20));
              form.setStyle("-fx-background-color: transparent;");

              // =================================================
              // Scroll
              // =================================================
              scrollPane.setFitToWidth(true);
              scrollPane.setPadding(new Insets(15 , 10 , 30 , 10));
              scrollPane.setStyle("-fx-background-color: transparent;");

//              scrollPane.setPrefViewportHeight(50);
              // =================================================
              // Buttons
              // =================================================
              HBox actions = new HBox(10);

              actions.setAlignment(Pos.CENTER_RIGHT);

              actions.getChildren().addAll(
                      saveButton ,
                      cancelButton
              );

              // =================================================
              // Root
              // =================================================
              root.getChildren().addAll(
                      titleLabel ,
                      scrollPane ,
                      actions
              );

              // =================================================
              // Actions
              // =================================================
              cancelButton.setOnAction(e -> stage.close());
              cancelButton.setCancelButton(true);

              saveButton.setOnAction(e -> save());
              saveButton.setDefaultButton(true);

              // =================================================
              // Generate Fields
              // =================================================
//              generateFields();
//
//              updateMode();
              // =================================================
              // Scene
              // =================================================
              Scene scene = new Scene(root);

              stage.setScene(scene);

              stage.sizeToScene();
       }

       // =====================================================
       // Field Config
       // =====================================================

       public DialogFieldConfig<T> field(String fieldName) {
              DialogFieldConfig<T> config = fieldConfigs.get(fieldName);

              if ( config == null ) {
                     config = new DialogFieldConfig<>();
                     fieldConfigs.put(fieldName , config);
              }

              return config;
       }


       // =====================================================
       // Regenerate Form
       // =====================================================
       public void regenerate() {
              updateMode();
              generateFields();
              stage.sizeToScene();
       }


       public void refresh() {
              Field[] fields = entity.getClass().getDeclaredFields();

              for ( Field field : fields ) {
                     field.setAccessible(true);
                     Control control = controls.get(field);
                     try {
                            Object value = field.get(entity);
                            setControlValue(control , value);
                     } catch ( IllegalAccessException | IllegalArgumentException ex ) {
                            System.err.println(ex.getMessage());
                     }
              }
//              updateMode();
              stage.sizeToScene();
       }


       // =====================================================
       // Generate Fields
       // =====================================================
       private void generateFields() {

              form.getChildren().clear();
              controls.clear();
              nodes.clear();

              Field[] fields = entity.getClass().getDeclaredFields();

              int row = 0;
              for ( Field field : fields ) {
                     field.setAccessible(true);

                     // =============================================
                     // Skip ID
                     // =============================================
//                     if ( field.getName().equalsIgnoreCase("id") ) {
//                            continue;
//                     }
                     DialogFieldConfig<T> config = fieldConfigs.get(field.getName());

                     // =============================================
                     // Visibility
                     // =============================================
                     if ( config != null && !config.isVisible() ) {
                            continue;
                     }

                     // =============================================
                     // Label
                     // =============================================
                     String labelText;

                     if ( config != null && config.getLabel() != null ) {
                            labelText = config.getLabel();
                     } else {
                            labelText = beautify(field.getName());
                     }

                     Label label = new Label(labelText + ":");
                     label.setStyle("-fx-font-weight: bold;");
                     label.setMinWidth(80);
                     // =============================================
                     // Control
                     // =============================================
                     int rowspan = 1;
                     int colspan = 1;
                     Control control = createControl(field , config);

                     if ( config != null ) {
                            control.setPrefWidth(config.getWidth());
                            setEditable(control , config.isEditable());
//                            control.setDisable(!config.isEditable());

                            rowspan = config.getRowspan();
                            colspan = config.getColspan();
                     } else {
                            setEditable(control , true);
                     }

                     addChangeListener(control , newValue -> {
                            try {
                                   field.set(entity , newValue);
                                   if ( config != null && config.getOnAction() != null ) {
                                          if ( config.getOnAction().apply(control , this.entity) ) {
                                                 refresh();
                                          }
                                   }
                            } catch ( IllegalArgumentException | IllegalAccessException ex ) {
                            }
                     });
                     // =============================================
                     // Set Existing Value
                     // =============================================
                     try {

                            Object value = field.get(entity);
                            setControlValue(control , value);

                     } catch ( IllegalAccessException | IllegalArgumentException ex ) {
                            System.err.println(ex.getMessage());
//                            ex.printStackTrace();
                     }

                     controls.put(field , control);
                     nodes.put(field.getName() , control);

                     // =============================================
                     // Add to Form
                     // =============================================
                     form.add(label , 0 , row , colspan , 1);
                     form.add(control , 1 , row , colspan , rowspan);

                     row += rowspan;
              }

              // =====================================================
              // Extra Fields
              // =====================================================
              generateExtraFields();
       }


       public void generateExtraFields() {
              int row = 0;
              for ( Map.Entry<BiFunction<T , Runnable , Node> , DialogFieldConfig<T>> set : customFields.entrySet() ) {
//                     int col = 5;

                     BiFunction<T , Runnable , Node> function = set.getKey();
                     DialogFieldConfig<T> config = set.getValue();

                     // ADD Label
                     Label label = new Label();
                     if ( config != null && config.getLabel() != null ) {
                            label.setText(config.getLabel() + ":");
                            label.setStyle("-fx-font-weight: bold;");
                            label.setMinWidth(80);
                     }
                     // ADD node
                     Node node = function.apply(entity , () -> refresh());
                     setEditable(node , editable);

                     if ( node instanceof Region ) {
                            ((Region) node).setPrefWidth(config.getWidth());
                     } else if ( node instanceof Control ) {
                            ((Control) node).setPrefWidth(config.getWidth());
                     }
                     Region wrapper = new StackPane(node);
                     wrapper.setPrefWidth(config.getWidth());
//                            control.setDisable(!config.isEditable());

//                     refresh();
                     if ( node != null ) {
                            form.add(label , 5 , row , config.getColspan() , 1);
                            form.add(wrapper , 6 , row , config.getColspan() , config.getRowspan());
                            row += config.getRowspan();
                     }
              }
       }


       public static void addChangeListener(Node control , Consumer callback) {
              if ( control instanceof TextInputControl ) {
                     TextInputControl textField = (TextInputControl) control;
                     textField.textProperty().addListener((obs , oldVal , newVal) -> {
                            callback.accept(newVal);
                     });
              } else if ( control instanceof Spinner ) {
                     CustomSpinner<?> spinner = (CustomSpinner<?>) control;
                     spinner.valueProperty().addListener((obs , oldVal , newVal) -> {
                            callback.accept(newVal);
                     });
              } else if ( control instanceof ComboBox ) {
                     ComboBox<?> comboBox = (ComboBox<?>) control;
                     comboBox.valueProperty().addListener((obs , oldVal , newVal) -> {
                            callback.accept(newVal);
                     });
              } else if ( control instanceof CheckBox ) {
                     CheckBox checkBox = (CheckBox) control;
                     checkBox.selectedProperty().addListener((obs , oldVal , newVal) -> {
                            callback.accept(newVal);
                     });
              } else if ( control instanceof Slider ) {
                     Slider slider = (Slider) control;
                     slider.valueProperty().addListener((obs , oldVal , newVal) -> {
                            callback.accept(newVal);
                     });
              }
       }


//         control.setOnMouseReleased(
//                             (e) -> {
//                                    try {
//                                           reflectValueFromGuiToInstance(field);
//                                           if ( config != null && config.getOnAction() != null ) {
//                                                  if ( config.getOnAction().apply(control , this.entity) ) {
//                                                         refresh();
//                                                  }
//                                           }
//                                    } catch ( IllegalArgumentException | IllegalAccessException ex ) {
//                                    }
//                             }
//                     );
//                     control.setOnKeyReleased(
//                             (e) -> {
//                                    try {
//                                           reflectValueFromGuiToInstance(field);
//                                           if ( config != null && config.getOnAction() != null ) {
//                                                  if ( config.getOnAction().apply(control , this.entity) ) {
//                                                         refresh();
//                                                  }
//                                           }
//                                    } catch ( IllegalArgumentException | IllegalAccessException ex ) {
//                                    }
//                             }
//                     );
       // =====================================================
       // Create Control
       // =====================================================
       private Control createControl(
               Field field ,
               DialogFieldConfig<T> config
       ) {

              Class<?> type = field.getType();

              FieldType fieldType
                      = config != null
                              ? config.getType()
                              : FieldType.AUTO;

              // =================================================
              // TEXT AREA
              // =================================================
              if ( fieldType == FieldType.TEXT_AREA ) {

                     TextArea ta = new TextArea();

                     ta.setPrefRowCount(4);

                     ta.setWrapText(true);

                     return ta;
              }

              // =================================================
              // PASSWORD
              // =================================================
              if ( fieldType == FieldType.PASSWORD ) {

                     return new PasswordField();
              }

              // =================================================
              // STRING
              // =================================================
              if ( type == String.class ) {

                     return new TextField();
              }

              // =================================================
              // INTEGER
              // =================================================
              if ( type == int.class
                      || type == Integer.class ) {

                     CustomSpinner<Integer> spinner
                             = new CustomSpinner<>(
                                     Integer.MIN_VALUE ,
                                     Integer.MAX_VALUE ,
                                     0 , 1
                             );

                     spinner.setEditable(true);

                     return spinner;
              }

              // =================================================
              // DOUBLE
              // =================================================
              if ( type == double.class
                      || type == Double.class
                      || type == float.class
                      || type == Float.class ) {

                     CustomSpinner<Double> spinner
                             = new CustomSpinner<>(
                                     -999999999 ,
                                     999999999 ,
                                     0 ,
                                     0.1
                             );

                     spinner.setEditable(true);

                     return spinner;
              }

              // =================================================
              // BOOLEAN
              // =================================================
              if ( type == boolean.class
                      || type == Boolean.class ) {

                     return new CheckBox();
              }

              // =================================================
              // ENUM
              // =================================================
              if ( type.isEnum() ) {

                     ComboBox<Object> combo = new ComboBox<>();

                     combo.getItems().addAll(type.getEnumConstants());

                     return combo;
              }

              // =================================================
              // DATE & TIME
              // =================================================
//              if ( type == LocalDateTime.class ) {
//                     return new DateTimePicker();
//              }
              // =================================================
              // DATE
              // =================================================
              if ( type == LocalDate.class ) {
                     return new DatePicker();
              }
              // =================================================
              // TIME
              // =================================================
              if ( type == LocalTime.class ) {
                     return new TimePicker();
              }

              // =================================================
              // FALLBACK
              // =================================================
              return new TextField();
       }


       // =====================================================
       // Set Control Value
       // =====================================================
       private void setControlValue(
               Control control ,
               Object value
       ) {

              if ( value == null ) {
                     return;
              }

              // =================================================
              // TextField
              // =================================================
              if ( control instanceof TextField ) {

                     TextField tf = (TextField) control;

                     tf.setText(value.toString());
              } // =================================================
              // TextArea
              // =================================================
              else if ( control instanceof TextArea ) {

                     TextArea ta = (TextArea) control;

                     ta.setText(value.toString());
              } // =================================================
              // Spinner
              // =================================================
              else if ( control instanceof Spinner ) {

                     CustomSpinner spinner = (CustomSpinner) control;

                     spinner.setValue((Number) value);
              } // =================================================
              // CheckBox
              // =================================================
              else if ( control instanceof CheckBox ) {

                     CheckBox cb = (CheckBox) control;

                     cb.setSelected((Boolean) value);
              } // =================================================
              // ComboBox
              // =================================================
              else if ( control instanceof ComboBox ) {

                     ComboBox combo = (ComboBox) control;

                     combo.setValue(value);
              } // =================================================
              // DateTimePicker
              // =================================================
              //              else if ( control instanceof DateTimePicker ) {
              //                     DateTimePicker dp = (DateTimePicker) control;
              //                     dp.setDateTimeValue((LocalDateTime) value);
              //              } // =================================================
              // DatePicker
              // =================================================
              else if ( control instanceof DatePicker ) {
                     DatePicker dp = (DatePicker) control;
                     dp.setValue((LocalDate) value);
              } // =================================================
              // TimePicker
              // =================================================
              else if ( control instanceof TimePicker ) {
                     TimePicker dp = (TimePicker) control;
                     dp.setValue((LocalTime) value);
              }
       }

// =====================================================
// Get Control Value
// =====================================================

       private Object getControlValue(
               Control control
       ) {

              // =================================================
              // TextField
              // =================================================
              if ( control instanceof TextField ) {

                     TextField tf = (TextField) control;

                     return tf.getText();
              }

              // =================================================
              // TextArea
              // =================================================
              if ( control instanceof TextArea ) {

                     TextArea ta = (TextArea) control;

                     return ta.getText();
              }

              // =================================================
              // Spinner
              // =================================================
              if ( control instanceof Spinner ) {

                     CustomSpinner spinner = (CustomSpinner) control;

                     return spinner.getValue();
              }

              // =================================================
              // CheckBox
              // =================================================
              if ( control instanceof CheckBox ) {

                     CheckBox cb = (CheckBox) control;

                     return cb.isSelected();
              }

              // =================================================
              // ComboBox
              // =================================================
              if ( control instanceof ComboBox ) {

                     ComboBox combo = (ComboBox) control;

                     return combo.getValue();
              }

              // =================================================
              // DatePicker
              // =================================================
//              if ( control instanceof DateTimePicker ) {
//                     DateTimePicker dp = (DateTimePicker) control;
//                     return dp.getValue();
//              }
              if ( control instanceof DatePicker ) {

                     DatePicker dp = (DatePicker) control;

                     return dp.getValue();
              }
              if ( control instanceof TimePicker ) {
                     TimePicker dp = (TimePicker) control;
                     return dp.getValue();
              }

              return null;
       }


       // =====================================================
       // Save
       // =====================================================
       private void reflectValueFromGuiToInstance() throws IllegalArgumentException , IllegalAccessException {
              for ( Field field : controls.keySet() ) {
                     reflectValueFromGuiToInstance(field);
              }
       }


       private void reflectValueFromGuiToInstance(Field field) throws IllegalArgumentException , IllegalAccessException {
              Control control = controls.get(field);
              Object value = getControlValue(control);
              field.set(entity , value);
       }


       private void save() {
              try {

                     reflectValueFromGuiToInstance();

                     boolean close = false;
                     if ( onSave != null ) {
                            close = onSave.apply(entity);
                     }
                     if ( close ) {
                            stage.close();
                     }

              } catch ( IllegalAccessException | IllegalArgumentException ex ) {
                     System.err.println(ex.getMessage());
              }
       }


       // =====================================================
       // Mode
       // =====================================================
       public void setMode(Mode mode) {
              this.mode = mode;
              updateMode();
       }


       private void updateMode() {
              String className = entity.getClass().getSimpleName();

              switch ( mode ) {
                     // =============================================
                     // ADD
                     // =============================================
                     case ADD:
                            titleLabel.setText("Add New " + className);
                            saveButton.setText("Add");
                            saveButton.setVisible(true);
                            setEditable(true);
                            break;
                     // =============================================
                     // EDIT
                     // =============================================
                     case EDIT:
                            titleLabel.setText("Edit " + className);
                            saveButton.setText("Save");
                            saveButton.setVisible(true);
                            setEditable(true);
                            break;
                     // =============================================
                     // SHOW
                     // =============================================
                     case SHOW:
                            titleLabel.setText("Show " + className + " Details");
                            saveButton.setVisible(false);
                            setEditable(false);
                            break;
              }
       }


       // =====================================================
       // Editable
       // =====================================================
       private void setEditable(boolean editable) {
              this.editable = editable;
              controls.values().forEach(control -> {
                     setEditable(control , editable);
              });
       }


       private void setEditable(Node control , boolean editable) {
              boolean edit = editable && this.editable && this.mode != Mode.SHOW;
              if ( control instanceof TextInputControl ) {
                     ((TextInputControl) control).setEditable(edit);
              }
              control.setMouseTransparent(!edit);
              control.setFocusTraversable(edit);
//              control.setDisable(!editable);
       }


       // =====================================================
       // Public
       // =====================================================
       public DialogFieldConfig<T> addField(BiFunction<T , Runnable , Node> fieldFactory) {
              DialogFieldConfig<T> dialog = new DialogFieldConfig<>();
              customFields.put(fieldFactory , dialog);
              return dialog;
       }


       public void setOnSave(Function<T , Boolean> onSave) {
              this.onSave = onSave;
       }


       public void show() {
              regenerate();
              stage.show();
       }


       public void showAndWait() {
              regenerate();
              stage.showAndWait();
       }


       public Stage getStage() {
              return stage;
       }


       public T getEntity() {
              return entity;
       }


       // =====================================================
       // Helpers
       // =====================================================
       private String beautify(String text) {
              String result = text.replaceAll("([A-Z])" , " $1");

              return result.substring(0 , 1)
                      .toUpperCase()
                      + result.substring(1);
       }

}
