package lab3assigment;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;

public class CalculatorGUI extends JFrame implements ActionListener {

    private final JTextField display;
    private final CalculatorLogic logic;
    private boolean resultShown;
    private boolean errorShown;

    public CalculatorGUI() {
        logic = new CalculatorLogic();

        setTitle("CS Calculator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel content = new JPanel(null);
        content.setPreferredSize(new Dimension(345, 265));
        content.setBackground(new Color(238, 238, 238));
        setContentPane(content);

        display = new JTextField();
        display.setBounds(28, 20, 288, 24);
        display.setHorizontalAlignment(SwingConstants.RIGHT);
        display.setEditable(false);
        display.setFont(new Font("Arial", Font.PLAIN, 16));
        display.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        content.add(display);

        JPanel buttonArea = new JPanel(null);
        buttonArea.setBounds(17, 58, 312, 190);
        buttonArea.setBackground(new Color(238, 238, 238));
        buttonArea.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        content.add(buttonArea);

        addNumberPad(buttonArea);
        addOperatorPad(buttonArea);
        addKeyboardShortcuts(content);

        pack();
        setLocationRelativeTo(null);
    }

    private void addNumberPad(JPanel parent) {
        JPanel numberPad = new JPanel(new GridLayout(4, 3, 0, 0));
        numberPad.setBounds(8, 48, 157, 132);
        numberPad.setBackground(Color.WHITE);

        String[] numbers = {"7", "8", "9", "4", "5", "6", "1", "2", "3", "", "0", ""};
        for (String text : numbers) {
            if (text.isEmpty()) {
                numberPad.add(createBlankCell());
            } else {
                numberPad.add(createButton(text));
            }
        }

        parent.add(numberPad);
    }

    private void addOperatorPad(JPanel parent) {
        String[][] operators = {
                {"C", "CE"},
                {"(", ")"},
                {"*", "/"},
                {"+", "-"}
        };

        int x = 177;
        int y = 8;
        int width = 62;
        int height = 32;

        for (int row = 0; row < operators.length; row++) {
            for (int column = 0; column < operators[row].length; column++) {
                JButton button = createButton(operators[row][column]);
                button.setBounds(x + (column * width), y + (row * height), width, height);
                parent.add(button);
            }
        }

        JButton equals = createButton("=");
        equals.setBounds(x, y + (operators.length * height), width * 2, height);
        parent.add(equals);
    }

    private JButton createButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setMargin(new Insets(0, 0, 0, 0));
        button.setFocusable(false);
        button.addActionListener(this);
        return button;
    }

    private JLabel createBlankCell() {
        JLabel label = new JLabel();
        label.setOpaque(true);
        label.setBackground(Color.WHITE);
        label.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        return label;
    }

    private void addKeyboardShortcuts(JPanel content) {
        String keys = "0123456789+-*/()";
        for (int i = 0; i < keys.length(); i++) {
            char key = keys.charAt(i);
            bindKey(content, KeyStroke.getKeyStroke(key), String.valueOf(key));
        }

        bindKey(content, KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "=");
        bindKey(content, KeyStroke.getKeyStroke(KeyEvent.VK_EQUALS, 0), "=");
        bindKey(content, KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "C");
        bindKey(content, KeyStroke.getKeyStroke(KeyEvent.VK_BACK_SPACE, 0), "CE");
    }

    private void bindKey(JPanel content, KeyStroke keyStroke, String command) {
        String actionKey = "command-" + command + "-" + keyStroke;
        content.getInputMap(JPanel.WHEN_IN_FOCUSED_WINDOW).put(keyStroke, actionKey);
        content.getActionMap().put(actionKey, new javax.swing.AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleCommand(command);
            }
        });
    }

    @Override
    public void actionPerformed(ActionEvent event) {
        handleCommand(event.getActionCommand());
    }

    private void handleCommand(String command) {
        if (command.matches("[0-9]")) {
            appendNumber(command);
            return;
        }

        if (command.matches("[+\\-*/]")) {
            appendOperator(command);
            return;
        }

        if (command.equals("(") || command.equals(")")) {
            appendParenthesis(command);
            return;
        }

        if (command.equals("=")) {
            calculate();
            return;
        }

        if (command.equals("C")) {
            clearAll();
            return;
        }

        if (command.equals("CE")) {
            clearEntry();
        }
    }

    private void appendNumber(String number) {
        if (resultShown || errorShown) {
            display.setText("");
        }
        display.setText(display.getText() + number);
        resultShown = false;
        errorShown = false;
    }

    private void appendOperator(String operator) {
        if (errorShown) {
            clearAll();
            return;
        }

        String expression = display.getText();
        if (expression.isEmpty()) {
            if (operator.equals("-")) {
                display.setText("-");
            }
            return;
        }

        char last = expression.charAt(expression.length() - 1);
        if (isOperator(last)) {
            display.setText(expression.substring(0, expression.length() - 1) + operator);
        } else {
            display.setText(expression + operator);
        }

        resultShown = false;
    }

    private void appendParenthesis(String parenthesis) {
        if (resultShown || errorShown) {
            display.setText("");
        }
        display.setText(display.getText() + parenthesis);
        resultShown = false;
        errorShown = false;
    }

    private void calculate() {
        try {
            String result = logic.evaluate(display.getText());
            display.setText(result);
            resultShown = true;
            errorShown = false;
        } catch (RuntimeException exception) {
            display.setText("Error");
            resultShown = false;
            errorShown = true;
        }
    }

    private void clearAll() {
        display.setText("");
        resultShown = false;
        errorShown = false;
    }

    private void clearEntry() {
        if (display.getText().isEmpty() || resultShown || errorShown) {
            clearAll();
            return;
        }

        String expression = display.getText();
        int index = expression.length() - 1;

        if (!Character.isDigit(expression.charAt(index))) {
            display.setText(expression.substring(0, index));
            return;
        }

        while (index >= 0 && Character.isDigit(expression.charAt(index))) {
            index--;
        }
        display.setText(expression.substring(0, index + 1));
    }

    private boolean isOperator(char value) {
        return value == '+' || value == '-' || value == '*' || value == '/';
    }

    public static void setApplicationLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Swing will use its default look and feel when the system one is unavailable.
        }
    }
}
