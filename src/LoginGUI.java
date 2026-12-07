
import javax.swing.*;
import java.awt.*;

public class LoginGUI extends JFrame {

    private final AuthService authService;
    private final ProductService productService;
    private final OrderService orderService;

    private JTextField loginField;
    private JPasswordField passwordField;

    private final Color background = new Color(25, 27, 35);
    private final Color panelColor = new Color(35, 38, 48);
    private final Color accent = new Color(75, 125, 255);
    private final Color textColor = new Color(235, 238, 245);

    public LoginGUI(
            AuthService authService,
            ProductService productService,
            OrderService orderService
    ) {
        this.authService = authService;
        this.productService = productService;
        this.orderService = orderService;

        setTitle("Online Store - Login");
        setSize(430, 390);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(background);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(background);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(25, 35, 25, 35));

        JLabel title = new JLabel("ONLINE STORE", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setForeground(textColor);

        JLabel subtitle = new JLabel("Welcome! Please login to continue.", SwingConstants.CENTER);
        subtitle.setFont(new Font("Arial", Font.PLAIN, 13));
        subtitle.setForeground(new Color(165, 170, 185));

        JPanel titlePanel = new JPanel(new GridLayout(2, 1, 5, 5));
        titlePanel.setBackground(background);
        titlePanel.add(title);
        titlePanel.add(subtitle);

        JPanel formPanel = new JPanel(new GridLayout(4, 1, 8, 8));
        formPanel.setBackground(background);

        JLabel loginLabel = createLabel("Login");
        loginField = new JTextField();
        styleField(loginField);

        JLabel passwordLabel = createLabel("Password");
        passwordField = new JPasswordField();
        styleField(passwordField);

        formPanel.add(loginLabel);
        formPanel.add(loginField);
        formPanel.add(passwordLabel);
        formPanel.add(passwordField);

        JButton loginButton = createButton("Login", accent);
        JButton registerButton = createButton("Register", panelColor);

        JPanel buttons = new JPanel(new GridLayout(1, 2, 12, 0));
        buttons.setBackground(background);
        buttons.add(loginButton);
        buttons.add(registerButton);

        mainPanel.add(titlePanel, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(buttons, BorderLayout.SOUTH);

        add(mainPanel);

        loginButton.addActionListener(e -> login());
        registerButton.addActionListener(e -> register());

        getRootPane().setDefaultButton(loginButton);
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, 13));
        label.setForeground(textColor);
        return label;
    }

    private JButton createButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    private void styleField(JTextField field) {
        field.setFont(new Font("Arial", Font.PLAIN, 15));
        field.setForeground(textColor);
        field.setBackground(panelColor);
        field.setCaretColor(Color.WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(65, 70, 85)),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
    }

    private void login() {
        try {
            String login = loginField.getText().trim();
            String password = new String(passwordField.getPassword());

            User user = authService.login(login, password);

            JOptionPane.showMessageDialog(this, "Welcome, " + user.getFullName());

            Runnable logoutAction = () -> {
                LoginGUI gui = new LoginGUI(
                        authService,
                        productService,
                        orderService
                );
                gui.setVisible(true);
            };

            dispose();

            if (user instanceof Admin) {
                StoreGUI gui = new StoreGUI(
                        productService,
                        orderService,
                        logoutAction
                );
                gui.setVisible(true);

            } else if (user instanceof Customer) {
                Customer customer = (Customer) user;

                CustomerGUI gui = new CustomerGUI(
                        productService,
                        orderService,
                        customer,
                        logoutAction
                );

                gui.setVisible(true);
            }

        } catch (AppException e) {
            JOptionPane.showMessageDialog(
                    this, e.getMessage(), "Login error", JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void register() {
        JTextField login = new JTextField();
        JPasswordField password = new JPasswordField();
        JTextField fullName = new JTextField();
        JTextField phone = new JTextField();
        JTextField address = new JTextField();

        Object[] fields = {
                "Login:", login,
                "Password:", password,
                "Full name:", fullName,
                "Phone:", phone,
                "Address:", address
        };

        int result = JOptionPane.showConfirmDialog(
                this, fields, "Customer Registration", JOptionPane.OK_CANCEL_OPTION
        );

        if (result == JOptionPane.OK_OPTION) {
            try {
                authService.register(
                        login.getText().trim(),
                        new String(password.getPassword()),
                        fullName.getText().trim(),
                        phone.getText().trim(),
                        address.getText().trim()
                );

                JOptionPane.showMessageDialog(
                        this, "Registration successful! You can now login."
                );

            } catch (AppException e) {
                JOptionPane.showMessageDialog(
                        this, e.getMessage(), "Registration error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }
}
