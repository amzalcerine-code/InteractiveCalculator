
import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;

public class CalculatorGUI extends JFrame {

    private JTextField display;
    private CalculatorLogic logic;

    private double firstNumber = 0;
    private String operator = "";
    private boolean newNumber = true;

    private final Color background = new Color(28, 28, 30);
    private final Color gray = new Color(85, 85, 87);
    private final Color orange = new Color(255, 159, 10);
    private final Color lightGray = new Color(165, 165, 167);

    public CalculatorGUI() {

        logic = new CalculatorLogic();

        setTitle("Calculator");
        setSize(380, 650);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel main = new JPanel(new BorderLayout(10, 15));
        main.setBackground(background);
        main.setBorder(BorderFactory.createEmptyBorder(15, 18, 20, 18));

        // TOP BAR
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);

        JPanel trafficLights = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 7, 5)
        );
        trafficLights.setOpaque(false);

        trafficLights.add(createDot(new Color(255, 95, 86)));
        trafficLights.add(createDot(new Color(255, 189, 46)));
        trafficLights.add(createDot(new Color(39, 201, 63)));

        JLabel topIcon = new JLabel("▣     ▦");
        topIcon.setForeground(Color.LIGHT_GRAY);
        topIcon.setFont(new Font("Arial", Font.PLAIN, 17));
        topIcon.setHorizontalAlignment(JLabel.RIGHT);

        topBar.add(trafficLights, BorderLayout.WEST);
        topBar.add(topIcon, BorderLayout.EAST);

        main.add(topBar, BorderLayout.NORTH);

        // DISPLAY
        display = new JTextField("0");

        display.setFont(new Font("Arial", Font.PLAIN, 55));
        display.setForeground(Color.WHITE);
        display.setBackground(background);
        display.setHorizontalAlignment(JTextField.RIGHT);
        display.setEditable(false);
        display.setBorder(BorderFactory.createEmptyBorder(20, 5, 10, 5));

        main.add(display, BorderLayout.CENTER);

        // BUTTONS
        JPanel buttonPanel = new JPanel(new GridLayout(5, 4, 7, 7));
        buttonPanel.setOpaque(false);

        String[][] keys = {
            {"⌫", "C", "%", "÷"},
            {"7", "8", "9", "×"},
            {"4", "5", "6", "−"},
            {"1", "2", "3", "+"},
            {"±", "0", ".", "="}
        };

        for (String[] row : keys) {

            for (String key : row) {

                RoundButton button = new RoundButton(key);

                button.setFont(
                    new Font("Arial", Font.BOLD, 23)
                );

                if (key.equals("÷") ||
                    key.equals("×") ||
                    key.equals("−") ||
                    key.equals("+") ||
                    key.equals("=")) {

                    button.setBackground(orange);
                    button.setForeground(Color.WHITE);

                } else if (key.equals("C") ||
                           key.equals("⌫") ||
                           key.equals("%")) {

                    button.setBackground(lightGray);
                    button.setForeground(Color.WHITE);

                } else {

                    button.setBackground(gray);
                    button.setForeground(Color.WHITE);
                }

                button.addActionListener(
                    e -> handleButton(key)
                );

                buttonPanel.add(button);
            }
        }

        main.add(buttonPanel, BorderLayout.SOUTH);

        add(main);
        setVisible(true);
    }

    // TRAFFIC LIGHT DOTS
    private JLabel createDot(Color color) {

        JLabel dot = new JLabel("●");
        dot.setForeground(color);
        dot.setFont(new Font("Arial", Font.BOLD, 17));

        return dot;
    }

    // BUTTON ACTIONS
    private void handleButton(String value) {

        // NUMBER
        if (value.matches("[0-9]")) {

            if (newNumber ||
                display.getText().equals("Error") ||
                display.getText().equals("0")) {

                display.setText(value);
                newNumber = false;

            } else {

                display.setText(display.getText() + value);
            }
        }

        // DECIMAL
        else if (value.equals(".")) {

            if (newNumber) {

                display.setText("0.");
                newNumber = false;

            } else if (!display.getText().contains(".")) {

                display.setText(display.getText() + ".");
            }
        }

        // CLEAR
        else if (value.equals("C")) {

            display.setText("0");
            firstNumber = 0;
            operator = "";
            newNumber = true;
        }

        // BACKSPACE
        else if (value.equals("⌫")) {

            if (!newNumber &&
                !display.getText().equals("Error")) {

                String current = display.getText();

                if (current.length() > 1) {

                    display.setText(
                        current.substring(0, current.length() - 1)
                    );

                } else {

                    display.setText("0");
                    newNumber = true;
                }
            }
        }

        // POSITIVE / NEGATIVE
        else if (value.equals("±")) {

            double number = getCurrentNumber();

            if (number != 0) {
                display.setText(format(-number));
            }
        }

        // PERCENTAGE
        else if (value.equals("%")) {

            double number = getCurrentNumber();

            display.setText(format(number / 100));
            newNumber = true;
        }

        // OPERATORS
        else if ("÷×−+".contains(value) &&
                 value.length() == 1) {

            if (!operator.isEmpty() && !newNumber) {
                calculateResult();
            }

            firstNumber = getCurrentNumber();

            switch (value) {

                case "÷":
                    operator = "/";
                    break;

                case "×":
                    operator = "*";
                    break;

                case "−":
                    operator = "-";
                    break;

                case "+":
                    operator = "+";
                    break;
            }

            newNumber = true;
        }

        // EQUAL
        else if (value.equals("=")) {

            calculateResult();
        }
    }

    // CALCULATION
    private void calculateResult() {

        if (operator.isEmpty() || newNumber) {
            return;
        }

        double secondNumber = getCurrentNumber();

        try {

            double result = logic.calculate(
                firstNumber,
                secondNumber,
                operator
            );

            display.setText(format(result));

            firstNumber = result;
            operator = "";
            newNumber = true;

        } catch (ArithmeticException ex) {

            display.setText("Error");

            operator = "";
            newNumber = true;
        }
    }

    // GET CURRENT NUMBER
    private double getCurrentNumber() {

        return Double.parseDouble(display.getText());
    }

    // FORMAT RESULT
    private String format(double number) {

        if (!Double.isFinite(number)) {
            return "Error";
        }

        return BigDecimal.valueOf(number)
            .stripTrailingZeros()
            .toPlainString();
    }

    // CUSTOM ROUNDED BUTTON
    class RoundButton extends JButton {

        public RoundButton(String text) {

            super(text);

            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);

            setCursor(
                new Cursor(Cursor.HAND_CURSOR)
            );
        }

        @Override
        protected void paintComponent(Graphics g) {

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            Color color = getBackground();

            if (getModel().isPressed()) {
                color = color.darker();
            }

            g2.setColor(color);

            int size = Math.min(
                getWidth(),
                getHeight()
            );

            g2.fillOval(
                (getWidth() - size) / 2,
                (getHeight() - size) / 2,
                size,
                size
            );

            g2.dispose();

            super.paintComponent(g);
        }
    }
}
