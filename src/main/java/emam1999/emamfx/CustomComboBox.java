/*
 To change this license header, choose License Headers in Project Properties.
 To change this template file, choose Tools | Templates
 and open the template in the editor.
 */
package  emam1999.emamfx;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;
import javafx.scene.control.*;
import javafx.util.*;

/**

 @author MOHAMMED
 @param <T>
 */
public class CustomComboBox<T> extends ComboBox<T> {

       private T lastValue;

//       private final ObservableList<T> originalItems = FXCollections.observableArrayList();
       private Function<T , String> textFactory = item -> item == null ? "" : item.toString();
       private boolean isSelectionChanging = false;
       private boolean searchable = false;


       public CustomComboBox(List<T> data , T item , Consumer<T> onSelect , Function<T , String> setFactory) {
              this(data , item , onSelect);
              setFactory(setFactory);
       }


       public CustomComboBox(List<T> data , T item , Consumer<T> onSelect) {
              this(data , item);
              setOnSelect(onSelect);
       }


       public CustomComboBox(List<T> data , T item) {
              this();
              if ( data != null ) {
                     getItems().addAll(data);
//                     originalItems.addAll(data);
              }
              System.out.println("swss");
              if ( item != null ) {
                     try {
                            setItem(item);
                     } catch ( Exception e ) {
//                            e.printStackTrace();
                     }
              }
              if ( data != null ) {
                     setSearchable(data.size() > 20);
              }
       }


       public CustomComboBox() {
              getItems().add(null);
              setVisibleRowCount(8);
//              originalItems.addAll(getItems());
              // Add listener to handle selection changes
              getSelectionModel().selectedItemProperty().addListener((obs , oldVal , newVal) -> {
                     if ( isSelectionChanging ) {
                            return;
                     }

                     // If selection is being cleared by the filter, prevent it
                     if ( newVal == null && oldVal != null && searchable ) {
                            // Check if this is a programmatic clear or user action
                            if ( getEditor().getText() != null && !getEditor().getText().isEmpty() ) {
                                   // User might be typing, don't restore
//                                   return;
                            }
                     }
              });
       }


       public final void clearItems() {
              clear();
              getItems().clear();
       }


       public final void clear() {
              isSelectionChanging = true;
              setValue(null);
              getEditor().clear();
              isSelectionChanging = false;
       }


       public final void setOnSelect(Consumer<T> onSelect) {
              setOnAction((e) -> {
                     T value = getValue();
                     if ( onSelect != null ) {
                            onSelect.accept(value);
                     }
              });
       }


       public final void setFactory(Function<T , String> setFactory) {
              if ( setFactory == null ) {
                     throw new IllegalArgumentException("setFactory cannot be null");
              }

              this.textFactory = setFactory;

              setCellFactory(lv -> new ListCell<T>() {
                     @Override
                     protected void updateItem(T item , boolean empty) {
                            super.updateItem(item , empty);
                            setText(empty || item == null ? "" : setFactory.apply(item));
                     }
              });

              setButtonCell(getCellFactory().call(null));
       }


       public final void setSearchable(boolean searchable) {
              System.out.println(getValue());

              // Save current items
              setEditable(searchable);
              if ( !searchable ) {
                     getItems().setAll(getItems().stream().filter((item) -> {
                            return item != null;
                     }).collect(Collectors.toList()));
                     getItems().add(0 , null);
                     return;
              }
              getItems().setAll(getItems().stream().filter((item) -> {
                     return item != null;
              }).collect(Collectors.toList()));
              getItems().sort((i1 , i2) -> {
                     String str1 = i1 == null ? "" : textFactory.apply(i1);
                     String str2 = i2 == null ? "" : textFactory.apply(i2);
                     return str1.compareToIgnoreCase(str2);
              });
              System.out.println("1");
              System.out.println(getValue());

//              getItems().setAll(originalItems);
              TextField editor = getEditor();
              // Add focus listener to handle selection when focus is lost
              editor.focusedProperty().addListener((obs , oldVal , newVal) -> {
                     if ( !newVal && searchable ) {
                            // When focus is lost, try to match the text to an item
                            String text = editor.getText();
                            if ( text != null && !text.isEmpty() ) {
                                   T matchedItem = findItemByText(text);
                                   if ( matchedItem != null ) {
                                          setItem(matchedItem);
                                   }
                            }
                            System.out.println("2");
                            System.out.println(getValue());

                     }
                     System.out.println("3");
                     System.out.println(getValue());

              });

              editor.textProperty().addListener((obs , oldText , newText) -> {
                     if ( isSelectionChanging ) {
                            return;
                     }

//                     T selected = getValue();
                     // If text is empty, show all items
//                     if ( newText == null || newText.isEmpty() ) {
//                            getItems().setAll(originalItems);
//                            return;
//                     }
                     // Filter items based on text
                     System.out.println("4");
                     System.out.println(getValue());
                     getItems().sort((i1 , i2) -> {

//                            String str1 = (i1 == null ? "" : textFactory.apply(i1).toLowerCase()).replace(newText.toLowerCase() , "");
//                            String str2 = (i2 == null ? "" : textFactory.apply(i2).toLowerCase()).replace(newText.toLowerCase() , "");
                            String str1 = i1 == null ? "" : textFactory.apply(i1).toLowerCase();
                            String str2 = i2 == null ? "" : textFactory.apply(i2).toLowerCase();
                            if ( str1.contains(newText.toLowerCase()) ) {
                                   return -1;
                            }
                            if ( str2.contains(newText.toLowerCase()) ) {
                                   return 1;
                            }

                            return str1.compareToIgnoreCase(str2);
//                            String str1 = i1 == null ? "" : textFactory.apply(i1).toLowerCase();
//                            String str2 = i2 == null ? "" : textFactory.apply(i2).toLowerCase();
//
//                            int i = Math.abs(str1.compareTo(newText.toLowerCase()));
//                            int j = Math.abs(str2.compareTo(newText.toLowerCase()));
//                            return i >= j ? 1 : -1;
                     }
                     );
                     System.out.println("5");
                     System.out.println(getValue());

//            List<T> filteredItems = originalItems.stream()
//                .filter(item -> item != null && textFactory.apply(item).toLowerCase()
//                    .contains(newText.toLowerCase()))
//                .collect(Collectors.toList());
//                     getItems().setAll(originalItems);
                     // Only show dropdown if there are items to show
//                     if ( !filteredItems.isEmpty() && !isShowing() ) {
//                            show();
//                     } else if ( filteredItems.isEmpty() && isShowing() ) {
//                            hide();
//                     }
              });
              System.out.println("6");
              System.out.println(getValue());

              setConverter(new StringConverter<T>() {
                     @Override
                     public String toString(T object) {
                            return object == null ? "" : textFactory.apply(object);
                     }


                     @Override
                     public T fromString(String string) {
                            if ( string == null || string.isEmpty() ) {
                                   return null;
                            }

                            return findItemByText(string);
                     }
              });
              System.out.println("7");
              System.out.println(getValue());

       }

       // Helper method to find item by text

       private T findItemByText(String text) {
              if ( text == null || text.isEmpty() ) {
                     return null;
              }

              // First try exact match
              for ( T item : getItems() ) {
                     if ( item != null && textFactory.apply(item).equalsIgnoreCase(text) ) {
                            return item;
                     }
              }

              // Then try contains match
              for ( T item : getItems() ) {
                     if ( item != null && textFactory.apply(item).toLowerCase().contains(text.toLowerCase()) ) {
                            return item;
                     }
              }

              return null;
       }


       public final void setItem(T value) {
              System.out.println(getValue());

              isSelectionChanging = true;
              super.setValue(value);
              if ( searchable && value != null ) {
                     getEditor().setText(textFactory.apply(value));
              }
              isSelectionChanging = false;
              System.out.println(getValue());

       }


       public void addItems(List<T> data) {
              getItems().addAll(data);
       }


       public void setItems(List<T> data) {
              getItems().setAll(data);
       }

}
