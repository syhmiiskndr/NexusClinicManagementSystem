package com.clinic.gui;

import javax.swing.*;
import java.awt.*;
import com.clinic.model.Patient;
import com.clinic.dao.PatientDAO;
import com.clinic.util.Session;

public class PatientDesign extends JDialog {
    private JTextField nameField, icField, phoneField, emailField, addressField, dobField;
    private JComboBox<String> genderCombo, bloodTypeCombo;
    private JTextArea allergiesArea;
    private JCheckBox activeCheck;
    private Patient patient;
    private PatientDAO patientDAO;
    
    public PatientDesign(Frame parent, Patient patient) {
        super(parent, patient == null ? "Add New Patient" : "Edit Patient", true);
        this.patient = patient;
        this.patientDAO = new PatientDAO();
        
        setSize(800, 650);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());
        
        // Main panel with padding
        JPanel mainPanel = new JPanel(new BorderLayout(0, 20));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));
        mainPanel.setBackground(new Color(30, 41, 59));
        
        // Header
        JLabel headerLabel = new JLabel(patient == null ? "New Patient Registration" : "Edit Patient Information");
        headerLabel.setIcon(Icons.of(patient == null ? "clipboard" : "edit", 22));
        headerLabel.setFont(new Font("Segoe UI Emoji", Font.BOLD, 22));
        headerLabel.setForeground(new Color(241, 245, 249));
        mainPanel.add(headerLabel, BorderLayout.NORTH);
        
        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(new Color(30, 41, 59));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 5, 8, 5);
        
        int row = 0;
        
        // Name
        addFormLabel(formPanel, "Full Name *", gbc, 0, row);
        nameField = createStyledTextField();
        gbc.gridx = 1;
        gbc.gridy = row++;
        gbc.gridwidth = 3;
        formPanel.add(nameField, gbc);
        gbc.gridwidth = 1;
        
        // IC Number
        addFormLabel(formPanel, "IC Number *", gbc, 0, row);
        icField = createStyledTextField();
        gbc.gridx = 1;
        gbc.gridy = row++;
        gbc.gridwidth = 3;
        formPanel.add(icField, gbc);
        gbc.gridwidth = 1;
        
        // Phone & Email
        addFormLabel(formPanel, "Phone", gbc, 0, row);
        phoneField = createStyledTextField();
        gbc.gridx = 1;
        gbc.gridy = row;
        formPanel.add(phoneField, gbc);
        
        addFormLabel(formPanel, "Email", gbc, 2, row);
        emailField = createStyledTextField();
        gbc.gridx = 3;
        gbc.gridy = row++;
        formPanel.add(emailField, gbc);
        
        // Date of Birth & Gender
        addFormLabel(formPanel, "Date of Birth", gbc, 0, row);
        dobField = createStyledTextField();
        dobField.setToolTipText("Format: YYYY-MM-DD");
        gbc.gridx = 1;
        gbc.gridy = row;
        formPanel.add(dobField, gbc);
        
        addFormLabel(formPanel, "Gender", gbc, 2, row);
        genderCombo = new JComboBox<>(new String[]{"Male", "Female", "Other"});
        styleComboBox(genderCombo);
        gbc.gridx = 3;
        gbc.gridy = row++;
        formPanel.add(genderCombo, gbc);
        
        // Blood Type & Status
        addFormLabel(formPanel, "Blood Type", gbc, 0, row);
        bloodTypeCombo = new JComboBox<>(new String[]{"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-", "Unknown"});
        styleComboBox(bloodTypeCombo);
        gbc.gridx = 1;
        gbc.gridy = row;
        formPanel.add(bloodTypeCombo, gbc);
        
        addFormLabel(formPanel, "Active Status", gbc, 2, row);
        activeCheck = new JCheckBox("Active");
        activeCheck.setSelected(true);
        activeCheck.setBackground(new Color(30, 41, 59));
        activeCheck.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        gbc.gridx = 3;
        gbc.gridy = row++;
        formPanel.add(activeCheck, gbc);
        
        // Address
        addFormLabel(formPanel, "Address", gbc, 0, row);
        addressField = createStyledTextField();
        gbc.gridx = 1;
        gbc.gridy = row++;
        gbc.gridwidth = 3;
        formPanel.add(addressField, gbc);
        gbc.gridwidth = 1;
        
        // Allergies
        addFormLabel(formPanel, "Allergies / Medical Notes", gbc, 0, row);
        allergiesArea = new JTextArea(3, 20);
        allergiesArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        allergiesArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(71, 85, 105), 1),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        allergiesArea.setLineWrap(true);
        allergiesArea.setWrapStyleWord(true);
        JScrollPane allergiesScroll = new JScrollPane(allergiesArea);
        allergiesScroll.setBorder(BorderFactory.createLineBorder(new Color(71, 85, 105), 1));
        gbc.gridx = 1;
        gbc.gridy = row++;
        gbc.gridwidth = 3;
        gbc.fill = GridBagConstraints.BOTH;
        formPanel.add(allergiesScroll, gbc);
        
        JScrollPane scrollPane = new JScrollPane(formPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBackground(new Color(30, 41, 59));
        
        JButton saveBtn = createStyledButton("Save Patient", new Color(34, 197, 94));
        saveBtn.setIcon(Icons.of("save", 16));
        JButton cancelBtn = createStyledButton("Cancel", new Color(156, 163, 175));
        cancelBtn.setIcon(Icons.of("close", 16));
        
        saveBtn.addActionListener(e -> savePatient());
        cancelBtn.addActionListener(e -> dispose());
        
        buttonPanel.add(cancelBtn);
        buttonPanel.add(saveBtn);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
        
        if (patient != null) {
            loadPatientData();
        }
        
        setVisible(true);
    }
    
    private void addFormLabel(JPanel panel, String text, GridBagConstraints gbc, int x, int y) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(new Color(203, 213, 225));
        gbc.gridx = x;
        gbc.gridy = y;
        gbc.anchor = GridBagConstraints.WEST;
        panel.add(label, gbc);
        gbc.anchor = GridBagConstraints.CENTER;
    }
    
    private JTextField createStyledTextField() {
        JTextField field = new JTextField(15);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setPreferredSize(new Dimension(200, 35));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(71, 85, 105), 1),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)));
        return field;
    }
    
    private void styleComboBox(JComboBox<String> combo) {
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        combo.setPreferredSize(new Dimension(200, 35));
        combo.setBackground(new Color(30, 41, 59));
    }
    
    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI Emoji", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(150, 38));
        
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
    
    private void loadPatientData() {
        nameField.setText(patient.getName());
        icField.setText(patient.getIcNumber());
        phoneField.setText(patient.getPhone());
        emailField.setText(patient.getEmail());
        addressField.setText(patient.getAddress());
        dobField.setText(patient.getDateOfBirth() != null ? patient.getDateOfBirth().toString() : "");
        genderCombo.setSelectedItem(patient.getGender());
        bloodTypeCombo.setSelectedItem(patient.getBloodType());
        allergiesArea.setText(patient.getAllergies());
        activeCheck.setSelected(patient.isActive());
    }
    
    private void savePatient() {
        if (!validateInput()) return;
        
        if (patient == null) {
            patient = new Patient();
            patient.setCreatedBy(Session.getCurrentUserId());
        }
        
        patient.setName(nameField.getText().trim());
        patient.setIcNumber(icField.getText().trim());
        patient.setPhone(phoneField.getText().trim());
        patient.setEmail(emailField.getText().trim());
        patient.setAddress(addressField.getText().trim());
        
        if (!dobField.getText().trim().isEmpty()) {
            try {
                patient.setDateOfBirth(java.sql.Date.valueOf(dobField.getText().trim()));
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Invalid date format! Use: YYYY-MM-DD", 
                    "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }
        
        patient.setGender((String) genderCombo.getSelectedItem());
        patient.setBloodType((String) bloodTypeCombo.getSelectedItem());
        patient.setAllergies(allergiesArea.getText().trim());
        patient.setActive(activeCheck.isSelected());
        
        boolean result;
        if (patient.getPatientId() == 0) {
            result = patientDAO.addPatient(patient);
        } else {
            result = patientDAO.updatePatient(patient);
        }
        
        if (result) {
            JOptionPane.showMessageDialog(this, "Patient saved successfully!", 
                "Success", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Error saving patient!", 
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private boolean validateInput() {
        if (nameField.getText().trim().isEmpty()) {
            showError("Name is required!");
            return false;
        }
        if (icField.getText().trim().isEmpty()) {
            showError("IC Number is required!");
            return false;
        }
        return true;
    }
    
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Validation Error", JOptionPane.WARNING_MESSAGE);
    }
}