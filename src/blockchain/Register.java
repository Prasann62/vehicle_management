package blockchain;

import java.awt.*;
import java.sql.*;
import javax.swing.*;

/**
 * User Registration Form
 * Allows new users to register with name, username, password, and secret key
 */
public class Register extends JFrame {

    private JPanel mainPanel;
    private JTextField nameField;
    private JTextField unameField;
    private JPasswordField passField;
    private JTextField skeyField;
    private JButton registerBtn;
    private JButton clearBtn;

    public Register() {
        initComponents();
    }

    private void initComponents() {
        setTitle("User Registration - Blockchain Trust");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(450, 400);
        setLocationRelativeTo(null);
        setResizable(false);

        // Main panel with gradient
        mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                GradientPaint gradient = new GradientPaint(0, 0, new Color(75, 0, 130), 
                                                            getWidth(), getHeight(), new Color(25, 25, 80));
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setLayout(null);

        // Title
        JLabel titleLabel = new JLabel("USER REGISTRATION");
        titleLabel.setFont(new Font("Times New Roman", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBounds(120, 20, 250, 30);
        mainPanel.add(titleLabel);

        // Name
        JLabel nameLabel = createLabel("Full Name:", 50, 80);
        mainPanel.add(nameLabel);
        nameField = createTextField(180, 80);
        mainPanel.add(nameField);

        // Username
        JLabel unameLabel = createLabel("Username:", 50, 130);
        mainPanel.add(unameLabel);
        unameField = createTextField(180, 130);
        mainPanel.add(unameField);

        // Password
        JLabel passLabel = createLabel("Password:", 50, 180);
        mainPanel.add(passLabel);
        passField = new JPasswordField();
        passField.setBounds(180, 180, 200, 35);
        passField.setFont(new Font("Arial", Font.PLAIN, 14));
        mainPanel.add(passField);

        // Secret Key
        JLabel skeyLabel = createLabel("Secret Key:", 50, 230);
        mainPanel.add(skeyLabel);
        skeyField = createTextField(180, 230);
        mainPanel.add(skeyField);

        // Buttons
        registerBtn = createButton("Register", 100, 300, new Color(0, 128, 0));
        registerBtn.addActionListener(e -> registerUser());
        mainPanel.add(registerBtn);

        clearBtn = createButton("Clear", 250, 300, new Color(178, 34, 34));
        clearBtn.addActionListener(e -> clearFields());
        mainPanel.add(clearBtn);

        add(mainPanel);
    }

    private JLabel createLabel(String text, int x, int y) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Times New Roman", Font.BOLD, 14));
        label.setForeground(Color.WHITE);
        label.setBounds(x, y, 120, 30);
        return label;
    }

    private JTextField createTextField(int x, int y) {
        JTextField field = new JTextField();
        field.setBounds(x, y, 200, 35);
        field.setFont(new Font("Arial", Font.PLAIN, 14));
        return field;
    }

    private JButton createButton(String text, int x, int y, Color bgColor) {
        JButton button = new JButton(text);
        button.setBounds(x, y, 100, 40);
        button.setFont(new Font("Times New Roman", Font.BOLD, 14));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    private void registerUser() {
        String name = nameField.getText().trim();
        String uname = unameField.getText().trim();
        String pass = new String(passField.getPassword());
        String skey = skeyField.getText().trim();

        // Validation
        if (name.isEmpty() || uname.isEmpty() || pass.isEmpty() || skey.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Please fill all fields!", 
                "Validation Error", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Connection con = Db.getConnection();
            String query = "INSERT INTO register (name, uname, pass, skey, s) VALUES (?, ?, ?, ?, 0)";
            PreparedStatement pst = con.prepareStatement(query);
            pst.setString(1, name);
            pst.setString(2, uname);
            pst.setString(3, pass);
            pst.setString(4, skey);
            
            int result = pst.executeUpdate();
            
            if (result > 0) {
                JOptionPane.showMessageDialog(this, 
                    "Registration successful!\nYou can now login.", 
                    "Success", 
                    JOptionPane.INFORMATION_MESSAGE);
                clearFields();
                this.dispose();
            }
        } catch (SQLException e) {
            if (e.getMessage().contains("Duplicate")) {
                JOptionPane.showMessageDialog(this, 
                    "Username already exists!", 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Database error: " + e.getMessage(), 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void clearFields() {
        nameField.setText("");
        unameField.setText("");
        passField.setText("");
        skeyField.setText("");
    }
}
