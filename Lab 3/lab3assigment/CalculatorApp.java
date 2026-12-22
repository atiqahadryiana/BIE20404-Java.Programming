package lab3assigment;

import javax.swing.SwingUtilities;

public class CalculatorApp {

    public static void main(String[] args) {
        CalculatorGUI.setApplicationLookAndFeel();
        SwingUtilities.invokeLater(() -> new CalculatorGUI().setVisible(true));
    }
}
