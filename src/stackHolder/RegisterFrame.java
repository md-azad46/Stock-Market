import javax.swing.*;
import java.awt.*;

public class RegisterFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JComboBox<String> roleBox;
    private JButton registerBtn;
    private JLabel messageLabel;

    public RegisterFrame() {
        setTitle("Register New User");
        setSize(600, 400);
        setLayout(null);
        setLocationRelativeTo(null); // center frame

        // ===== Username =====
        JLabel userLabel = new JLabel("Username:");
        userLabel.setBounds(100, 80, 120, 30);
        add(userLabel);

        usernameField = new JTextField();
        usernameField.setBounds(240, 80, 220, 30);
        add(usernameField);

        // ===== Password =====
        JLabel passLabel = new JLabel("Password:");
        passLabel.setBounds(100, 140, 120, 30);
        add(passLabel);

        passwordField = new JPasswordField();
        passwordField.setBounds(240, 140, 220, 30);
        add(passwordField);

        // ===== Role =====
        JLabel roleLabel = new JLabel("Role:");
        roleLabel.setBounds(100, 200, 120, 30);
        add(roleLabel);

        // Add Investor role along with Stock Holder
        roleBox = new JComboBox<>(new String[]{"Stock Holder", "Investor"});
        roleBox.setBounds(240, 200, 220, 30);
        add(roleBox);

        // ===== Message Label =====
        messageLabel = new JLabel();
        messageLabel.setBounds(100, 240, 400, 30);
        messageLabel.setForeground(Color.RED);
        add(messageLabel);

        // ===== Register Button =====
        registerBtn = new JButton("Register");
        registerBtn.setBounds(240, 300, 150, 40);
        add(registerBtn);

        // ===== Button Action =====
        registerBtn.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword()).trim();
            String role = roleBox.getSelectedItem().toString();

            if(username.isEmpty() || password.isEmpty()) {
                messageLabel.setText("Please fill all fields!");
                return;
            }

            // Call UserDAO to register user
            boolean success = UserDAO.registerUser(new User(0, username, password, role));
            if(success) {
                JOptionPane.showMessageDialog(null, "User Registered Successfully!");
                dispose();
            } else {
                messageLabel.setText("Error: Username may already exist!");
            }
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new RegisterFrame().setVisible(true));
    }
}
