package blockchain;

import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;

/**
 * Home Dashboard
 * Displays node status and registered users with their activation status
 */
public class Home extends JFrame {

    private JPanel mainPanel;
    private JTable userTable;
    private DefaultTableModel tableModel;
    private JLabel[] nodeLabels;
    private JLabel[] nodeStatusLabels;
    private JLabel activeCountLabel;
    private JButton refreshBtn;

    public Home() {
        initComponents();
        loadData();
    }

    private void initComponents() {
        setTitle("Node Dashboard - Blockchain Trust VANET");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(750, 650);
        setLocationRelativeTo(null);
        setResizable(false);

        // Main panel
        mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                GradientPaint gradient = new GradientPaint(0, 0, new Color(144, 238, 144), 
                                                            getWidth(), getHeight(), new Color(34, 139, 34));
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setLayout(null);

        // Title
        JLabel titleLabel = new JLabel("VANET NODE DASHBOARD");
        titleLabel.setFont(new Font("Times New Roman", Font.BOLD, 24));
        titleLabel.setForeground(new Color(0, 50, 0));
        titleLabel.setBounds(230, 15, 350, 30);
        mainPanel.add(titleLabel);

        // Refresh button and active count
        refreshBtn = new JButton("Refresh");
        refreshBtn.setBounds(30, 60, 100, 35);
        refreshBtn.setFont(new Font("Times New Roman", Font.BOLD, 14));
        refreshBtn.setBackground(new Color(255, 0, 255));
        refreshBtn.setForeground(Color.WHITE);
        refreshBtn.addActionListener(e -> loadData());
        mainPanel.add(refreshBtn);

        JLabel activeLabel = new JLabel("Active Nodes:");
        activeLabel.setFont(new Font("Times New Roman", Font.BOLD, 14));
        activeLabel.setBounds(160, 65, 100, 25);
        mainPanel.add(activeLabel);

        activeCountLabel = new JLabel("0");
        activeCountLabel.setFont(new Font("Times New Roman", Font.BOLD, 18));
        activeCountLabel.setForeground(new Color(0, 100, 0));
        activeCountLabel.setBounds(270, 65, 50, 25);
        mainPanel.add(activeCountLabel);

        // User table
        String[] columns = {"S.No", "Username", "Node Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        userTable = new JTable(tableModel);
        userTable.setFont(new Font("Arial", Font.PLAIN, 14));
        userTable.setRowHeight(30);
        userTable.getTableHeader().setFont(new Font("Times New Roman", Font.BOLD, 14));
        userTable.getTableHeader().setBackground(new Color(50, 50, 100));
        userTable.getTableHeader().setForeground(Color.WHITE);
        
        // Center align
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < userTable.getColumnCount(); i++) {
            userTable.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        JScrollPane scrollPane = new JScrollPane(userTable);
        scrollPane.setBounds(50, 110, 650, 200);
        mainPanel.add(scrollPane);

        // Node visualization panel
        JPanel nodePanel = new JPanel();
        nodePanel.setLayout(null);
        nodePanel.setOpaque(false);
        nodePanel.setBounds(50, 330, 650, 280);
        
        JLabel nodesTitle = new JLabel("NETWORK NODES VISUALIZATION");
        nodesTitle.setFont(new Font("Times New Roman", Font.BOLD, 16));
        nodesTitle.setBounds(200, 0, 300, 25);
        nodePanel.add(nodesTitle);

        // Create 4 node displays
        nodeLabels = new JLabel[4];
        nodeStatusLabels = new JLabel[4];
        int[][] positions = {{80, 50}, {280, 50}, {80, 150}, {280, 150}};
        
        for (int i = 0; i < 4; i++) {
            // Node circle
            nodeLabels[i] = createNodeLabel(i + 1, positions[i][0], positions[i][1]);
            nodePanel.add(nodeLabels[i]);
            
            // Status indicator
            nodeStatusLabels[i] = new JLabel("●");
            nodeStatusLabels[i].setFont(new Font("Arial", Font.BOLD, 30));
            nodeStatusLabels[i].setForeground(Color.GRAY);
            nodeStatusLabels[i].setBounds(positions[i][0] + 100, positions[i][1] + 20, 40, 40);
            nodePanel.add(nodeStatusLabels[i]);
        }
        
        // Legend
        JLabel legendActive = new JLabel("● Active");
        legendActive.setFont(new Font("Arial", Font.BOLD, 12));
        legendActive.setForeground(new Color(0, 200, 0));
        legendActive.setBounds(480, 80, 80, 20);
        nodePanel.add(legendActive);
        
        JLabel legendInactive = new JLabel("● Inactive");
        legendInactive.setFont(new Font("Arial", Font.BOLD, 12));
        legendInactive.setForeground(Color.GRAY);
        legendInactive.setBounds(480, 110, 80, 20);
        nodePanel.add(legendInactive);

        mainPanel.add(nodePanel);
        add(mainPanel);
    }

    private JLabel createNodeLabel(int nodeNum, int x, int y) {
        JLabel label = new JLabel("Node " + nodeNum, SwingConstants.CENTER);
        label.setFont(new Font("Times New Roman", Font.BOLD, 14));
        label.setBounds(x, y, 80, 60);
        label.setOpaque(true);
        label.setBackground(new Color(100, 150, 200));
        label.setForeground(Color.WHITE);
        label.setBorder(BorderFactory.createLineBorder(new Color(50, 100, 150), 3));
        return label;
    }

    private void loadData() {
        try {
            Connection con = Db.getConnection();
            Statement st = con.createStatement();
            
            // Clear table
            tableModel.setRowCount(0);
            
            // Reset node visuals
            for (int i = 0; i < 4; i++) {
                nodeStatusLabels[i].setForeground(Color.GRAY);
                nodeLabels[i].setBackground(new Color(100, 150, 200));
            }
            
            // Get all users
            String query = "SELECT * FROM register ORDER BY id";
            ResultSet rs = st.executeQuery(query);
            
            int count = 0;
            int activeCount = 0;
            int nodeIndex = 0;
            
            while (rs.next()) {
                count++;
                String uname = rs.getString("uname");
                int status = rs.getInt("s");
                String statusText = (status == 1) ? "Ready" : "Not Ready";
                
                // Add to table
                tableModel.addRow(new Object[]{count, uname, statusText});
                
                // Update node visualization (for first 4 users)
                if (nodeIndex < 4) {
                    if (status == 1) {
                        nodeStatusLabels[nodeIndex].setForeground(new Color(0, 200, 0));
                        nodeLabels[nodeIndex].setBackground(new Color(50, 200, 100));
                        activeCount++;
                    }
                    nodeIndex++;
                }
            }
            
            activeCountLabel.setText(String.valueOf(activeCount));
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, 
                "Error loading data: " + e.getMessage(), 
                "Database Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
}
