package com.batula.sis;
import com.batula.sis.view.MainFrame;
import com.batula.sis.controller.MainController;
import javax.swing.SwingUtilities;
public class App {
 public static void main(String[] args) {
  SwingUtilities.invokeLater(() -> { MainFrame v=new MainFrame(); new MainController(v); v.setVisible(true); });
 }
}
