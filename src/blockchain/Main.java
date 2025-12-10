package blockchain;

import java.awt.*;
import java.sql.*;
import javax.swing.*;

/**
 * Main Entry Point
 * Displays the main menu with Register, Login, and TurnOff options
 */
public class Main extends JFrame {

    private JPanel mainPanel;
    private JLabel titleLabel;
    private JLabel backgroundLabel;
    private JButton registerBtn;
    private JButton loginBtn;
    private JButton turnOffBtn;
    private JButton homeBtn;

    public Main() {
        initComponents();
    }

    private void initComponents() {
        setTitle("Blockchain Trust Management - VANET");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(450, 350);
        setLocationRelativeTo(null);
        setResizable(false);

        // Main panel with gradient background
        mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                GradientPaint gradient = new GradientPaint(0, 0, new Color(25, 25, 112), 
                                                            getWidth(), getHeight(), new Color(0, 0, 50));
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setLayout(null);

        // Title
        titleLabel = new JLabel("DECENTRALIZED TRUST MANAGEMENT");
        titleLabel.setFont(new Font("Times New Roman", Font.BOLD, 20));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBounds(50, 30, 400, 30);
        mainPanel.add(titleLabel);

        JLabel subtitleLabel = new JLabel("WSN Using Blockchain");
        subtitleLabel.setFont(new Font("Times New Roman", Font.ITALIC, 16));
        subtitleLabel.setForeground(new Color(200, 200, 255));
        subtitleLabel.setBounds(140, 60, 200, 25);
        mainPanel.add(subtitleLabel);

        // Buttons
        registerBtn = createStyledButton("Register", 50, 130);
        registerBtn.addActionListener(e -> {
            new Register().setVisible(true);
        });
        mainPanel.add(registerBtn);

        loginBtn = createStyledButton("Login", 170, 130);
        loginBtn.addActionListener(e -> {
            new Login().setVisible(true);
        });
        mainPanel.add(loginBtn);

        turnOffBtn = createStyledButton("Turn Off", 290, 130);
        turnOffBtn.addActionListener(e -> turnOffAllNodes());
        mainPanel.add(turnOffBtn);

        homeBtn = createStyledButton("Dashboard", 170, 200);
        homeBtn.addActionListener(e -> {
            new Home().setVisible(true);
        });
        mainPanel.add(homeBtn);

        // Info label
        JLabel infoLabel = new JLabel("VANET Security System v1.0");
        infoLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        infoLabel.setForeground(new Color(150, 150, 200));
        infoLabel.setBounds(150, 280, 200, 20);
        mainPanel.add(infoLabel);

        add(mainPanel);
    }

    private JButton createStyledButton(String text, int x, int y) {
        JButton button = new JButton(text);
        button.setBounds(x, y, 100, 45);
        button.setFont(new Font("Times New Roman", Font.BOLD, 14));
        button.setBackground(new Color(138, 43, 226));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createRaisedBevelBorder());
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(148, 0, 211));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(138, 43, 226));
            }
        });
        
        return button;
    }

    private void turnOffAllNodes() {
        try {
            Connection con = Db.getConnection();
            Statement st = con.createStatement();
            String query = "UPDATE register SET s = 0";
            int result = st.executeUpdate(query);
            
            if (result > 0) {
                JOptionPane.showMessageDialog(this, 
                    "All nodes turned off successfully!", 
                    "Success", 
                    JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Error: " + e.getMessage(), 
                "Database Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            new Main().setVisible(true);
        });
    }
}
