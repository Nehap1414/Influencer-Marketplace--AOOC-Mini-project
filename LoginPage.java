import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.*;

public class LoginPage extends JFrame implements ActionListener {

    private JTextField emailField;
    private JPasswordField passwordField;
    private JComboBox<String> roleBox;
    private JButton loginBtn, registerBtn;

    public LoginPage() {

        setTitle("Login");
        setSize(350, 250);
        setLayout(new GridLayout(5, 2, 10, 10)); // cleaner layout
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // UI Components
        emailField = new JTextField();
        passwordField = new JPasswordField();
        roleBox = new JComboBox<>(new String[]{"Brand", "Influencer"});
        loginBtn = new JButton("Login");
        registerBtn = new JButton("Register");

        add(new JLabel("Email:"));
        add(emailField);

        add(new JLabel("Password:"));
        add(passwordField);

        add(new JLabel("Role:"));
        add(roleBox);

        add(loginBtn);
        add(registerBtn);

        loginBtn.addActionListener(this);
        registerBtn.addActionListener(this);

        setLocationRelativeTo(null);
        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == loginBtn) {
            loginUser();
        } else {
            new RegisterPage();
            dispose();
        }
    }

    private void loginUser() {

        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();
        String role = (String) roleBox.getSelectedItem();

        if (email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Fill all fields!");
            return;
        }

        String query = "SELECT * FROM users WHERE email=? AND password=? AND role=?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, email);
            ps.setString(2, password);
            ps.setString(3, role);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                int id = rs.getInt("id");
                String name = rs.getString("name");

                JOptionPane.showMessageDialog(this, "Login Successful!");

                if (role.equalsIgnoreCase("Brand")) {
                    new BrandDashboard(id, name);
                } else {
                    new InfluencerDashboard(id, name);
                }

                dispose();

            } else {
                JOptionPane.showMessageDialog(this, "Invalid credentials!");
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    public static void main(String[] args) {
        new LoginPage();
    }
}