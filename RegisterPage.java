import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.*;

public class RegisterPage extends JFrame implements ActionListener {

    JTextField nameField, emailField, contactField;
    JPasswordField passwordField;
    JComboBox<String> roleBox;
    JButton registerBtn, backBtn;

    public RegisterPage() {

        setTitle("Register");
        setSize(350, 350);
        setLayout(new FlowLayout());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // ===== FIELDS =====
        add(new JLabel("Name:"));
        nameField = new JTextField(20);
        add(nameField);

        add(new JLabel("Email:"));
        emailField = new JTextField(20);
        add(emailField);

        add(new JLabel("Password:"));
        passwordField = new JPasswordField(20);
        add(passwordField);

        add(new JLabel("Contact:"));
        contactField = new JTextField(20);
        add(contactField);

        add(new JLabel("Role:"));
        roleBox = new JComboBox<>(new String[]{"Brand", "Influencer"});
        add(roleBox);

        // ===== BUTTONS =====
        registerBtn = new JButton("Register");
        backBtn = new JButton("Back");

        add(registerBtn);
        add(backBtn);

        registerBtn.addActionListener(this);
        backBtn.addActionListener(this);

        setVisible(true);
    }

    // ================= LOGIC (UNCHANGED) =================
    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == registerBtn) {

            String name = nameField.getText();
            String email = emailField.getText();
            String password = new String(passwordField.getPassword());
            String contact = contactField.getText();
            String role = (String) roleBox.getSelectedItem();

            if (name.isEmpty() || email.isEmpty() || password.isEmpty() || contact.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields!");
                return;
            }

            try {
                Connection conn = DBConnection.getConnection();

                String query = "INSERT INTO users(name, email, password, contact, role) VALUES (?, ?, ?, ?, ?)";
                PreparedStatement ps = conn.prepareStatement(query);

                ps.setString(1, name);
                ps.setString(2, email);
                ps.setString(3, password);
                ps.setString(4, contact);
                ps.setString(5, role);

                ps.executeUpdate();

                JOptionPane.showMessageDialog(this, "Registered Successfully!");

                conn.close();

                nameField.setText("");
                emailField.setText("");
                passwordField.setText("");
                contactField.setText("");

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        }

        if (e.getSource() == backBtn) {
            new LoginPage();
            dispose();
        }
    }
}