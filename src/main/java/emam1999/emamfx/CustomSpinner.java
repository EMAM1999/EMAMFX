/*
 To change this license header, choose License Headers in Project Properties.
 To change this template file, choose Tools | Templates
 and open the template in the editor.
 */
package  emam1999.emamfx;

import javafx.scene.control.*;

/**

 @author MOHAMMED
 @param <T>
 */
public class CustomSpinner<T extends Number> extends Spinner<T> {

       public CustomSpinner(int min , int max , int initial , int step) {
              SpinnerValueFactory.IntegerSpinnerValueFactory factory
                      = new SpinnerValueFactory.IntegerSpinnerValueFactory(
                              (Integer) min , (Integer) max , (Integer) initial , (int) step);
              this.setValueFactory((SpinnerValueFactory<T>) factory);

              // Force commit whenever text changes
              getEditor().textProperty().addListener((obs , oldVal , newVal) -> {
                     if ( newVal != null && !newVal.isEmpty() ) {
                            try {
                                   Integer value = Integer.parseInt(newVal);
                                   setValue((T) value);
                            } catch ( NumberFormatException ignored ) {
                                   setValue((T)(Integer)initial);
                            }
                     }
              });
       }


       public CustomSpinner(double min , double max , double initial , double step) {
              SpinnerValueFactory.DoubleSpinnerValueFactory factory
                      = new SpinnerValueFactory.DoubleSpinnerValueFactory(
                              (Double) min , (Double) max , (Double) initial , step);
              this.setValueFactory((SpinnerValueFactory<T>) factory);

              // Force commit whenever text changes
              getEditor().textProperty().addListener((obs , oldVal , newVal) -> {
                     if ( newVal != null && !newVal.isEmpty() ) {
                            try {
                                   Double value = Double.parseDouble(newVal);
                                   setValue((T)value);
                            } catch ( NumberFormatException ignored ) {
                                   setValue((T)(Double)initial);
                            }
                     }
              });
       }


       public CustomSpinner(int min , int max , int initial) {
              this(min , max , initial , 1);
       }


       public CustomSpinner(double min , double max , double initial) {
              this(min , max , initial , 0.1);
       }


       public void setValue(T value) {
              this.getValueFactory().setValue(value);
       }


       public void setMax(Integer value) {
              // Get the current value factory
              ((SpinnerValueFactory.IntegerSpinnerValueFactory) getValueFactory())
                      .setMax((Integer) value);
       }


       public void setMax(Double value) {
              // Get the current value factory
              ((SpinnerValueFactory.DoubleSpinnerValueFactory) getValueFactory())
                      .setMax((Double) value);
       }


       public void setMin(Integer value) {
              // Get the current value factory
              ((SpinnerValueFactory.IntegerSpinnerValueFactory) getValueFactory())
                      .setMin((Integer) value);
       }


       public void setMin(Double value) {
              // Get the current value factory
              ((SpinnerValueFactory.DoubleSpinnerValueFactory) getValueFactory())
                      .setMin((Double) value);
       }

}
