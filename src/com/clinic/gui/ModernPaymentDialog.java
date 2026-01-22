package com.clinic.gui;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.util.List;
import java.util.UUID;
import com.clinic.model.*;
import com.clinic.dao.*;
import com.clinic.util.Session;

public class ModernPaymentDialog extends JDialog {
    private JComboBox<Appointment> appointmentCombo;
    private JTextField amountField, pointsField, discountField, finalAmountField, transactionField;
    private JComboBox<String> methodCombo, statusCombo;
    private JTextArea detailsArea;
    private JLabel patientInfoLabel, doctorInfoLabel, loyaltyPointsLabel;
    private PaymentDAO paymentDAO;
    private AppointmentDAO appointmentDAO;
    private PatientDAO patientDAO;
    private DoctorDAO doctorDAO;
    private Patient selectedPatient;
    private Doctor selectedDoctor;
    
    public ModernPaymentDialog(Frame parent) {
        super(parent, "💳 Process Payment", true);
        paymentDAO = new PaymentDAO();
        appointmentDAO = new AppointmentDAO();
        patientDAO = new PatientDAO();
        doctorDAO = new DoctorDAO();
        
        setSize(900, 700);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());
        
        JPanel mainPanel = new JPanel(new BorderLayout(0, 20));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));
        mainPanel.setBackground(new Color(249, 250, 251));
        
        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(249, 250, 251));
        
        JLabel headerLabel = new JLabel("💳 Process New Payment");
        headerLabel.setFont(new Font("Segoe UI Emoji", Font.BOLD, 26));
        headerLabel.setForeground(new Color(31, 41, 55));
        headerPanel.add(headerLabel, BorderLayout.WEST);
        
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        
        // Content panel with two columns
        JPanel contentPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        contentPanel.setBackground(new Color(249, 250, 251));
        
        // Left panel - Payment details
        JPanel leftPanel = createLeftPanel();
        
        // Right panel - Summary & calculation
        JPanel rightPanel = createRightPanel();
        
        contentPanel.add(leftPanel);
        contentPanel.add(rightPanel);
        
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBackground(new Color(249, 250, 251));
        
        JButton processBtn = createStyledButton("✓ Process Payment", new Color(34, 197, 94));
        JButton cancelBtn = createStyledButton("✕ Cancel", new Color(156, 163, 175));
        
        processBtn.addActionListener(e -> processPayment());
        cancelBtn.addActionListener(e -> dispose());
        
        buttonPanel.add(cancelBtn);
        buttonPanel.add(processBtn);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
        setVisible(true);
    }
    
    private JPanel createLeftPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(229, 231, 235), 1, true),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)));
        
        // Title
        JLabel titleLabel = new JLabel("Payment Information");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(new Color(31, 41, 55));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(titleLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        // Appointment selection
        JLabel apptLabel = new JLabel("Select Appointment *");
        apptLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        apptLabel.setForeground(new Color(55, 65, 81));
        apptLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(apptLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 8)));
        
        appointmentCombo = new JComboBox<>();
        loadUnpaidAppointments();
        appointmentCombo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        appointmentCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        appointmentCombo.setBackground(Color.WHITE);
        appointmentCombo.addActionListener(e -> updateAppointmentInfo());
        panel.add(appointmentCombo);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        // Patient & Doctor Info Panel
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBackground(new Color(243, 244, 246));
        infoPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        infoPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        patientInfoLabel = new JLabel("Patient: Not selected");
        patientInfoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        patientInfoLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoPanel.add(patientInfoLabel);
        infoPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        
        doctorInfoLabel = new JLabel("Doctor: Not selected");
        doctorInfoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        doctorInfoLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoPanel.add(doctorInfoLabel);
        infoPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        
        loyaltyPointsLabel = new JLabel("Available Loyalty Points: 0");
        loyaltyPointsLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        loyaltyPointsLabel.setForeground(new Color(168, 85, 247));
        loyaltyPointsLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        infoPanel.add(loyaltyPointsLabel);
        
        panel.add(infoPanel);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        // Amount field
        addFormField(panel, "Consultation Amount (RM) *", amountField = createStyledTextField());
        amountField.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                calculateFinalAmount();
            }
        });
        
        // Points to redeem
        addFormField(panel, "Loyalty Points to Redeem", pointsField = createStyledTextField());
        pointsField.setText("0");
        pointsField.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                calculateFinalAmount();
            }
        });
        
        // Additional discount
        addFormField(panel, "Additional Discount (RM)", discountField = createStyledTextField());
        discountField.setText("0");
        discountField.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                calculateFinalAmount();
            }
        });
        
        // Payment method
        JLabel methodLabel = new JLabel("Payment Method *");
        methodLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        methodLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(methodLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 8)));
        
        methodCombo = new JComboBox<>(new String[]{"Cash", "Credit Card", "Debit Card", "Online Banking", "E-Wallet"});
        methodCombo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        methodCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        methodCombo.setBackground(Color.WHITE);
        panel.add(methodCombo);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));
        
        // Payment status
        JLabel statusLabel = new JLabel("Payment Status");
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        statusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(statusLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 8)));
        
        statusCombo = new JComboBox<>(new String[]{"Completed", "Pending", "Failed"});
        statusCombo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        statusCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        statusCombo.setBackground(Color.WHITE);
        panel.add(statusCombo);
        
        return panel;
    }
    
    private JPanel createRightPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(229, 231, 235), 1, true),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)));
        
        // Title
        JLabel titleLabel = new JLabel("Payment Summary");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(new Color(31, 41, 55));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(titleLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 25)));
        
        // Calculation breakdown panel
        JPanel calcPanel = new JPanel();
        calcPanel.setLayout(new BoxLayout(calcPanel, BoxLayout.Y_AXIS));
        calcPanel.setBackground(new Color(249, 250, 251));
        calcPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        calcPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        addSummaryRow(calcPanel, "Consultation Fee:", "RM 0.00", false);
        addSummaryRow(calcPanel, "Points Discount:", "- RM 0.00", false);
        addSummaryRow(calcPanel, "Additional Discount:", "- RM 0.00", false);
        
        calcPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        JSeparator separator = new JSeparator();
        separator.setMaximumSize(new Dimension(Integer.MAX_VALUE, 2));
        calcPanel.add(separator);
        calcPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        
        panel.add(calcPanel);
        
        // Final amount (large)
        JPanel finalPanel = new JPanel();
        finalPanel.setLayout(new BoxLayout(finalPanel, BoxLayout.Y_AXIS));
        finalPanel.setBackground(new Color(239, 246, 255));
        finalPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        finalPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel finalLabel = new JLabel("Total Amount to Pay");
        finalLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        finalLabel.setForeground(new Color(55, 65, 81));
        finalLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        finalAmountField = new JTextField("RM 0.00");
        finalAmountField.setFont(new Font("Segoe UI", Font.BOLD, 36));
        finalAmountField.setForeground(new Color(37, 99, 235));
        finalAmountField.setHorizontalAlignment(JTextField.CENTER);
        finalAmountField.setEditable(false);
        finalAmountField.setBorder(null);
        finalAmountField.setBackground(new Color(239, 246, 255));
        finalAmountField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        
        finalPanel.add(finalLabel);
        finalPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        finalPanel.add(finalAmountField);
        
        panel.add(finalPanel);
        panel.add(Box.createRigidArea(new Dimension(0, 25)));
        
        // Transaction ID
        JLabel txnLabel = new JLabel("Transaction ID");
        txnLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        txnLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(txnLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 8)));
        
        transactionField = createStyledTextField();
        transactionField.setText(generateTransactionId());
        transactionField.setEditable(false);
        panel.add(transactionField);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        // Notes area
        JLabel notesLabel = new JLabel("Additional Notes (Optional)");
        notesLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        notesLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(notesLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 8)));
        
        detailsArea = new JTextArea(4, 20);
        detailsArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        detailsArea.setLineWrap(true);
        detailsArea.setWrapStyleWord(true);
        detailsArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(209, 213, 219), 1),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        
        JScrollPane scrollPane = new JScrollPane(detailsArea);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(209, 213, 219), 1));
        scrollPane.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(scrollPane);
        
        panel.add(Box.createVerticalGlue());
        
        return panel;
    }
    
    private void addFormField(JPanel panel, String labelText, JTextField field) {
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(new Color(55, 65, 81));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(label);
        panel.add(Box.createRigidArea(new Dimension(0, 8)));
        panel.add(field);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));
    }
    
    private void addSummaryRow(JPanel panel, String label, String value, boolean isBold) {
        JPanel row = new JPanel(new BorderLayout());
        row.setBackground(new Color(249, 250, 251));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 25));
        
        JLabel lblLabel = new JLabel(label);
        lblLabel.setFont(new Font("Segoe UI", isBold ? Font.BOLD : Font.PLAIN, 14));
        
        JLabel valLabel = new JLabel(value);
        valLabel.setFont(new Font("Segoe UI", isBold ? Font.BOLD : Font.PLAIN, 14));
        
        row.add(lblLabel, BorderLayout.WEST);
        row.add(valLabel, BorderLayout.EAST);
        panel.add(row);
        panel.add(Box.createRigidArea(new Dimension(0, 8)));
    }
    
    private JTextField createStyledTextField() {
        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(209, 213, 219), 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        return field;
    }
    
    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI Emoji", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(180, 42));
        
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(color.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(color);
            }
        });
        
        return button;
    }
    
    private void loadUnpaidAppointments() {
        appointmentCombo.removeAllItems();
        List<Appointment> appointments = appointmentDAO.getAllAppointments();
        
        for (Appointment appt : appointments) {
            // Check if payment exists
            Payment existingPayment = paymentDAO.getPaymentByAppointmentId(appt.getAppointmentId());
            if (existingPayment == null) {
                appointmentCombo.addItem(appt);
            }
        }
    }
    
    private void updateAppointmentInfo() {
        Appointment selected = (Appointment) appointmentCombo.getSelectedItem();
        if (selected != null) {
            selectedPatient = patientDAO.getPatientById(selected.getPatientId());
            selectedDoctor = doctorDAO.getDoctorById(selected.getDoctorId());
            
            patientInfoLabel.setText("Patient: " + selectedPatient.getName() + " (IC: " + selectedPatient.getIcNumber() + ")");
            doctorInfoLabel.setText("Doctor: " + selectedDoctor.getName() + " - " + selectedDoctor.getSpecialization());
            loyaltyPointsLabel.setText("Available Loyalty Points: " + selectedPatient.getLoyaltyPoints() + " points");
            
            // Set consultation fee from doctor
            if (selectedDoctor.getConsultationFee() > 0) {
                amountField.setText(String.valueOf(selectedDoctor.getConsultationFee()));
                calculateFinalAmount();
            }
        }
    }
    
    private void calculateFinalAmount() {
        try {
            double amount = Double.parseDouble(amountField.getText().isEmpty() ? "0" : amountField.getText());
            int points = Integer.parseInt(pointsField.getText().isEmpty() ? "0" : pointsField.getText());
            double discount = Double.parseDouble(discountField.getText().isEmpty() ? "0" : discountField.getText());
            
            // Validate points
            if (selectedPatient != null && points > selectedPatient.getLoyaltyPoints()) {
                points = selectedPatient.getLoyaltyPoints();
                pointsField.setText(String.valueOf(points));
            }
            
            // Calculate discount from points (1 point = RM 0.10)
            double pointsDiscount = points * 0.10;
            double totalDiscount = pointsDiscount + discount;
            double finalAmount = Math.max(0, amount - totalDiscount);
            
            finalAmountField.setText(String.format("RM %.2f", finalAmount));
            
        } catch (NumberFormatException e) {
            finalAmountField.setText("RM 0.00");
        }
    }
    
    private String generateTransactionId() {
        return "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
    
    private void processPayment() {
        if (!validateInput()) return;
        
        Appointment selectedAppointment = (Appointment) appointmentCombo.getSelectedItem();
        
        try {
            double amount = Double.parseDouble(amountField.getText());
            int points = Integer.parseInt(pointsField.getText());
            double discount = Double.parseDouble(discountField.getText());
            double pointsDiscount = points * 0.10;
            double totalDiscount = pointsDiscount + discount;
            double finalAmount = Math.max(0, amount - totalDiscount);
            
            Payment payment = new Payment();
            payment.setAppointmentId(selectedAppointment.getAppointmentId());
            payment.setTotalAmount(amount);
            payment.setPointsRedeemed(points);
            payment.setDiscountAmount(totalDiscount);
            payment.setFinalAmountPaid(finalAmount);
            payment.setPaymentMethod((String) methodCombo.getSelectedItem());
            payment.setPaymentStatus((String) statusCombo.getSelectedItem());
            payment.setTransactionId(transactionField.getText());
            payment.setProcessedBy(Session.getCurrentUserId());
            
            boolean result = paymentDAO.addPayment(payment);
            
            if (result) {
                // Update patient loyalty points
                int newPoints = selectedPatient.getLoyaltyPoints() - points + (int)(finalAmount / 10);
                selectedPatient.setLoyaltyPoints(newPoints);
                patientDAO.updatePatient(selectedPatient);
                
                JOptionPane.showMessageDialog(this, 
                    "✅ Payment processed successfully!\n" +
                    "Transaction ID: " + transactionField.getText() + "\n" +
                    "New Loyalty Points: " + newPoints,
                    "Success", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "❌ Error processing payment!", 
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid number format!", 
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private boolean validateInput() {
        if (appointmentCombo.getSelectedItem() == null) {
            showError("Please select an appointment!");
            return false;
        }
        if (amountField.getText().trim().isEmpty()) {
            showError("Amount is required!");
            return false;
        }
        try {
            Double.parseDouble(amountField.getText());
        } catch (NumberFormatException e) {
            showError("Invalid amount format!");
            return false;
        }
        return true;
    }
    
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Validation Error", JOptionPane.WARNING_MESSAGE);
    }
}