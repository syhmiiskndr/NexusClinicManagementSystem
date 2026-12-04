package com.clinic.gui;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.util.List;
import java.util.UUID;
import com.clinic.model.*;
import com.clinic.dao.*;
import com.clinic.util.Session;

public class PaymentDesign extends JDialog {
    private JComboBox<Appointment> appointmentCombo;
    private JTextField amountField, pointsField, discountField, finalAmountField, transactionField;
    private JComboBox<String> methodCombo, statusCombo;
    private JTextArea detailsArea;
    private JLabel patientInfoLabel, doctorInfoLabel, loyaltyPointsLabel;
    private JLabel consultationFeeLabel, pointsDiscountLabel, additionalDiscountLabel;
    private PaymentDAO paymentDAO;
    private AppointmentDAO appointmentDAO;
    private PatientDAO patientDAO;
    private DoctorDAO doctorDAO;
    private Patient selectedPatient;
    private Doctor selectedDoctor;
    
    public PaymentDesign(Frame parent) {
        super(parent, "Process Payment", true);
        paymentDAO = new PaymentDAO();
        appointmentDAO = new AppointmentDAO();
        patientDAO = new PatientDAO();
        doctorDAO = new DoctorDAO();
        
        setSize(900, 900);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());
        
        JPanel mainPanel = new JPanel(new BorderLayout(0, 20));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));
        mainPanel.setBackground(new Color(15, 23, 42));
        
        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(15, 23, 42));
        
        JLabel headerLabel = new JLabel("Process New Payment");
        headerLabel.setIcon(Icons.of("card", 22));
        headerLabel.setFont(new Font("Segoe UI Emoji", Font.BOLD, 26));
        headerLabel.setForeground(new Color(241, 245, 249));
        headerPanel.add(headerLabel, BorderLayout.WEST);
        
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        
        // Content panel with two columns
        JPanel contentPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        contentPanel.setBackground(new Color(15, 23, 42));
        
        // Left panel - Payment details
        JPanel leftPanel = createLeftPanel();
        
        // Right panel - Summary & calculation
        JPanel rightPanel = createRightPanel();
        
        contentPanel.add(leftPanel);
        contentPanel.add(rightPanel);
        
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBackground(new Color(15, 23, 42));
        
        JButton processBtn = createStyledButton("Process Payment", new Color(34, 197, 94));
        processBtn.setIcon(Icons.of("check", 16));
        JButton cancelBtn = createStyledButton("Cancel", new Color(156, 163, 175));
        cancelBtn.setIcon(Icons.of("close", 16));
        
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
        panel.setBackground(new Color(30, 41, 59));
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(71, 85, 105), 1, true),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)));
        
        // Title
        JLabel titleLabel = new JLabel("Payment Information");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(new Color(241, 245, 249));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(titleLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        // Appointment selection
        JLabel apptLabel = new JLabel("Select Appointment *");
        apptLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        apptLabel.setForeground(new Color(203, 213, 225));
        apptLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(apptLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 8)));
        
        appointmentCombo = new JComboBox<>();
        loadUnpaidAppointments();
        appointmentCombo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        appointmentCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        appointmentCombo.setBackground(new Color(30, 41, 59));
        appointmentCombo.addActionListener(e -> updateAppointmentInfo());
        panel.add(appointmentCombo);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        // Patient & Doctor Info Panel
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBackground(new Color(51, 65, 85));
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
        
        // Info label for points conversion
        JLabel pointsInfoLabel = new JLabel("1 point = RM 0.10 discount");
        pointsInfoLabel.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        pointsInfoLabel.setForeground(new Color(148, 163, 184));
        pointsInfoLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(pointsInfoLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));
        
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
        methodCombo.setBackground(new Color(30, 41, 59));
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
        statusCombo.setBackground(new Color(30, 41, 59));
        panel.add(statusCombo);
        
        return panel;
    }
    
    private JPanel createRightPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(30, 41, 59));
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(71, 85, 105), 1, true),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)));
        
        // Title
        JLabel titleLabel = new JLabel("Payment Summary");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(new Color(241, 245, 249));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(titleLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 25)));
        
        // Calculation breakdown panel
        JPanel calcPanel = new JPanel();
        calcPanel.setLayout(new BoxLayout(calcPanel, BoxLayout.Y_AXIS));
        calcPanel.setBackground(new Color(15, 23, 42));
        calcPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        calcPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        // Initialize calculation labels
        consultationFeeLabel = new JLabel("RM 0.00");
        consultationFeeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        pointsDiscountLabel = new JLabel("- RM 0.00");
        pointsDiscountLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        pointsDiscountLabel.setForeground(new Color(220, 38, 38));
        
        additionalDiscountLabel = new JLabel("- RM 0.00");
        additionalDiscountLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        additionalDiscountLabel.setForeground(new Color(220, 38, 38));
        
        addCalculationRow(calcPanel, "Consultation Fee:", consultationFeeLabel);
        addCalculationRow(calcPanel, "Points Discount:", pointsDiscountLabel);
        addCalculationRow(calcPanel, "Additional Discount:", additionalDiscountLabel);
        
        calcPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        JSeparator separator = new JSeparator();
        separator.setMaximumSize(new Dimension(Integer.MAX_VALUE, 2));
        separator.setForeground(new Color(209, 213, 219));
        calcPanel.add(separator);
        calcPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        
        panel.add(calcPanel);
        
        // Final amount (large)
        JPanel finalPanel = new JPanel();
        finalPanel.setLayout(new BoxLayout(finalPanel, BoxLayout.Y_AXIS));
        finalPanel.setBackground(new Color(23, 37, 84));
        finalPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        finalPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel finalLabel = new JLabel("Total Amount to Pay");
        finalLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        finalLabel.setForeground(new Color(203, 213, 225));
        finalLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        finalAmountField = new JTextField("RM 0.00");
        finalAmountField.setFont(new Font("Segoe UI", Font.BOLD, 36));
        finalAmountField.setForeground(new Color(96, 165, 250));
        finalAmountField.setHorizontalAlignment(JTextField.CENTER);
        finalAmountField.setEditable(false);
        finalAmountField.setBorder(null);
        finalAmountField.setBackground(new Color(23, 37, 84));
        finalAmountField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        
        finalPanel.add(finalLabel);
        finalPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        finalPanel.add(finalAmountField);
        
        panel.add(finalPanel);
        panel.add(Box.createRigidArea(new Dimension(0, 25)));
        
        // Points earned info
        JPanel earnedPanel = new JPanel();
        earnedPanel.setLayout(new BoxLayout(earnedPanel, BoxLayout.Y_AXIS));
        earnedPanel.setBackground(new Color(59, 36, 84));
        earnedPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        earnedPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel earnedLabel = new JLabel("Points to be Earned:");
        earnedLabel.setIcon(Icons.of("points", 16));
        earnedLabel.setFont(new Font("Segoe UI Emoji", Font.BOLD, 13));
        earnedLabel.setForeground(new Color(216, 180, 254));
        earnedLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel earnedInfoLabel = new JLabel("Earn 1 point for every RM 10 spent");
        earnedInfoLabel.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        earnedInfoLabel.setForeground(new Color(148, 163, 184));
        earnedInfoLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        earnedPanel.add(earnedLabel);
        earnedPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        earnedPanel.add(earnedInfoLabel);
        
        panel.add(earnedPanel);
        panel.add(Box.createRigidArea(new Dimension(0, 20)));
        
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
            BorderFactory.createLineBorder(new Color(71, 85, 105), 1),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        
        JScrollPane scrollPane = new JScrollPane(detailsArea);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(71, 85, 105), 1));
        scrollPane.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(scrollPane);
        
        panel.add(Box.createVerticalGlue());
        
        return panel;
    }
    
    private void addFormField(JPanel panel, String labelText, JTextField field) {
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(new Color(203, 213, 225));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(label);
        panel.add(Box.createRigidArea(new Dimension(0, 8)));
        panel.add(field);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));
    }
    
    private void addCalculationRow(JPanel panel, String labelText, JLabel valueLabel) {
        JPanel row = new JPanel(new BorderLayout());
        row.setBackground(new Color(15, 23, 42));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 25));
        
        JLabel lblLabel = new JLabel(labelText);
        lblLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        row.add(lblLabel, BorderLayout.WEST);
        row.add(valueLabel, BorderLayout.EAST);
        panel.add(row);
        panel.add(Box.createRigidArea(new Dimension(0, 8)));
    }
    
    private JTextField createStyledTextField() {
        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(71, 85, 105), 1),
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
                JOptionPane.showMessageDialog(this, 
                    "Points adjusted to available balance: " + points + " points", 
                    "Points Limit", JOptionPane.INFORMATION_MESSAGE);
            }
            
            // Calculate discount from points (1 point = RM 0.10)
            double pointsDiscount = points * 0.10;
            double totalDiscount = pointsDiscount + discount;
            double finalAmount = Math.max(0, amount - totalDiscount);
            
            // Update calculation labels
            consultationFeeLabel.setText(String.format("RM %.2f", amount));
            pointsDiscountLabel.setText(String.format("- RM %.2f (%d pts)", pointsDiscount, points));
            additionalDiscountLabel.setText(String.format("- RM %.2f", discount));
            
            // Update final amount
            finalAmountField.setText(String.format("RM %.2f", finalAmount));
            
        } catch (NumberFormatException e) {
            consultationFeeLabel.setText("RM 0.00");
            pointsDiscountLabel.setText("- RM 0.00");
            additionalDiscountLabel.setText("- RM 0.00");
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
            
            // Calculate points to be earned (1 point per RM 10)
            int pointsEarned = (int)(finalAmount / 10);
            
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
                // Update patient loyalty points: subtract redeemed, add earned
                int newPoints = selectedPatient.getLoyaltyPoints() - points + pointsEarned;
                selectedPatient.setLoyaltyPoints(newPoints);
                patientDAO.updatePatient(selectedPatient);
                
                // Show success message with detailed breakdown
                String message = String.format(
                    "Payment processed successfully!\n\n" +
                    "Transaction ID: %s\n\n" +
                    "Payment Breakdown:\n" +
                    "Consultation Fee: RM %.2f\n" +
                    "Points Redeemed: %d points (- RM %.2f)\n" +
                    "Additional Discount: - RM %.2f\n" +
                    "Total Paid: RM %.2f\n\n" +
                    "Loyalty Points:\n" +
                    "Points Used: -%d\n" +
                    "Points Earned: +%d\n" +
                    "New Balance: %d points",
                    transactionField.getText(),
                    amount,
                    points, pointsDiscount,
                    discount,
                    finalAmount,
                    points,
                    pointsEarned,
                    newPoints
                );
                
                JOptionPane.showMessageDialog(this, message, "Payment Success", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Error processing payment!", 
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
            double amount = Double.parseDouble(amountField.getText());
            if (amount <= 0) {
                showError("Amount must be greater than 0!");
                return false;
            }
        } catch (NumberFormatException e) {
            showError("Invalid amount format!");
            return false;
        }
        
        try {
            int points = Integer.parseInt(pointsField.getText());
            if (points < 0) {
                showError("Points cannot be negative!");
                return false;
            }
        } catch (NumberFormatException e) {
            showError("Invalid points format!");
            return false;
        }
        
        try {
            double discount = Double.parseDouble(discountField.getText());
            if (discount < 0) {
                showError("Discount cannot be negative!");
                return false;
            }
        } catch (NumberFormatException e) {
            showError("Invalid discount format!");
            return false;
        }
        
        return true;
    }
    
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Validation Error", JOptionPane.WARNING_MESSAGE);
    }
}