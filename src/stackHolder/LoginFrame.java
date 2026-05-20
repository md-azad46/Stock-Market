import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class LoginFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginBtn, registerBtn;
    private JLabel messageLabel;

    public LoginFrame() {
        setTitle("Stock Trading Login");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(null);
        setLocationRelativeTo(null); // Center frame on screen

        JLabel userLabel = new JLabel("Username:");
        userLabel.setBounds(100, 80, 120, 30);
        add(userLabel);

        usernameField = new JTextField();
        usernameField.setBounds(240, 80, 220, 30);
        add(usernameField);

        JLabel passLabel = new JLabel("Password:");
        passLabel.setBounds(100, 140, 120, 30);
        add(passLabel);

        passwordField = new JPasswordField();
        passwordField.setBounds(240, 140, 220, 30);
        add(passwordField);

        messageLabel = new JLabel();
        messageLabel.setBounds(100, 200, 400, 30);
        messageLabel.setForeground(Color.RED);
        add(messageLabel);

        loginBtn = new JButton("Login");
        loginBtn.setBounds(100, 260, 150, 40);
        add(loginBtn);

        registerBtn = new JButton("Register");
        registerBtn.setBounds(310, 260, 150, 40);
        add(registerBtn);

        loginBtn.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword()).trim();

            if(username.isEmpty() || password.isEmpty()) {
                messageLabel.setText("Please enter username and password!");
                return;
            }

            User user = UserDAO.login(username, password); // replace with your DAO login
            if(user != null) {
                JOptionPane.showMessageDialog(null, "Login Successful!");
                dispose();
                if(user.getRole().equalsIgnoreCase("Stock Holder")) {
                    new StockHolderDashboard(user).setVisible(true);
                } else if (user.getRole().equalsIgnoreCase("Investor"))  {
                    new InvestorDashboard(user).setVisible(true);
                }
                else{
                    new AdminDashboard(user).setVisible(true);
                }
            } else {
                messageLabel.setText("Invalid credentials!");
            }
        });

        registerBtn.addActionListener(e -> new RegisterFrame().setVisible(true));
    }

    public static void main(String[] args) {
        new LoginFrame().setVisible(true);
    }
}
