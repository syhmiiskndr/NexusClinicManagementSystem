package com.clinic.gui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import com.clinic.dao.UserDAO;
import com.clinic.model.User;
import com.clinic.util.Session;

public class LoginPageDesign extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JLabel statusLabel;
    private UserDAO userDAO;
    
    public LoginPageDesign() {
        userDAO = new UserDAO();
        initComponents();
    }
    
    private void initComponents() {
        setTitle("Clinic Management System - Login");
        setSize(1000, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setUndecorated(true);
        setShape(new RoundRectangle2D.Double(0, 0, 1000, 600, 30, 30));
        
        JPanel mainPanel = new JPanel(new GridLayout(1, 2));
        mainPanel.setBackground(Color.WHITE);
        
        // Left Panel - Image/Branding
        JPanel leftPanel = createLeftPanel();
        
        // Right Panel - Login Form
        JPanel rightPanel = createRightPanel();
        
        mainPanel.add(leftPanel);
        mainPanel.add(rightPanel);
        
        add(mainPanel);
        setVisible(true);
    }
    
    private JPanel createLeftPanel() {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                int w = getWidth();
                int h = getHeight();
                
                // Gradient background
                GradientPaint gp = new GradientPaint(0, 0, new Color(99, 102, 241), 0, h, new Color(139, 92, 246));
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, w, h);
            }
        };
        
        panel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(10, 0, 10, 0);
        
        // Icon
        JLabel iconLabel = new JLabel(Icons.of("hospital", 100));
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 100));
        iconLabel.setForeground(Color.WHITE);
        panel.add(iconLabel, gbc);
        
        // Title
        JLabel titleLabel = new JLabel("NEXUS CLINIC");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 48));
        titleLabel.setForeground(Color.WHITE);
        panel.add(titleLabel, gbc);
        
        // Subtitle
        JLabel subtitleLabel = new JLabel("Management System");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 24));
        subtitleLabel.setForeground(new Color(255, 255, 255, 200));
        panel.add(subtitleLabel, gbc);
        
        // Description
        JLabel descLabel = new JLabel("<html><center>Empowering superior patient care</center></html>");
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        descLabel.setForeground(new Color(255, 255, 255, 180));
        descLabel.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.insets = new Insets(30, 20, 10, 20);
        panel.add(descLabel, gbc);
        
        return panel;
    }
    
    private JPanel createRightPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 40, 5, 40);
        
        // Close button
        JButton closeBtn = new JButton(Icons.of("close", 18));
        closeBtn.setFont(new Font("Arial Emoji", Font.BOLD, 20));
        closeBtn.setForeground(new Color(107, 114, 128));
        closeBtn.setBorderPainted(false);
        closeBtn.setContentAreaFilled(false);
        closeBtn.setFocusPainted(false);
        closeBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        closeBtn.addActionListener(e -> System.exit(0));
        
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        topPanel.setBackground(Color.WHITE);
        topPanel.add(closeBtn);
        gbc.insets = new Insets(10, 40, 30, 40);
        panel.add(topPanel, gbc);
        
        // Welcome Text
        JLabel welcomeLabel = new JLabel("Welcome Back!");
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        welcomeLabel.setForeground(new Color(31, 41, 55));
        gbc.insets = new Insets(20, 40, 5, 40);
        panel.add(welcomeLabel, gbc);
        
        JLabel subtitleLabel = new JLabel("Please login to your account");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(107, 114, 128));
        gbc.insets = new Insets(0, 40, 30, 40);
        panel.add(subtitleLabel, gbc);
        
        // Username Field
        JLabel userLabel = new JLabel("Username");
        userLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        userLabel.setForeground(new Color(55, 65, 81));
        gbc.insets = new Insets(10, 40, 5, 40);
        panel.add(userLabel, gbc);
        
        usernameField = createStyledTextField("Enter your username");
        gbc.insets = new Insets(0, 40, 15, 40);
        panel.add(usernameField, gbc);
        
        // Password Field
        JLabel passLabel = new JLabel("Password");
        passLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        passLabel.setForeground(new Color(55, 65, 81));
        gbc.insets = new Insets(10, 40, 5, 40);
        panel.add(passLabel, gbc);
        
        passwordField = createStyledPasswordField("Enter your password");
        gbc.insets = new Insets(0, 40, 10, 40);
        panel.add(passwordField, gbc);
        
        // Status Label
        statusLabel = new JLabel(" ");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setForeground(new Color(239, 68, 68));
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.insets = new Insets(5, 40, 5, 40);
        panel.add(statusLabel, gbc);
        
        // Login Button
        loginButton = createStyledButton("Login");
        gbc.insets = new Insets(15, 40, 10, 40);
        panel.add(loginButton, gbc);
        
        // Info text
        //JLabel infoLabel = new JLabel("<html><center>Default credentials:<br/>Username: <b>admin</b> / Password: <b>admin123</b><br/>Username: <b>staff</b> / Password: <b>staff123</b></center></html>");
        //infoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        //infoLabel.setForeground(new Color(107, 114, 128));
        //infoLabel.setHorizontalAlignment(SwingConstants.CENTER);
       // gbc.insets = new Insets(20, 40, 20, 40);
       // panel.add(infoLabel, gbc);
        
        // Add action listeners
        loginButton.addActionListener(e -> performLogin());
        passwordField.addActionListener(e -> performLogin());
        
        return panel;
    }
    
    private JTextField createStyledTextField(String placeholder) {
        JTextField field = new JTextField(20) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty() && !isFocusOwner()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setColor(new Color(156, 163, 175));
                    g2.setFont(getFont().deriveFont(Font.ITALIC));
                    g2.drawString(placeholder, 15, 25);
                    g2.dispose();
                }
            }
        };
        field.setPreferredSize(new Dimension(300, 45));
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(209, 213, 219), 1, true),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        return field;
    }
    
    private JPasswordField createStyledPasswordField(String placeholder) {
        JPasswordField field = new JPasswordField(20) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getPassword().length == 0 && !isFocusOwner()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setColor(new Color(156, 163, 175));
                    g2.setFont(getFont().deriveFont(Font.ITALIC));
                    g2.drawString(placeholder, 15, 25);
                    g2.dispose();
                }
            }
        };
        field.setPreferredSize(new Dimension(300, 45));
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(209, 213, 219), 1, true),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        return field;
    }
    
    private JButton createStyledButton(String text) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                if (getModel().isPressed()) {
                    g2.setColor(new Color(79, 70, 229));
                } else if (getModel().isRollover()) {
                    g2.setColor(new Color(109, 102, 251));
                } else {
                    g2.setColor(new Color(99, 102, 241));
                }
                
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        
        button.setPreferredSize(new Dimension(300, 45));
        button.setFont(new Font("Segoe UI", Font.BOLD, 15));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        return button;
    }
    
    private void performLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        
        if (username.isEmpty() || password.isEmpty()) {
            statusLabel.setText("Please enter username and password");
            return;
        }
        
        loginButton.setEnabled(false);
        loginButton.setText("Logging in...");
        
        SwingWorker<User, Void> worker = new SwingWorker<User, Void>() {
            @Override
            protected User doInBackground() {
                return userDAO.authenticate(username, password);
            }
            
            @Override
            protected void done() {
                try {
                    User user = get();
                    if (user != null) {
                        Session.setCurrentUser(user);
                        statusLabel.setForeground(new Color(34, 197, 94));
                        statusLabel.setText("Login successful! Welcome " + user.getFullName());
                        
                        Timer timer = new Timer(1000, e -> {
                            dispose();
                            new DashboardDesign();
                        });
                        timer.setRepeats(false);
                        timer.start();
                    } else {
                        statusLabel.setForeground(new Color(239, 68, 68));
                        statusLabel.setText("Invalid username or password");
                        loginButton.setEnabled(true);
                        loginButton.setText("Login");
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    statusLabel.setText("Login error occurred");
                    loginButton.setEnabled(true);
                    loginButton.setText("Login");
                }
            }
        };
        
        worker.execute();
    }
    
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        SwingUtilities.invokeLater(() -> new LoginPageDesign());
    }
}