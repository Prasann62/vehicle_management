package blockchain;

import java.awt.*;
import java.sql.*;
import javax.swing.*;

/**
 * User Login Form
 * Authenticates users with username, password, and secret key
 */
public class Login extends JFrame {

    private JPanel mainPanel;
    private JTextField unameField;
    private JPasswordField passField;
    private JTextField skeyField;
    private JButton loginBtn;

    public Login() {
        initComponents();
    }

    private void initComponents() {
        setTitle("Login - Blockchain Trust Management");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(450, 350);
        setLocationRelativeTo(null);
        setResizable(false);

        // Main panel
        mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                GradientPaint gradient = new GradientPaint(0, 0, new Color(70, 70, 150), 
                                                            getWidth(), getHeight(), new Color(30, 30, 80));
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setLayout(null);

        // Title
        JLabel titleLabel = new JLabel("INTEGRATING BLOCKCHAIN");
        titleLabel.setFont(new Font("Times New Roman", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBounds(95, 25, 300, 30);
        mainPanel.add(titleLabel);

        // Username
        JLabel unameLabel = createLabel("Username:", 70, 90);
        mainPanel.add(unameLabel);
        unameField = createTextField(180, 90);
        mainPanel.add(unameField);

        // Password
        JLabel passLabel = createLabel("Password:", 70, 145);
        mainPanel.add(passLabel);
        passField = new JPasswordField();
        passField.setBounds(180, 145, 180, 40);
        passField.setFont(new Font("Arial", Font.PLAIN, 14));
        mainPanel.add(passField);

        // Secret Key
        JLabel skeyLabel = createLabel("Secret Key:", 70, 200);
        mainPanel.add(skeyLabel);
        skeyField = createTextField(180, 200);
        mainPanel.add(skeyField);

        // Login button
        loginBtn = new JButton("Login");
        loginBtn.setBounds(170, 270, 100, 40);
        loginBtn.setFont(new Font("Times New Roman", Font.BOLD, 16));
        loginBtn.setBackground(new Color(139, 0, 0));
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setFocusPainted(false);
        loginBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginBtn.addActionListener(e -> authenticateUser());
        mainPanel.add(loginBtn);

        add(mainPanel);
    }

    private JLabel createLabel(String text, int x, int y) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Times New Roman", Font.BOLD, 15));
        label.setForeground(Color.WHITE);
        label.setBounds(x, y, 100, 30);
        return label;
    }

    private JTextField createTextField(int x, int y) {
        JTextField field = new JTextField();
        field.setBounds(x, y, 180, 40);
        field.setFont(new Font("Arial", Font.PLAIN, 14));
        return field;
    }

    private void authenticateUser() {
        String uname = unameField.getText().trim();
        String pass = new String(passField.getPassword());
        String skey = skeyField.getText().trim();

        // Validation
        if (uname.isEmpty() || pass.isEmpty() || skey.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Please fill all fields!", 
                "Validation Error", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Connection con = Db.getConnection();
            
            // Use prepared statement to prevent SQL injection
            String query = "SELECT * FROM register WHERE uname = ?";
            PreparedStatement pst = con.prepareStatement(query);
            pst.setString(1, uname);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                String dbPass = rs.getString("pass");
                String dbSkey = rs.getString("skey");

                if (pass.equals(dbPass) && skey.equals(dbSkey)) {
                    // Update status to active
                    String updateQuery = "UPDATE register SET s = 1 WHERE uname = ?";
                    PreparedStatement updatePst = con.prepareStatement(updateQuery);
                    updatePst.setString(1, uname);
                    updatePst.executeUpdate();

                    JOptionPane.showMessageDialog(this, 
                        "Login successful!\nNode activated.", 
                        "Welcome", 
                        JOptionPane.INFORMATION_MESSAGE);
                    
                    this.dispose();
                    new Home().setVisible(true);
                } else {
                    JOptionPane.showMessageDialog(this, 
                        "Invalid password or secret key!", 
                        "Authentication Failed", 
                        JOptionPane.ERROR_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Username not found!", 
                    "Authentication Failed", 
                    JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, 
                "Database error: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
}
