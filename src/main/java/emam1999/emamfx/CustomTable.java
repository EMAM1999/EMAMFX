/*
 To change this license header, choose License Headers in Project Properties.
 To change this template file, choose Tools | Templates
 and open the template in the editor.
 */
package emam1999.emamfx;

import emam1999.emamfx.utils.AlertUtil;
//import utils.CSVUtil;
import java.io.File;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;

import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.*;

import javafx.stage.FileChooser;
import javafx.stage.FileChooser.ExtensionFilter;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.io.BufferedReader;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.util.stream.Collectors;

/**

 @author MOHAMMED
 */
public class CustomTable<T> extends VBox {

       private final Map<Icon , Consumer<T>> extraActions = new HashMap<>();

//       private boolean addEnabled = false;
//       private boolean exportEnabled = false;
       private boolean showEnabled = false;
       private boolean editEnabled = false;
       private boolean deleteEnabled = false;

       // =========================================================
       // UI
       // =========================================================
       private final Label titleLabel = new Label("");

       private final TextField searchField = new TextField("");

       private final Button addButton = new Button("Add" , Helper.createIcon(Icon.ADD , 18 , 18));
       private final Button exportButton = new Button("Export" , Helper.createIcon(Icon.EXPORT_CSV , 18 , 18));
       private final Button importButton = new Button("Import" , Helper.createIcon(Icon.UPLOAD , 18 , 18));

       private final Button prevButton = new Button("Previous");
       private final Button nextButton = new Button("Next");

       private final Label pageLabel = new Label("1 / 1");

       private TableColumn<Map<String , Object> , Void> actionsColumn;
       private final ComboBox<Integer> pageSizeCombo
               = new ComboBox<>();

       // =========================================================
       // Content containers
       // =========================================================
       private final HBox topBar = new HBox(10);
       private final TableView<Map<String , Object>> table
               = new TableView<>();
       private final HBox pagination = new HBox(10);

       // =========================================================
       // Data
       // =========================================================
       private final ObservableList<Map<String , Object>> masterData
               = FXCollections.observableArrayList();

       private final ObservableList<Map<String , Object>> filteredData
               = FXCollections.observableArrayList();

       private final List<String> headers = new ArrayList<>();

       private Class<T> entityClass;
       private Function<String[] , T> csvRowMapper;

       // =========================================================
       // Config
       // =========================================================
       private int currentPage = 1;
       private int pageSize = 10;

       // =========================================================
       // Callbacks
       // =========================================================
       private Consumer<List<T>> onImport;
       private Runnable onAdd;

       private Consumer<T> onEdit;
       private Consumer<T> onDelete;
       private Consumer<T> onShow;

       private Consumer<List<Map<String , Object>>> onChange;

       // =========================================================
       // Matcher
       // =========================================================
       private BiFunction<Map<String , Object> , String , Boolean> matcher;


       // =========================================================
       // Constructors
       // =========================================================
       public CustomTable() {
              this(null);
       }


       public CustomTable(Class<T> entityClass) {
              this.entityClass = entityClass;
              initialize();
       }


       // =========================================================
       // Initialization
       // =========================================================
       private void initialize() {
              titleLabel.setFont(new Font("System" , 18));

              addButton.setVisible(false);
              addButton.setManaged(false);

              importButton.setVisible(false);
              importButton.setManaged(false);

              exportButton.setVisible(false);
              exportButton.setManaged(false);

              setSpacing(15);
              setPadding(new Insets(20));

              searchField.setPromptText("Search...");

              // =====================================================
              // Top bar
              // =====================================================
              Region spacer1 = new Region();
              Region spacer2 = new Region();

              HBox.setHgrow(spacer1 , Priority.ALWAYS);
              HBox.setHgrow(spacer2 , Priority.ALWAYS);

              topBar.setAlignment(Pos.CENTER_LEFT);

              topBar.getChildren().addAll(
                      searchField ,
                      spacer1 ,
                      titleLabel ,
                      spacer2 ,
                      importButton ,
                      exportButton ,
                      addButton
              );

              // =====================================================
              // Pagination
              // =====================================================
              pagination.setAlignment(Pos.CENTER);

              Label pageSizeLabel = new Label("Page Size:");

              pagination.getChildren().addAll(
                      pageSizeLabel ,
                      pageSizeCombo ,
                      prevButton ,
                      pageLabel ,
                      nextButton
              );

              pageSizeCombo.setItems(
                      FXCollections.observableArrayList(
                              5 , 10 , 20 , 50 , 100
                      )
              );
              pageSizeCombo.setPrefWidth(90);

              pageSizeCombo.valueProperty().addListener(
                      (obs , oldV , newV) -> {
                             if ( newV != null ) {
                                    currentPage = 1;
                                    setPageSize(newV);
                             }
                      }
              );

              // =====================================================
              // Table
              // =====================================================
              VBox.setVgrow(table , Priority.ALWAYS);
              HBox.setHgrow(table , Priority.ALWAYS);

              table.setFixedCellSize(35);
              setPageSize(pageSize);

              table.setColumnResizePolicy(
                      TableView.CONSTRAINED_RESIZE_POLICY
              );

              setMatcher((row , search) -> {
                     return row.values()
                             .stream()
                             .anyMatch(
                                     v
                                     -> v != null
                                     && v.toString()
                                             .toLowerCase()
                                             .contains(search.toLowerCase())
                             );
              });

              // =====================================================
              // Actions
              // =====================================================
              searchField.textProperty().addListener((obs , oldV , newV) -> {
                     applySearch();
              });

              prevButton.setOnAction(e -> {
                     if ( currentPage > 1 ) {
                            currentPage--;
                            refresh();
                     }
              });

              nextButton.setOnAction(e -> {
                     int totalPages = getTotalPages();

                     if ( currentPage < totalPages ) {
                            currentPage++;
                            refresh();
                     }
              });

              addButton.setOnAction(e -> {
                     if ( onAdd != null ) {
                            onAdd.run();
                     }
              });

              importButton.setOnAction(e -> importFile());
              exportButton.setOnAction(e -> exportCSV());

              // =====================================================
              // Root
              // =====================================================
              getChildren().addAll(
                      topBar ,
                      table ,
                      pagination
              );
       }


       // =========================================================
       // Headers
       // =========================================================
       public void setTitle(String title) {
              this.titleLabel.setText(title);
       }


       // =========================================================
       // Headers
       // =========================================================
       public void setHeaders(String... headers) {

              this.headers.clear();

              this.headers.addAll(Arrays.asList(headers));

              table.getColumns().clear();

              for ( String header : headers ) {

                     TableColumn<Map<String , Object> , Object> column
                             = new TableColumn<>(header);

                     column.setCellValueFactory(cell
                             -> new SimpleObjectProperty<>(
                                     cell.getValue().get(header)
                             )
                     );

                     table.getColumns().add(column);
              }

              addActionsColumn();
       }


       // =========================================================
       // Data
       // =========================================================
       public void setData(
               List<T> data ,
               Function<T , List<Object>> mapper
       ) {

              masterData.clear();

              for ( T item : data ) {

                     List<Object> values = mapper.apply(item);

                     Map<String , Object> row = new LinkedHashMap<>();

                     for ( int i = 0 ; i < headers.size() ; i++ ) {

                            Object value = null;

                            if ( i < values.size() ) {
                                   value = values.get(i);
                            }

                            row.put(headers.get(i) , value);
                     }

                     row.put("__object__" , item);

                     masterData.add(row);
              }

              applySearch();
       }


       // =========================================================
       // Search
       // =========================================================
       public void setMatcher(
               BiFunction<Map<String , Object> , String , Boolean> matcher
       ) {
              this.matcher = (row , search) -> {
                     if ( search == null || search.isEmpty() ) {
                            return true;
                     }
                     Map<String , Object> copy = new HashMap<>(row);
                     copy.remove("__object__");
                     return matcher.apply(copy , search);
              };

       }


       private void applySearch() {

              final String search = searchField.getText().toLowerCase();

//              if ( search == null ) {
//                     search = "";
//              }
              filteredData.clear();

              for ( Map<String , Object> row : masterData ) {

                     boolean matches;

                     if ( matcher != null ) {

                            matches = matcher.apply(row , search);

                     } else {

                            matches = row.values()
                                    .stream()
                                    .anyMatch(v
                                            -> v != null
                                    && v.toString()
                                            .toLowerCase()
                                            .contains(search)
                                    );
                     }

                     if ( matches ) {
                            filteredData.add(row);
                     }
              }

              currentPage = 1;

              refresh();
       }

       // =========================================================
       // Pagination
       // =========================================================

       private void refresh() {
              int start = (currentPage - 1) * pageSize;

              int end = Math.min(
                      start + pageSize ,
                      filteredData.size()
              );

              if ( start >= filteredData.size() ) {

                     start = 0;
                     currentPage = 1;

                     end = Math.min(pageSize , filteredData.size());
              }

              table.setItems(
                      FXCollections.observableArrayList(
                              filteredData.subList(start , end)
                      )
              );

              pageLabel.setText(
                      currentPage
                      + " / "
                      + getTotalPages()
              );

              if ( onChange != null ) {
                     onChange.accept(filteredData);
              }
       }


       private int getTotalPages() {

              return Math.max(
                      1 ,
                      (int) Math.ceil(
                              filteredData.size()
                              / (double) pageSize
                      )
              );
       }


       public void setPageSize(int pageSize) {
              this.pageSize = pageSize;
              table.setPrefHeight(
                      45 + Math.min(10 , pageSize) * table.getFixedCellSize()
              );
              pageSizeCombo.setValue(pageSize);

              refresh();
       }

       // =========================================================
       // Actions Column
       // =========================================================

       private void addActionsColumn() {
              actionsColumn = new TableColumn<>("Actions");

              actionsColumn.setCellFactory(param -> new TableCell<Map<String , Object> , Void>() {

                     private final Label showBtn = new Label(" " , Helper.createIcon(Icon.EYE , 18 , 18));
                     private final Label editBtn = new Label(" " , Helper.createIcon(Icon.EDIT , 18 , 18));
                     private final Label deleteBtn = new Label(" " , Helper.createIcon(Icon.DELETE , 18 , 18));

                     private final HBox box = new HBox(
                             5 ,
                             showBtn ,
                             editBtn ,
                             deleteBtn
                     );


                     {
                            box.setAlignment(Pos.CENTER);

                            showBtn.setCursor(Cursor.HAND);
                            showBtn.setOnMouseReleased(e -> {
                                   T item = getItemObject();

                                   if ( onShow != null && item != null ) {
                                          onShow.accept(item);
                                   }
                            });

                            editBtn.setCursor(Cursor.HAND);
                            editBtn.setOnMouseReleased(e -> {
                                   T item = getItemObject();

                                   if ( onEdit != null && item != null ) {
                                          onEdit.accept(item);
                                   }
                            });

                            deleteBtn.setCursor(Cursor.HAND);
                            deleteBtn.setOnMouseReleased(e -> {
                                   T item = getItemObject();

                                   if ( onDelete != null && item != null ) {
                                          onDelete.accept(item);
                                          refresh();
                                   }
                            });

                            extraActions
                                    .entrySet()
                                    .stream()
                                    .map((extra) -> {
                                           Label label = new Label(" " , Helper.createIcon(extra.getKey() , 18 , 18));
                                           Consumer<T> onAction = extra.getValue();
                                           label.setCursor(Cursor.HAND);
                                           label.setOnMouseReleased(e -> {
                                                  T item = getItemObject();

                                                  if ( onAction != null && item != null ) {
                                                         onAction.accept(item);
                                                         refresh();
                                                  }
                                           });
                                           return label;
                                    })
                                    .forEachOrdered((label) -> {
                                           box.getChildren().add(label);
                                    });

                     }


                     private T getItemObject() {

                            Map<String , Object> row = getTableView().getItems().get(getIndex());

                            return (T) row.get("__object__");
                     }


                     @Override
                     protected void updateItem(Void item , boolean empty) {
                            super.updateItem(item , empty);
                            if ( empty ) {
                                   setGraphic(null);
                            } else {
                                   showBtn.setVisible(showEnabled);
                                   showBtn.setManaged(showEnabled);

                                   editBtn.setVisible(editEnabled);
                                   editBtn.setManaged(editEnabled);

                                   deleteBtn.setVisible(deleteEnabled);
                                   deleteBtn.setManaged(deleteEnabled);

                                   if ( !showEnabled && !editEnabled && !deleteEnabled ) {
                                          setGraphic(null);
                                   } else {
                                          setGraphic(box);
                                   }
                            }
                     }
              });

//              actionsColumn.setPrefWidth(220);
//              actions.visibleProperty().bind(
//                      actions.widthProperty().greaterThan(0)
//              );
              actionsColumn.setVisible(
                      showEnabled
                      || editEnabled
                      || deleteEnabled
                      || extraActions.size() > 0
              );

              table.getColumns().add(actionsColumn);

       }

       // =========================================================
       // CRUD Actions
       // =========================================================

       public void setOnAdd(Runnable onAdd) {
              this.onAdd = onAdd;
//              addEnabled = true;
              addButton.setVisible(true);
              addButton.setManaged(true);
       }


       public void setOnShow(Consumer<T> onShow) {
              this.onShow = onShow;
              showEnabled = onShow != null;
              if ( actionsColumn != null ) {
                     actionsColumn.setVisible(true);
              }
              refresh();
       }


       public void setOnEdit(Consumer<T> onEdit) {
              this.onEdit = onEdit;
              editEnabled = onEdit != null;
              if ( actionsColumn != null ) {
                     actionsColumn.setVisible(true);
              }

              refresh();
       }


       public void setOnDelete(Consumer<T> onDelete) {
              this.onDelete = onDelete;
              deleteEnabled = onDelete != null;
              if ( actionsColumn != null ) {
                     actionsColumn.setVisible(true);
              }

              refresh();
       }


       /**
        Sets a callback for when a user double-clicks a row in the table

        @param onDoubleClick consumer that receives the selected item
        */
       public void setOnDoubleClick(Consumer<T> onDoubleClick) {
              table.setOnMouseClicked(event -> {
                     if ( event.getClickCount() == 2 ) { // Double click
                            T item = getSelected();
                            if ( item != null && onDoubleClick != null ) {
                                   onDoubleClick.accept(item);
                            }
                     }
              });
       }


       /**
        Sets a callback for when a user selects a row in the table

        @param onSelect consumer that receives the selected item
        */
       public void setOnSelect(Consumer<T> onSelect) {
              table.setOnMouseClicked(event -> {
                     if ( 1 == event.getClickCount() ) { // Singleclick
                            T item = getSelected();
                            if ( item != null && onSelect != null ) {
                                   onSelect.accept(item);
                            }
                     }
              });
       }


       public T getSelected() {
              Map<String , Object> selectedRow = table.getSelectionModel().getSelectedItem();
              if ( selectedRow != null ) {
                     T item = (T) selectedRow.get("__object__");
                     return item;
              }
              return null;
       }


       public void setOnChange(Consumer< List<Map<String , Object>>> onChange) {
              this.onChange = onChange;
              refresh();
       }


       public void setOnImport(Function<String[] , T> mapper , Consumer< List<T>> onImport) {
              this.csvRowMapper = mapper;
              this.onImport = onImport;
              importButton.setVisible(true);
              importButton.setManaged(true);

              // Add tooltip with column information
              if ( entityClass != null || csvRowMapper != null ) {
                     Tooltip tooltip = new Tooltip(generateImportTooltipText());
                     tooltip.setWrapText(true);
                     tooltip.setMaxWidth(450);
                     importButton.setTooltip(tooltip);
              } else {
                     Tooltip tooltip = new Tooltip("Import CSV file\n\nNote: Set entity class or custom mapper for automatic parsing");
                     tooltip.setWrapText(true);
                     tooltip.setMaxWidth(400);
                     importButton.setTooltip(tooltip);
              }
       }


       public void addAction(Icon icon , Consumer<T> onAction) {
              extraActions.put(icon , onAction);
       }


       // =========================================================
       // UI visibility
       // =========================================================
       public void enableSearch(boolean enable) {
              searchField.setVisible(enable);
              searchField.setManaged(enable);
       }


       public void enableTopBar(boolean enable) {
              topBar.setVisible(enable);
              if ( enable ) {
                     if ( !getChildren().contains(topBar) ) {
                            getChildren().add(0 , topBar);
                     }
              } else {
                     if ( getChildren().contains(topBar) ) {
                            getChildren().remove(topBar);
                     }
              }
       }


       public void enableExport(boolean enable) {
              exportButton.setVisible(enable);
              exportButton.setManaged(enable);
       }


       // =========================================================
       // Utilities
       // =========================================================
       public T getSelectedItem() {

              Map<String , Object> row
                      = table.getSelectionModel().getSelectedItem();

              if ( row == null ) {
                     return null;
              }

              return (T) row.get("__object__");
       }


       public void clear() {

              masterData.clear();
              filteredData.clear();

              refresh();
       }


       public TableView<Map<String , Object>> getTable() {
              return table;
       }


       // =========================================================
       // Import
       // =========================================================
       private void importFile() {
              try {
                     FileChooser chooser = new FileChooser();
                     chooser.setTitle("Import File");
                     chooser.getExtensionFilters().addAll(
                             new ExtensionFilter("CSV Files" , "*.csv") ,
                             new ExtensionFilter("Excel Files" , "*.xlsx") ,
                             new ExtensionFilter("All Files" , "*.*")
                     );

                     File file = chooser.showOpenDialog(getScene().getWindow());

                     if ( file == null || onImport == null ) {
                            return;
                     }

                     // Read file based on extension
                     String fileName = file.getName().toLowerCase();
                     List<T> importedData = new ArrayList<>();

                     if ( fileName.endsWith(".csv") ) {
                            // TODO call import function from this function input 
//                            importedData = CSVUtil.getFromCSV(file , entityClass);
//                     } else if ( fileName.endsWith(".xlsx") ) {
//                            importedData = readExcelFile(file);
                     }

                     if ( !importedData.isEmpty() ) {
                            onImport.accept(importedData);
                     }

              } catch ( Exception ex ) {
                     AlertUtil.showError("Import Failed" , "Error importing file: " + ex.getMessage());
              }
       }


       private String getExampleValue(Class<?> type) {
              if ( type == String.class ) {
                     return "text";
              }
              if ( type == int.class || type == Integer.class ) {
                     return "123";
              }
              if ( type == long.class || type == Long.class ) {
                     return "123";
              }
              if ( type == double.class || type == Double.class ) {
                     return "12.34";
              }
              if ( type == float.class || type == Float.class ) {
                     return "12.34";
              }
              if ( type == boolean.class || type == Boolean.class ) {
                     return "true/false";
              }
              if ( type == java.util.Date.class || type == java.time.LocalDate.class ) {
                     return "2024-01-01";
              }
              if ( type == java.math.BigDecimal.class ) {
                     return "99.99";
              }
              return "value";
       }


       // Add CSV reading method
       private List<T> readCSVFile(File file) throws Exception {
              List<T> importedData = new ArrayList<>();

              try ( BufferedReader reader = Files.newBufferedReader(Paths.get(file.getPath())) ) {
                     String line = reader.readLine(); // Skip header row
                     if ( line == null ) {
                            return importedData;
                     }

                     while ( (line = reader.readLine()) != null ) {
                            String[] values = parseCSVLine(line); // Handle quoted values

                            T obj = createObjectFromValues(values);
                            if ( obj != null ) {
                                   importedData.add(obj);
                            }
                     }
              }

              return importedData;
       }


//       // Add Excel reading method (requires Apache POI library)
//       private List<T> readExcelFile(File file) throws Exception {
//              List<T> importedData = new ArrayList<>();
//
//              // This is a placeholder - you'll need to implement Excel reading
//              // using Apache POI or similar library
//              // For now, throw an exception or return empty list
//              throw new UnsupportedOperationException("Excel import not yet implemented");
//       }
       // Modify the createObjectFromValues method
       private T createObjectFromValues(String[] values) {
              // If custom mapper is provided, use it
              if ( csvRowMapper != null ) {
                     return csvRowMapper.apply(values);
              }
              // Otherwise use reflection with the entity class
              if ( entityClass == null ) {
                     throw new IllegalStateException("Either provide entityClass in constructor or set a CSV row mapper");
              }
              try {
                     // Create a new instance using default constructor
                     T instance = entityClass.getDeclaredConstructor().newInstance();

                     // Get all declared fields (including private)
                     Field[] fields = entityClass.getDeclaredFields();

                     // Filter out static fields
                     List<Field> instanceFields = Arrays.stream(fields)
                             .filter(f -> !java.lang.reflect.Modifier.isStatic(f.getModifiers()))
                             .collect(Collectors.toList());

                     // Set field values based on CSV column order
                     for ( int i = 0 ; i < instanceFields.size() && i < values.length ; i++ ) {
                            Field field = instanceFields.get(i);
                            String value = values[i].trim();

                            // Remove quotes if present
                            if ( value.startsWith("\"") && value.endsWith("\"") ) {
                                   value = value.substring(1 , value.length() - 1);
                            }

                            // Parse and set the value
                            Object parsedValue = parseValue(value , field.getType());

                            // Make private fields accessible
                            field.setAccessible(true);
                            field.set(instance , parsedValue);
                     }

                     return instance;

              } catch ( IllegalAccessException
                      | IllegalArgumentException
                      | InstantiationException
                      | NoSuchMethodException
                      | SecurityException
                      | InvocationTargetException e ) {
                     e.printStackTrace();
                     AlertUtil.showError("Import Error" , "Failed to parse CSV row: " + String.join("," , values));
                     return null;
              }
       }


       private String generateImportTooltipText() {
              if ( entityClass == null && csvRowMapper == null ) {
                     return "Import CSV file with data matching the table structure";
              }

              try {
                     // Get the class to inspect
                     Class<?> classToInspect = entityClass != null ? entityClass
                             : (csvRowMapper != null ? Object.class : null);

                     if ( classToInspect == null || classToInspect == Object.class ) {
                            return "Import CSV file\n\nTip: Set custom mapper for better import control";
                     }

                     // Get all declared fields
                     Field[] fields = classToInspect.getDeclaredFields();

                     // Filter out static fields
                     List<Field> instanceFields = Arrays.stream(fields)
                             .filter(f -> !java.lang.reflect.Modifier.isStatic(f.getModifiers()))
                             .collect(Collectors.toList());

                     if ( instanceFields.isEmpty() ) {
                            return "Import CSV file\n\nNo fields found to map. Use custom mapper if needed.";
                     }

                     // Build tooltip text
                     StringBuilder tooltipText = new StringBuilder();
                     tooltipText.append("Expected CSV Format:\n");
                     tooltipText.append("Order of columns (based on field declaration order):\n\n");

                     for ( int i = 0 ; i < instanceFields.size() ; i++ ) {
                            Field field = instanceFields.get(i);
                            tooltipText.append(String.format("%d. %s (%s)\n" ,
                                    i + 1 ,
                                    field.getName() ,
                                    field.getType().getSimpleName()
                            ));
                     }

                     tooltipText.append("\nExample CSV header row:\n");
                     tooltipText.append(instanceFields.stream()
                             .map(Field::getName)
                             .collect(Collectors.joining(",")));

                     tooltipText.append("\n\nExample data row:\n");
                     tooltipText.append(instanceFields.stream()
                             .map(f -> getExampleValue(f.getType()))
                             .collect(Collectors.joining(",")));

                     tooltipText.append("\n\nNote: Values must match the data types above");
                     tooltipText.append("\n- Text values can be quoted (e.g., \"Hello World\")");
                     tooltipText.append("\n- Empty values will use defaults (0, false, null, etc.)");

                     return tooltipText.toString();

              } catch ( Exception e ) {
                     e.printStackTrace();
                     return "Import CSV file with data matching the table structure";
              }
       }


       // Helper method to parse string values to different data types
       private Object parseValue(String value , Class<?> targetType) {
              if ( value == null || value.isEmpty() ) {
                     return getDefaultValueForType(targetType);
              }

              try {
                     if ( targetType == String.class ) {
                            return value;
                     } else if ( targetType == int.class || targetType == Integer.class ) {
                            return Integer.parseInt(value);
                     } else if ( targetType == long.class || targetType == Long.class ) {
                            return Long.parseLong(value);
                     } else if ( targetType == double.class || targetType == Double.class ) {
                            return Double.parseDouble(value);
                     } else if ( targetType == float.class || targetType == Float.class ) {
                            return Float.parseFloat(value);
                     } else if ( targetType == boolean.class || targetType == Boolean.class ) {
                            return Boolean.parseBoolean(value);
                     } else if ( targetType == short.class || targetType == Short.class ) {
                            return Short.parseShort(value);
                     } else if ( targetType == byte.class || targetType == Byte.class ) {
                            return Byte.parseByte(value);
                     } else if ( targetType == char.class || targetType == Character.class ) {
                            return value.length() > 0 ? value.charAt(0) : '\0';
                     } else if ( targetType == java.math.BigDecimal.class ) {
                            return new java.math.BigDecimal(value);
                     } else if ( targetType == java.util.Date.class ) {
                            // Try common date formats
                            try {
                                   return new java.text.SimpleDateFormat("yyyy-MM-dd").parse(value);
                            } catch ( java.text.ParseException e1 ) {
                                   try {
                                          return new java.text.SimpleDateFormat("MM/dd/yyyy").parse(value);
                                   } catch ( java.text.ParseException e2 ) {
                                          return new java.text.SimpleDateFormat("dd/MM/yyyy").parse(value);
                                   }
                            }
                     } else if ( targetType == java.time.LocalDate.class ) {
                            return java.time.LocalDate.parse(value);
                     } else if ( targetType == java.time.LocalDateTime.class ) {
                            return java.time.LocalDateTime.parse(value);
                     }
              } catch ( Exception e ) {
              }

              return getDefaultValueForType(targetType);
       }

// Get default value for primitive types

       private Object getDefaultValueForType(Class<?> type) {
              if ( type == int.class || type == Integer.class ) {
                     return 0;
              }
              if ( type == long.class || type == Long.class ) {
                     return 0L;
              }
              if ( type == double.class || type == Double.class ) {
                     return 0.0;
              }
              if ( type == float.class || type == Float.class ) {
                     return 0.0f;
              }
              if ( type == boolean.class || type == Boolean.class ) {
                     return false;
              }
              if ( type == short.class || type == Short.class ) {
                     return (short) 0;
              }
              if ( type == byte.class || type == Byte.class ) {
                     return (byte) 0;
              }
              if ( type == char.class || type == Character.class ) {
                     return '\000';
              }
              return null;
       }


       // Add helper method to properly parse CSV lines (handling quoted values)
       private String[] parseCSVLine(String line) {
              List<String> values = new ArrayList<>();
              boolean inQuotes = false;
              StringBuilder currentValue = new StringBuilder();

              for ( int i = 0 ; i < line.length() ; i++ ) {
                     char c = line.charAt(i);

                     if ( c == '"' ) {
                            inQuotes = !inQuotes;
                     } else if ( c == ',' && !inQuotes ) {
                            values.add(currentValue.toString().trim());
                            currentValue = new StringBuilder();
                     } else {
                            currentValue.append(c);
                     }
              }
              values.add(currentValue.toString().trim());

              return values.toArray(new String[0]);
       }


       // =========================================================
       // Export
       // =========================================================
       public void exportCSV() {
              try {

                     FileChooser chooser = new FileChooser();

                     chooser.setTitle("Export CSV");

                     chooser.getExtensionFilters().addAll(
                             new ExtensionFilter("CSV Files" , "*.csv") ,
                             new ExtensionFilter("Excel Files" , "*.xlsx")
                     );

                     File file = chooser.showSaveDialog(getScene().getWindow());

                     if ( file == null ) {
                            return;
                     }

                     // headers
                     try ( PrintWriter writer = new PrintWriter(file) ) {
                            // headers
                            writer.println(String.join("," , headers));

                            // rows
                            filteredData.stream().map((row) -> {
                                   List<String> values = new ArrayList<>();
                                   headers.stream().map((header) -> row.get(header)).forEachOrdered((value) -> {
                                          values.add(value == null ? "" : value.toString());
                                   });
                                   return values;
                            }).forEachOrdered((values) -> {
                                   writer.println(
                                           String.join("," , values)
                                   );
                            });
                     }

              } catch ( Exception ex ) {
                     ex.printStackTrace();
              }
       }


       // =========================================================
       // Entity
       // =========================================================
       public void setEntityClass(Class<T> entityClass) {
              this.entityClass = entityClass;
              if ( importButton.isVisible() ) {
                     Tooltip tooltip = new Tooltip(generateImportTooltipText());
                     tooltip.setWrapText(true);
                     tooltip.setMaxWidth(450);
                     importButton.setTooltip(tooltip);
              }
       }
       // =========================================================
       // Visibility
       // =========================================================
//       public void setAddVisible(boolean visible) {
//              addButton.setVisible(visible);
//              addButton.setManaged(visible);
//       }
//       public void setExportVisible(boolean visible) {
//              exportButton.setVisible(visible);
//              exportButton.setManaged(visible);
//       }

}
