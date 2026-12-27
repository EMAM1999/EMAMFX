/*
 To change this license header, choose License Headers in Project Properties.
 To change this template file, choose Tools | Templates
 and open the template in the editor.
 */
package  emam1999.emamfx;

/**

 @author MOHAMMED
 */
import javafx.geometry.VPos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.*;

public class LineChart extends Canvas {

       private Object[] xLabels;
       private double[] yData;

       private String xTitle = "X Axis";
       private String yTitle = "Y Axis";
       private String chartTitle = "Line Plot";

       private boolean showXGrid = true;
       private boolean showYGrid = true;
       // Dynamic margins
       private double leftMargin;
       private double rightMargin;
       private double topMargin;
       private double bottomMargin;


       public LineChart(double width , double height) {
              super(Math.max(width , 200) , Math.max(height , 200));

              widthProperty().addListener(e -> draw());
              heightProperty().addListener(e -> draw());
       }

       // =========================================================
       // Public API
       // =========================================================

       public void setData(Object[] xLabels , double[] yData) {

              if ( xLabels.length != yData.length ) {
                     throw new IllegalArgumentException(
                             "X and Y arrays must have same length"
                     );
              }

              this.xLabels = xLabels;
              this.yData = yData;

              draw();
       }


       public void setXTitle(String title) {
              this.xTitle = title;
              draw();
       }


       public void setYTitle(String title) {
              this.yTitle = title;
              draw();
       }


       public void setChartTitle(String title) {
              this.chartTitle = title;
              draw();
       }

       // =========================================================
       // Drawing
       // =========================================================

       private void draw() {
              GraphicsContext gc = getGraphicsContext2D();

              double width = getWidth();
              double height = getHeight();

              gc.clearRect(0 , 0 , width , height);

              // Background
              gc.setFill(Color.TRANSPARENT);
              gc.fillRect(0 , 0 , width , height);

              // Responsive sizes
              double titleFontSize = height * 0.1;
              double axisFontSize = height * 0.06;
              double valueFontSize = height * 0.03;
              double pointRadius = Math.max(3 , width * 0.005);

              // Responsive margins
//              leftMargin = width * 0.18;
              leftMargin = valueFontSize * 4;
              rightMargin = width * 0.05;
              topMargin = height * 0.20;
              bottomMargin = height * 0.18;

              // Plot area
              double plotX = leftMargin;
              double plotY = topMargin;

              double plotWidth = width - leftMargin - rightMargin;
              double plotHeight = height - topMargin - bottomMargin;

              drawGrid(
                      gc ,
                      plotX ,
                      plotY ,
                      plotWidth ,
                      plotHeight
              );
              drawAxes(gc , plotX , plotY , plotWidth , plotHeight);
              drawTitles(
                      gc ,
                      width ,
                      height ,
                      titleFontSize ,
                      axisFontSize
              );

              if ( xLabels == null || xLabels.length < 2 ) {
                     return;
              }

              drawTicksAndLabels(
                      gc ,
                      plotX ,
                      plotY ,
                      plotWidth ,
                      plotHeight ,
                      valueFontSize
              );

              drawLineAndPoints(
                      gc ,
                      plotX ,
                      plotY ,
                      plotWidth ,
                      plotHeight ,
                      pointRadius
              );
       }

       // =========================================================
       // Axes
       // =========================================================

       private void drawAxes(
               GraphicsContext gc ,
               double x ,
               double y ,
               double w ,
               double h
       ) {

              gc.setStroke(Color.BLACK);
              gc.setLineWidth(2);

              // Y axis
              gc.strokeLine(x , y , x , y + h);

              // X axis
              gc.strokeLine(x , y + h , x + w , y + h);
       }

       // =========================================================
       // Titles
       // =========================================================

       private void drawTitles(
               GraphicsContext gc ,
               double width ,
               double height ,
               double titleFontSize ,
               double axisFontSize
       ) {

              gc.setFill(Color.BLACK);

              // =========================
              // Chart title
              // =========================
              gc.setFont(Font.font("System" , FontWeight.BOLD , titleFontSize));

              gc.setTextAlign(TextAlignment.CENTER);

              gc.fillText(
                      chartTitle ,
                      width / 2 ,
                      topMargin * 0.45
              );

              // =========================
              // X axis title
              // =========================
              gc.setFont(Font.font(axisFontSize));

              double xTitleY
                      = height - (bottomMargin * 0.08);

              gc.fillText(
                      xTitle ,
                      width / 2 ,
                      xTitleY
              );

              // =========================
              // Y axis title
              // =========================
              gc.save();

              double yTitleX = leftMargin * 0.18;

              gc.translate(
                      yTitleX ,
                      height / 2
              );

              gc.rotate(-90);

              gc.setTextAlign(TextAlignment.CENTER);

              gc.setTextBaseline(VPos.CENTER);

              gc.fillText(yTitle , 0 , 0);

              gc.restore();
       }

       // =========================================================
       // Ticks and Labels
       // =========================================================

       private void drawTicksAndLabels(
               GraphicsContext gc ,
               double plotX ,
               double plotY ,
               double plotWidth ,
               double plotHeight ,
               double fontSize
       ) {

//              double minX = min(xData);
//              double maxX = max(xData);
              double minY = min(yData);
              double maxY = max(yData);

              double tickSize = fontSize / 2;

              gc.setFont(Font.font(fontSize));
              gc.setFill(Color.BLACK);

              // X axis labels
              for ( int i = 0 ; i < xLabels.length ; i++ ) {

                     double x = plotX
                             + ((double) i / (xLabels.length - 1))
                             * plotWidth;

                     double y = plotY + plotHeight;

                     // Tick
                     gc.strokeLine(x , y , x , y + tickSize);

                     // Label
                     gc.setTextAlign(TextAlignment.CENTER);

                     gc.fillText(
                             String.valueOf(xLabels[i]) ,
                             x ,
                             y + tickSize + fontSize + 2
                     );
              }
              // Y axis labels
              for ( int i = 0 ; i < yData.length ; i++ ) {

                     double y = map(
                             yData[i] ,
                             minY ,
                             maxY ,
                             plotY + plotHeight ,
                             plotY
                     );

                     double x = plotX;

                     // Tick
                     gc.strokeLine(x - tickSize , y , x , y);

                     // Label
                     gc.setTextAlign(TextAlignment.RIGHT);

                     gc.fillText(
                             format(yData[i]) ,
                             x - tickSize - 4 ,
                             y + fontSize * 0.3
                     );
              }
       }

       // =========================================================
       // Grids
       // =========================================================

       private void drawGrid(
               GraphicsContext gc ,
               double plotX ,
               double plotY ,
               double plotWidth ,
               double plotHeight
       ) {

              if ( xLabels == null || yData == null ) {
                     return;
              }

              gc.setStroke(Color.LIGHTGRAY);

              gc.setLineWidth(1);

              gc.setLineDashes(4);

              double minY = min(yData);
              double maxY = max(yData);

              // ====================================
              // Vertical grid lines (X grid)
              // ====================================
              if ( showXGrid ) {

                     for ( int i = 0 ; i < xLabels.length ; i++ ) {

                            double x = plotX
                                    + ((double) i / (xLabels.length - 1))
                                    * plotWidth;

                            gc.strokeLine(
                                    x ,
                                    plotY ,
                                    x ,
                                    plotY + plotHeight
                            );
                     }
              }

              // ====================================
              // Horizontal grid lines (Y grid)
              // ====================================
              if ( showYGrid ) {

                     for ( int i = 0 ; i < yData.length ; i++ ) {

                            double y = map(
                                    yData[i] ,
                                    minY ,
                                    maxY ,
                                    plotY + plotHeight ,
                                    plotY
                            );

                            gc.strokeLine(
                                    plotX ,
                                    y ,
                                    plotX + plotWidth ,
                                    y
                            );
                     }
              }

              gc.setLineDashes(null);
       }

       // =========================================================
       // Line and Points
       // =========================================================

       private void drawLineAndPoints(
               GraphicsContext gc ,
               double plotX ,
               double plotY ,
               double plotWidth ,
               double plotHeight ,
               double radius
       ) {

//              double minX = min(xData);
//              double maxX = max(xData);
              double minY = min(yData);
              double maxY = max(yData);

              // Draw lines
              gc.setStroke(Color.DODGERBLUE);
              gc.setLineWidth(radius/1.5);

              for ( int i = 0 ; i < xLabels.length - 1 ; i++ ) {

                     double x1 = plotX
                             + ((double) i / (xLabels.length - 1))
                             * plotWidth;

                     double x2 = plotX
                             + ((double) (i + 1) / (xLabels.length - 1))
                             * plotWidth;

                     double y1 = map(
                             yData[i] ,
                             minY ,
                             maxY ,
                             plotY + plotHeight ,
                             plotY
                     );

                     double y2 = map(
                             yData[i + 1] ,
                             minY ,
                             maxY ,
                             plotY + plotHeight ,
                             plotY
                     );

                     gc.strokeLine(x1 , y1 , x2 , y2);
              }

              // Draw points
              gc.setFill(Color.DODGERBLUE.saturate());

              for ( int i = 0 ; i < xLabels.length ; i++ ) {

                     double x = plotX
                             + ((double) i / (xLabels.length - 1))
                             * plotWidth;

                     double y = map(
                             yData[i] ,
                             minY ,
                             maxY ,
                             plotY + plotHeight ,
                             plotY
                     );

                     gc.fillOval(
                             x - radius ,
                             y - radius ,
                             radius * 2 ,
                             radius * 2
                     );
              }
       }

       // =========================================================
       // Utilities
       // =========================================================

       private double map(
               double value ,
               double srcMin ,
               double srcMax ,
               double dstMin ,
               double dstMax
       ) {

              if ( srcMax - srcMin == 0 ) {
                     return dstMin;
              }

              return dstMin
                      + (value - srcMin)
                      * (dstMax - dstMin)
                      / (srcMax - srcMin);
       }


       private double min(double[] arr) {

              double m = arr[0];

              for ( double v : arr ) {
                     m = Math.min(m , v);
              }

              return Math.min(m , 0);
       }


       private double max(double[] arr) {

              double m = arr[0];

              for ( double v : arr ) {
                     m = Math.max(m , v);
              }

              return m;
       }


       private String format(double value) {

              if ( value == (long) value ) {
                     return String.valueOf((long) value);
              }

              return String.format("%.2f" , value);
       }


       public void showXGrid(boolean show) {
              this.showXGrid = show;
              draw();
       }


       public void showYGrid(boolean show) {
              this.showYGrid = show;
              draw();
       }

}
