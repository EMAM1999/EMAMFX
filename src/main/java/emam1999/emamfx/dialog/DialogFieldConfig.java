/*
 To change this license header, choose License Headers in Project Properties.
 To change this template file, choose Tools | Templates
 and open the template in the editor.
 */
package emam1999.emamfx.dialog;

import java.util.function.BiFunction;
import javafx.scene.control.*;

/**

 @author MOHAMMED
 @param <T>
 */
public class DialogFieldConfig<T> {

       private String label;

       private FieldType type = FieldType.AUTO;

       private boolean visible = true;

       private boolean editable = true;

       private double width = 250;

       private int rowspan = 1;

       private int colspan = 1;

       private BiFunction<Control , T , Boolean> onAction = null;


       // =====================================================
       // Getters
       // =====================================================
       public int getColspan() {
              return colspan;
       }


       public String getLabel() {
              return label;
       }


       public BiFunction<Control , T , Boolean> getOnAction() {
              return onAction;
       }


       public int getRowspan() {
              return rowspan;
       }


       public FieldType getType() {
              return type;
       }


       public boolean isVisible() {
              return visible;
       }


       public boolean isEditable() {
              return editable;
       }


       public double getWidth() {
              return width;
       }


       // =====================================================
       // Fluent Setters
       // =====================================================
       public DialogFieldConfig<T> setOnAction(BiFunction<Control , T , Boolean> onAction) {
              this.onAction = onAction;
              return this;
       }


       public DialogFieldConfig<T> setColspan(int colspan) {
              this.colspan = colspan;
              return this;
       }


       public DialogFieldConfig<T> setRowspan(int rowspan) {
              this.rowspan = rowspan;
              return this;
       }


       public DialogFieldConfig<T> setLabel(String label) {
              this.label = label;
              return this;
       }


       public DialogFieldConfig<T> setType(FieldType type) {
              this.type = type;
              return this;
       }


       public DialogFieldConfig<T> setVisible(boolean visible) {
              this.visible = visible;
              return this;
       }


       public DialogFieldConfig<T> setEditable(boolean editable) {
              this.editable = editable;
              return this;
       }


       public DialogFieldConfig<T> setWidth(double width) {
              this.width = width;
              return this;
       }

}
