package com.clinic.gui;

import javax.swing.*;
import java.awt.*;
import com.clinic.model.Doctor;
import com.clinic.dao.DoctorDAO;

public class DoctorDesign extends JDialog {
    private JTextField nameField, phoneField, emailField, licenseField, qualificationField, experienceField, feeField;
    private JComboBox<String> specializationCombo;
    private JCheckBox activeCheck;
    private Doctor doctor;
    private DoctorDAO doctorDAO;
    
    public DoctorDesign(Frame parent, Doctor doctor) {
        super(parent, doctor == null ? "Add New Doctor" : "Edit Doctor", true);
        this.doctor = doctor;
        this.doctorDAO = new DoctorDAO();
        
        setSize(750, 600);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());
        
        JPanel mainPanel = new JPanel(new BorderLayout(0, 20));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));
        mainPanel.setBackground(new Color(30, 41, 59));
        
        JLabel headerLabel = new JLabel(doctor == null ? "New Doctor Registration" : "Edit Doctor Information");
        headerLabel.setIcon(Icons.of(doctor == null ? "doctor" : "edit", 22));
        headerLabel.setFont(new Font("Segoe UI Emoji", Font.BOLD, 22));
        headerLabel.setForeground(new Color(241, 245, 249));
        mainPanel.add(headerLabel, BorderLayout.NORTH);
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(new Color(30, 41, 59));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 5, 8, 5);
        
        int row = 0;
        
        addFormLabel(formPanel, "Full Name *", gbc, 0, row);
        nameField = createStyledTextField();
        gbc.gridx = 1;
        gbc.gridy = row++;
        gbc.gridwidth = 3;
        formPanel.add(nameField, gbc);
        gbc.gridwidth = 1;
        
        addFormLabel(formPanel, "Specialization *", gbc, 0, row);
        specializationCombo = new JComboBox<>(new String[]{
            "General Practitioner", "Pediatrics", "Cardiology", "Dermatology",
            "Orthopedics", "Neurology", "Psychiatry", "Radiology",
            "Ophthalmology", "ENT", "Surgery", "Other"
        });
        styleComboBox(specializationCombo);
        gbc.gridx = 1;
        gbc.gridy = row++;
        gbc.gridwidth = 3;
        formPanel.add(specializationCombo, gbc);
        gbc.gridwidth = 1;
        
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
        
        addFormLabel(formPanel, "License Number", gbc, 0, row);
        licenseField = createStyledTextField();
        gbc.gridx = 1;
        gbc.gridy = row++;
        gbc.gridwidth = 3;
        formPanel.add(licenseField, gbc);
        gbc.gridwidth = 1;
        
        addFormLabel(formPanel, "Qualification", gbc, 0, row);
        qualificationField = createStyledTextField();
        qualificationField.setToolTipText("e.g., MBBS, MD");
        gbc.gridx = 1;
        gbc.gridy = row++;
        gbc.gridwidth = 3;
        formPanel.add(qualificationField, gbc);
        gbc.gridwidth = 1;
        
        addFormLabel(formPanel, "Experience (Years)", gbc, 0, row);
        experienceField = createStyledTextField();
        gbc.gridx = 1;
        gbc.gridy = row;
        formPanel.add(experienceField, gbc);
        
        addFormLabel(formPanel, "Consultation Fee (RM)", gbc, 2, row);
        feeField = createStyledTextField();
        gbc.gridx = 3;
        gbc.gridy = row++;
        formPanel.add(feeField, gbc);
        
        addFormLabel(formPanel, "Active Status", gbc, 0, row);
        activeCheck = new JCheckBox("Active");
        activeCheck.setSelected(true);
        activeCheck.setBackground(new Color(30, 41, 59));
        activeCheck.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        gbc.gridx = 1;
        gbc.gridy = row++;
        formPanel.add(activeCheck, gbc);
        
        JScrollPane scrollPane = new JScrollPane(formPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBackground(new Color(30, 41, 59));
        
        JButton saveBtn = createStyledButton("Save Doctor", new Color(34, 197, 94));
        saveBtn.setIcon(Icons.of("save", 16));
        JButton cancelBtn = createStyledButton("Cancel", new Color(156, 163, 175));
        cancelBtn.setIcon(Icons.of("close", 16));
        
        saveBtn.addActionListener(e -> saveDoctor());
        cancelBtn.addActionListener(e -> dispose());
        
        buttonPanel.add(cancelBtn);
        buttonPanel.add(saveBtn);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
        
        if (doctor != null) {
            loadDoctorData();
        }
        
        setVisible(true);
    }
    
    private void addFormLabel(JPanel panel, String text, GridBagConstraints gbc, int x, int y) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(new Color(203, 213, 225));
        gbc.gridx = x;
        gbc.gridy = y;
        panel.add(label, gbc);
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
    
    private void loadDoctorData() {
        nameField.setText(doctor.getName());
        specializationCombo.setSelectedItem(doctor.getSpecialization());
        phoneField.setText(doctor.getPhone());
        emailField.setText(doctor.getEmail());
        licenseField.setText(doctor.getLicenseNumber());
        qualificationField.setText(doctor.getQualification());
        experienceField.setText(String.valueOf(doctor.getExperienceYears()));
        feeField.setText(String.valueOf(doctor.getConsultationFee()));
        activeCheck.setSelected(doctor.isActive());
    }
    
    private void saveDoctor() {
        if (!validateInput()) return;
        
        if (doctor == null) {
            doctor = new Doctor();
        }
        
        doctor.setName(nameField.getText().trim());
        doctor.setSpecialization((String) specializationCombo.getSelectedItem());
        doctor.setPhone(phoneField.getText().trim());
        doctor.setEmail(emailField.getText().trim());
        doctor.setLicenseNumber(licenseField.getText().trim());
        doctor.setQualification(qualificationField.getText().trim());
        
        try {
            doctor.setExperienceYears(Integer.parseInt(experienceField.getText().trim()));
            doctor.setConsultationFee(Double.parseDouble(feeField.getText().trim()));
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid number format!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        doctor.setActive(activeCheck.isSelected());
        
        boolean result;
        if (doctor.getDoctorId() == 0) {
            result = doctorDAO.addDoctor(doctor);
        } else {
            result = doctorDAO.updateDoctor(doctor);
        }
        
        if (result) {
            JOptionPane.showMessageDialog(this, "Doctor saved successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Error saving doctor!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private boolean validateInput() {
        if (nameField.getText().trim().isEmpty()) {
            showError("Name is required!");
            return false;
        }
        if (experienceField.getText().trim().isEmpty() || feeField.getText().trim().isEmpty()) {
            showError("Experience and Consultation Fee are required!");
            return false;
        }
        return true;
    }
    
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Validation Error", JOptionPane.WARNING_MESSAGE);
    }
}
