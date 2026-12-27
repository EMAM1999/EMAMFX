package  emam1999.emamfx;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import javafx.application.*;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.*;
import javafx.util.StringConverter;
import javafx.scene.input.KeyEvent;

public class SearchableComboBox<T> extends ComboBox<T> {

       // All original items
       private final ObservableList<T> masterItems = FXCollections.observableArrayList();
       private boolean selecting = false;
       private boolean searchInstalled = false;
       private boolean ignoreCase = true;

       // Text representation of each object
       private Function<T , String> textProvider
               = item -> item == null ? "" : item.toString();

       // Prevent recursive updates
       private boolean updating = false;

       // Search enabled?
       private boolean searchable = false;


       public SearchableComboBox() {
              super();

              installConverter();
       }


       public SearchableComboBox(List<T> data) {
              this();

              if ( data != null ) {
                     masterItems.addAll(data);
                     getItems().addAll(data);
              }
       }


       public SearchableComboBox(List<T> data , T value) {
              this(data);

              if ( value != null ) {
                     setValue(value);
              }
       }


       public SearchableComboBox(List<T> data ,
               T value ,
               Consumer<T> onSelect) {

              this(data , value);

              setOnSelect(onSelect);
       }


       public SearchableComboBox(List<T> data ,
               T value ,
               Consumer<T> onSelect ,
               Function<T , String> factory) {

              this(data , value , onSelect);

              setFactory(factory);
       }


       public final void clear() {
              setValue(null);
       }


       public void setIgnoreCase(boolean ignoreCase) {
              this.ignoreCase = ignoreCase;
       }


       public final void setOnSelect(Consumer<T> consumer) {

              setOnAction(e -> consumer.accept(getValue()));
       }


       public final void setFactory(Function<T , String> factory) {

              this.textProvider = factory;

              setCellFactory(list -> new ListCell<T>() {

                     @Override
                     protected void updateItem(T item , boolean empty) {

                            super.updateItem(item , empty);

                            if ( empty || item == null ) {
                                   setText("");
                            } else {
                                   setText(textProvider.apply(item));
                            }
                     }

              });

              setButtonCell(getCellFactory().call(null));

              installConverter();
       }


       /**
        Converts between T and String.
        */
       private void installConverter() {

              setConverter(new StringConverter<T>() {

                     @Override
                     public String toString(T object) {

                            return object == null ? "" : textProvider.apply(object);
                     }


                     @Override
                     public T fromString(String string) {

                            if ( string == null ) {
                                   return null;
                            }

                            return masterItems.stream()
                                    .filter(item
                                            -> textProvider.apply(item)
                                            .equalsIgnoreCase(string))
                                    .findFirst()
                                    .orElse(getValue());
                     }

              });
       }


       private void filterItems(String filter) {

              updating = true;

              getItems().setAll(masterItems);

              if ( filter != null && !filter.isEmpty() ) {

                     getItems().removeIf(item -> {

                            if ( item == null ) {
                                   return true;
                            }

                            String text = textProvider.apply(item);
                            String search = filter;
                            if ( ignoreCase ) {
                                   return text == null
                                           || !text.toLowerCase().contains(search.toLowerCase());
                            }

                            return text == null
                                    || !text.contains(search);

                     });
              }

              updating = false;

              if ( !getItems().isEmpty() ) {
                     getSelectionModel().selectFirst();
              }
       }


       public void setSearchable(boolean searchable) {

              this.searchable = searchable;

              if ( !searchable || searchInstalled ) {
                     return;
              }

              searchInstalled = true;

              setEditable(true);

              TextField editor = getEditor();

              editor.textProperty().addListener((obs , oldText , newText) -> {

                     if ( updating || selecting ) {
                            return;
                     }

                     filterItems(newText);

                     if ( !isShowing() ) {
                            Platform.runLater(this::show);
                     }

              });

              valueProperty().addListener((obs , oldValue , newValue) -> {

                     selecting = true;

                     if ( newValue == null ) {
                            editor.clear();
                     } else {
                            String text = textProvider.apply(newValue);
                            int caret = editor.getCaretPosition();

                            editor.setText(text);

                            editor.positionCaret(
                                    Math.min(caret , editor.getText().length())
                            );
//                            editor.setText(text);
                     }

                     filterItems("");

                     selecting = false;
              });
              installKeyboardNavigation();

              setOnHidden(e -> {

                     filterItems("");

              });
              focusedProperty().addListener((obs , oldValue , focused) -> {

                     if ( !focused ) {

                            filterItems("");

                     }

              });

       }


       private void installKeyboardNavigation() {

              TextField editor = getEditor();

              editor.addEventFilter(KeyEvent.KEY_PRESSED , event -> {

                     switch ( event.getCode() ) {

                            case DOWN:
                                   if ( !isShowing() ) {
                                          show();
                                   }

                                   getSelectionModel().selectNext();

                                   event.consume();
                                   break;

                            case UP:
                                   getSelectionModel().selectPrevious();

                                   event.consume();
                                   break;

                            case ENTER:
                                   T selected = getSelectionModel().getSelectedItem();

                                   if ( selected != null ) {
                                          setValue(selected);
                                   }

                                   hide();

                                   event.consume();
                                   break;

                            case ESCAPE:
                                   hide();

                                   event.consume();
                                   break;

                            default:
                                   break;
                     }

              });

       }


       public void setItems(List<T> items) {

              masterItems.setAll(items);

              filterItems(getEditor().getText());
       }


       public void addItem(T item) {

              masterItems.add(item);

              filterItems(getEditor().getText());
       }


       public void removeItem(T item) {

              masterItems.remove(item);

              filterItems(getEditor().getText());
       }


       public ObservableList<T> getMasterItems() {

              return masterItems;
       }

}
