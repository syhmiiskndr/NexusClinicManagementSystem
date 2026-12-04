package com.clinic.gui;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import com.clinic.model.*;
import com.clinic.dao.*;
import com.clinic.util.Session;

public class DashboardDesign extends JFrame {
    private JPanel contentPanel;
    private PatientDAO patientDAO;
    private DoctorDAO doctorDAO;
    private AppointmentDAO appointmentDAO;
    private PaymentDAO paymentDAO;
    private Color primaryColor = new Color(99, 102, 241);
    private Color backgroundColor = new Color(15, 23, 42);
    
    public DashboardDesign() {
        patientDAO = new PatientDAO();
        doctorDAO = new DoctorDAO();
        appointmentDAO = new AppointmentDAO();
        paymentDAO = new PaymentDAO();
        
        initComponents();
    }
    
    private void initComponents() {
        setTitle("Clinic Management System - Dashboard");
        setSize(1400, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // Main container
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(backgroundColor);
        
        // Sidebar
        JPanel sidebar = createSidebar();
        
        // Top bar
        JPanel topBar = createTopBar();
        
        // Content area
        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(backgroundColor);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Show dashboard by default
        showDashboard();
        
        mainPanel.add(sidebar, BorderLayout.WEST);
        mainPanel.add(topBar, BorderLayout.NORTH);
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        
        add(mainPanel);
        setVisible(true);
    }
    
    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(new Color(17, 24, 39));
        sidebar.setPreferredSize(new Dimension(250, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        
        // Logo/Title
        JPanel logoPanel = new JPanel();
        logoPanel.setBackground(new Color(17, 24, 39));
        logoPanel.setLayout(new FlowLayout(FlowLayout.CENTER));
        logoPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 30, 10));
        
        JLabel logoLabel = new JLabel("NEXUS CLINIC");
        logoLabel.setIcon(Icons.of("hospital", 26));
        logoLabel.setFont(new Font("Segoe UI Emoji", Font.BOLD, 24));
        logoLabel.setForeground(Color.WHITE);
        logoPanel.add(logoLabel);
        sidebar.add(logoPanel);
        
        // Menu items
        String[] menuItems = {"Dashboard", "Patients", "Doctors", "Appointments", "Payments"};
        String[] menuKeys = {"dashboard", "patients", "doctors", "appointments", "payments"};
        String[] menuIcons = {"dashboard", "patients", "doctor", "calendar", "card"};

        
        for (int i = 0; i < menuItems.length; i++) {
            final String key = menuKeys[i];
            JButton btn = createSidebarButton(menuItems[i]);
            btn.setIcon(Icons.of(menuIcons[i], 18));
            btn.setIconTextGap(10);
            btn.setFont(new Font("Segoe UI Emoji", Font.BOLD, 14));
            btn.setHorizontalAlignment(SwingConstants.CENTER);
            btn.setMargin(new Insets(10, 10, 10, 10));
            btn.setAlignmentX(Component.CENTER_ALIGNMENT);
            btn.addActionListener(e -> handleMenuClick(key));
            sidebar.add(btn);
            sidebar.add(Box.createRigidArea(new Dimension(0, 5)));
        }
        
        // Spacer
        sidebar.add(Box.createVerticalGlue());
        
        // Logout button
        JButton logoutBtn = createSidebarButton("Logout");
        logoutBtn.setIcon(Icons.of("logout", 18));
        logoutBtn.setFont(new Font("Segoe UI Emoji", Font.BOLD, 14));
        logoutBtn.setHorizontalAlignment(SwingConstants.CENTER);
        logoutBtn.setMargin(new Insets(10, 10, 10, 10));
        logoutBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        logoutBtn.setBackground(new Color(220, 38, 38));
        logoutBtn.addActionListener(e -> logout());
        sidebar.add(logoutBtn);
        sidebar.add(Box.createRigidArea(new Dimension(0, 20)));
        
        return sidebar;
    }
    
    private JButton createSidebarButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
        btn.setForeground(Color.WHITE);
        btn.setBackground(new Color(17, 24, 39));
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMaximumSize(new Dimension(250, 45));
        btn.setPreferredSize(new Dimension(250, 45));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 10));
        
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (!text.contains("Logout")) {
                    btn.setBackground(new Color(55, 65, 81));
                } else {
                    btn.setBackground(new Color(185, 28, 28));
                }
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                if (!text.contains("Logout")) {
                    btn.setBackground(new Color(17, 24, 39));
                } else {
                    btn.setBackground(new Color(220, 38, 38));
                }
            }
        });
        
        return btn;
    }
    
    private JPanel createTopBar() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(30, 41, 59));
        topBar.setPreferredSize(new Dimension(0, 70));
        topBar.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));
        
        JLabel titleLabel = new JLabel("Welcome, " + Session.getCurrentUser().getFullName());
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(new Color(241, 245, 249));
        
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rightPanel.setBackground(new Color(30, 41, 59));
        
        JLabel roleLabel = new JLabel("Role: " + Session.getCurrentUserRole());
        roleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        roleLabel.setForeground(new Color(148, 163, 184));
        roleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 20));
        
        JLabel timeLabel = new JLabel(java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm")));
        timeLabel.setIcon(Icons.of("clock", 15));
        timeLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 13));
        timeLabel.setForeground(new Color(148, 163, 184));
        
        
        rightPanel.add(roleLabel);
        rightPanel.add(timeLabel);
        
        topBar.add(titleLabel, BorderLayout.WEST);
        topBar.add(rightPanel, BorderLayout.EAST);
        
        return topBar;
    }
    
    private void handleMenuClick(String menu) {
        contentPanel.removeAll();
        
        switch (menu) {
            case "dashboard":
                showDashboard();
                break;
            case "patients":
                showPatients();
                break;
            case "doctors":
                showDoctors();
                break;
            case "appointments":
                showAppointments();
                break;
            case "payments":
                showPayments();
                break;
        }
        
        contentPanel.revalidate();
        contentPanel.repaint();
    }
    
    private void showDashboard() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(backgroundColor);
        
        // Title
        JLabel titleLabel = new JLabel("Dashboard Overview");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(new Color(241, 245, 249));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(titleLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 30)));
        
        // Stats cards
        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 20, 0));
        statsPanel.setBackground(backgroundColor);
        statsPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));
        statsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        statsPanel.add(createStatCard("Total Patients", String.valueOf(patientDAO.getAllPatients().size()), 
            "patients", new Color(59, 130, 246)));
        statsPanel.add(createStatCard("Total Doctors", String.valueOf(doctorDAO.getAllDoctors().size()), 
            "doctor", new Color(16, 185, 129)));
        statsPanel.add(createStatCard("Appointments", String.valueOf(appointmentDAO.getAllAppointments().size()), 
            "calendar", new Color(249, 115, 22)));
        statsPanel.add(createStatCard("Total Payments", "RM " + String.format("%.2f", calculateTotalRevenue()), 
            "money", new Color(168, 85, 247)));
        
        panel.add(statsPanel);
        panel.add(Box.createRigidArea(new Dimension(0, 30)));
        
        // Recent section
        JLabel recentLabel = new JLabel("Recent Appointments");
        recentLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        recentLabel.setForeground(new Color(241, 245, 249));
        recentLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(recentLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));
        
        // Recent appointments table
        String[] columns = {"ID", "Patient", "Doctor", "Date/Time", "Status"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable table = createStyledTable(model);
        
        List<Appointment> appointments = appointmentDAO.getAllAppointments();
        int count = Math.min(5, appointments.size());
        for (int i = 0; i < count; i++) {
            Appointment a = appointments.get(i);
            model.addRow(new Object[]{a.getAppointmentId(), a.getPatientName(), 
                a.getDoctorName(), a.getAppointmentDate(), a.getStatus()});
        }
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBackground(new Color(30, 41, 59));
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(scrollPane);
        
        contentPanel.add(panel);
    }
    
    private JPanel createStatCard(String title, String value, String icon, Color color) {
        JPanel card = new JPanel();
        card.setLayout(new BorderLayout(15, 15));
        card.setBackground(new Color(30, 41, 59));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(71, 85, 105), 1, true),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        JLabel iconLabel = new JLabel(Icons.of(icon, 36));
        iconLabel.setForeground(color);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 40));
        iconLabel.setOpaque(true);
        iconLabel.setBackground(new Color(color.getRed(), color.getGreen(), color.getBlue(), 30));
        iconLabel.setPreferredSize(new Dimension(70, 70));
        iconLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setBackground(new Color(30, 41, 59));
        
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        valueLabel.setForeground(new Color(241, 245, 249));
        valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        titleLabel.setForeground(new Color(148, 163, 184));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        rightPanel.add(valueLabel);
        rightPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        rightPanel.add(titleLabel);
        
        card.add(iconLabel, BorderLayout.WEST);
        card.add(rightPanel, BorderLayout.CENTER);
        
        return card;
    }
    
    private void showPatients() {
        JPanel panel = createCRUDPanel("Patients Management", "patient");
        contentPanel.add(panel);
    }
    
    private void showDoctors() {
        JPanel panel = createCRUDPanel("Doctors Management", "doctor");
        contentPanel.add(panel);
    }
    
    private void showAppointments() {
        JPanel panel = createCRUDPanel("Appointments Management", "appointment");
        contentPanel.add(panel);
    }
    
    private void showPayments() {
        JPanel panel = createCRUDPanel("Payments Management", "payment");
        contentPanel.add(panel);
    }
    
    private JPanel createCRUDPanel(String title, String type) {
        JPanel panel = new JPanel(new BorderLayout(0, 20));
        panel.setBackground(backgroundColor);
        
        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(backgroundColor);
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(new Color(241, 245, 249));
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBackground(backgroundColor);
        
        JButton addBtn = createModernButton("Add " + capitalize(type), primaryColor);
        addBtn.setIcon(Icons.of("add", 16));
        JButton editBtn = createModernButton("Edit " + capitalize(type), new Color(249, 115, 22));
        editBtn.setIcon(Icons.of("edit", 16));
        JButton refreshBtn = createModernButton("Refresh", new Color(107, 114, 128));
        refreshBtn.setIcon(Icons.of("refresh", 16));
        
        buttonPanel.add(addBtn);
        buttonPanel.add(editBtn);
        buttonPanel.add(refreshBtn);
        
        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(buttonPanel, BorderLayout.EAST);
        
        // Table
        JTable table;
        DefaultTableModel model;
        
        if (type.equals("patient")) {
            String[] columns = {"ID", "Name", "IC Number", "Phone", "Email", "Loyalty Points", "Status"};
            model = new DefaultTableModel(columns, 0);
            table = createStyledTable(model);
            loadPatientData(model);
            
            addBtn.addActionListener(e -> {
                new PatientDesign(this, null);
                loadPatientData(model);
            });
            
            editBtn.addActionListener(e -> {
                int selectedRow = table.getSelectedRow();
                if (selectedRow == -1) {
                    JOptionPane.showMessageDialog(this, "Please select a patient to edit!", 
                        "No Selection", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                
                int patientId = (int) table.getValueAt(selectedRow, 0);
                Patient patient = patientDAO.getPatientById(patientId);
                
                if (patient != null) {
                    new PatientDesign(this, patient);
                    loadPatientData(model);
                }
            });
            
            refreshBtn.addActionListener(e -> loadPatientData(model));
            
        } else if (type.equals("doctor")) {
            String[] columns = {"ID", "Name", "Specialization", "Phone", "Email", "Fee (RM)", "Status"};
            model = new DefaultTableModel(columns, 0);
            table = createStyledTable(model);
            loadDoctorData(model);
            
            addBtn.addActionListener(e -> {
                new DoctorDesign(this, null);
                loadDoctorData(model);
            });
            
            editBtn.addActionListener(e -> {
                int selectedRow = table.getSelectedRow();
                if (selectedRow == -1) {
                    JOptionPane.showMessageDialog(this, "Please select a doctor to edit!", 
                        "No Selection", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                
                int doctorId = (int) table.getValueAt(selectedRow, 0);
                Doctor doctor = doctorDAO.getDoctorById(doctorId);
                
                if (doctor != null) {
                    new DoctorDesign(this, doctor);
                    loadDoctorData(model);
                }
            });
            
            refreshBtn.addActionListener(e -> loadDoctorData(model));
            
        } else if (type.equals("appointment")) {
            String[] columns = {"ID", "Patient", "Doctor", "Date/Time", "Reason", "Status"};
            model = new DefaultTableModel(columns, 0);
            table = createStyledTable(model);
            loadAppointmentData(model);
            
            addBtn.addActionListener(e -> {
                new AppointmentDesign(this, null);
                loadAppointmentData(model);
            });
            
            editBtn.addActionListener(e -> {
                int selectedRow = table.getSelectedRow();
                if (selectedRow == -1) {
                    JOptionPane.showMessageDialog(this, "Please select an appointment to edit!", 
                        "No Selection", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                
                int appointmentId = (int) table.getValueAt(selectedRow, 0);
                List<Appointment> appointments = appointmentDAO.getAllAppointments();
                Appointment appointment = null;
                
                for (Appointment a : appointments) {
                    if (a.getAppointmentId() == appointmentId) {
                        appointment = a;
                        break;
                    }
                }
                
                if (appointment != null) {
                    new AppointmentDesign(this, appointment);
                    loadAppointmentData(model);
                }
            });
            
            refreshBtn.addActionListener(e -> loadAppointmentData(model));
            
        } else { // payment
            String[] columns = {"ID", "Appointment", "Amount", "Discount", "Final", "Method", "Status", "Date"};
            model = new DefaultTableModel(columns, 0);
            table = createStyledTable(model);
            loadPaymentData(model);
            
            addBtn.addActionListener(e -> {
                new PaymentDesign(this);
                loadPaymentData(model);
            });
            
            editBtn.setEnabled(false); // Payments typically shouldn't be edited
            
            refreshBtn.addActionListener(e -> loadPaymentData(model));
        }
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(71, 85, 105), 1));
        scrollPane.getViewport().setBackground(new Color(30, 41, 59));
        
        panel.add(headerPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JTable createStyledTable(DefaultTableModel model) {
        JTable table = new JTable(model) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(40);
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(51, 65, 85));
        table.setSelectionBackground(new Color(67, 56, 202));
        table.setSelectionForeground(new Color(241, 245, 249));
        
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(new Color(15, 23, 42));
        header.setForeground(new Color(203, 213, 225));
        header.setPreferredSize(new Dimension(0, 45));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(71, 85, 105)));
        
        return table;
    }
    
    private JButton createModernButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI Emoji", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(bgColor);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(160, 38));
        
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(bgColor.darker());
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(bgColor);
            }
        });
        
        return button;
    }
    
    private void loadPatientData(DefaultTableModel model) {
        model.setRowCount(0);
        for (Patient p : patientDAO.getAllPatients()) {
            model.addRow(new Object[]{p.getPatientId(), p.getName(), p.getIcNumber(), 
                p.getPhone(), p.getEmail() != null ? p.getEmail() : "-", 
                p.getLoyaltyPoints(), p.isActive() ? "Active" : "Inactive"});
        }
    }
    
    private void loadDoctorData(DefaultTableModel model) {
        model.setRowCount(0);
        for (Doctor d : doctorDAO.getAllDoctors()) {
            model.addRow(new Object[]{d.getDoctorId(), d.getName(), d.getSpecialization(), 
                d.getPhone(), d.getEmail() != null ? d.getEmail() : "-",
                d.getConsultationFee(), d.isActive() ? "Active" : "Inactive"});
        }
    }
    
    private void loadAppointmentData(DefaultTableModel model) {
        model.setRowCount(0);
        for (Appointment a : appointmentDAO.getAllAppointments()) {
            model.addRow(new Object[]{a.getAppointmentId(), a.getPatientName(), 
                a.getDoctorName(), a.getAppointmentDate(), 
                a.getReason() != null ? a.getReason() : "-", a.getStatus()});
        }
    }
    
    private void loadPaymentData(DefaultTableModel model) {
        model.setRowCount(0);
        for (Payment p : paymentDAO.getAllPayments()) {
            model.addRow(new Object[]{p.getPaymentId(), "#" + p.getAppointmentId(), 
                String.format("RM %.2f", p.getTotalAmount()),
                String.format("RM %.2f", p.getDiscountAmount()),
                String.format("RM %.2f", p.getFinalAmountPaid()),
                p.getPaymentMethod(), p.getPaymentStatus(), p.getPaymentDate()});
        }
    }
    
    private double calculateTotalRevenue() {
        double total = 0;
        for (Payment p : paymentDAO.getAllPayments()) {
            if (p.getPaymentStatus().equals("Completed")) {
                total += p.getFinalAmountPaid();
            }
        }
        return total;
    }
    
    private String capitalize(String str) {
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }
    
    private void logout() {
        int choice = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to logout?", "Confirm Logout", 
            JOptionPane.YES_NO_OPTION);
        
        if (choice == JOptionPane.YES_OPTION) {
            Session.logout();
            dispose();
            new LoginPageDesign();
        }
    }
}