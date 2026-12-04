package com.clinic.gui;

import javax.swing.*;
import java.awt.*;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.Date;
import com.clinic.model.*;
import com.clinic.dao.*;
import com.clinic.util.Session;
//import com.jdatepicker.impl.*;
import java.util.Calendar;
import java.util.Properties;

public class AppointmentDesign extends JDialog {
    private JComboBox<Patient> patientCombo;
    private JComboBox<Doctor> doctorCombo;
    private JTextField dateField, timeField;
    private JComboBox<String> statusCombo;
    private JTextArea reasonArea;
    private Appointment appointment;
    private AppointmentDAO appointmentDAO;
    private PatientDAO patientDAO;
    private DoctorDAO doctorDAO;
    
    public AppointmentDesign(Frame parent, Appointment appointment) {
        super(parent, appointment == null ? "New Appointment" : "Edit Appointment", true);
        this.appointment = appointment;
        this.appointmentDAO = new AppointmentDAO();
        this.patientDAO = new PatientDAO();
        this.doctorDAO = new DoctorDAO();
        
        setSize(750, 650);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());
        
        JPanel mainPanel = new JPanel(new BorderLayout(0, 20));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));
        mainPanel.setBackground(new Color(30, 41, 59));
        
        JLabel headerLabel = new JLabel(appointment == null ? "Schedule New Appointment" : "Edit Appointment");
        headerLabel.setIcon(Icons.of(appointment == null ? "calendar" : "edit", 22));
        headerLabel.setFont(new Font("Segoe UI Emoji", Font.BOLD, 22));
        headerLabel.setForeground(new Color(241, 245, 249));
        mainPanel.add(headerLabel, BorderLayout.NORTH);
        
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBackground(new Color(30, 41, 59));
        
        addFormField(formPanel, "Select Patient *", patientCombo = new JComboBox<>());
        loadPatients();
        styleComboBox(patientCombo);
        
        addFormField(formPanel, "Select Doctor *", doctorCombo = new JComboBox<>());
        loadDoctors();
        styleComboBox(doctorCombo);
        
        addFormField(formPanel, "Appointment Date (YYYY-MM-DD) *", dateField = createStyledTextField());
        dateField.setText(new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
        
        addFormField(formPanel, "Appointment Time (HH:mm) *", timeField = createStyledTextField());
        timeField.setText("09:00");
        timeField.setToolTipText("24-hour format, e.g., 14:30");
        
        JLabel statusLabel = new JLabel("Status");
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        statusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.add(statusLabel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        
        statusCombo = new JComboBox<>(new String[]{"Scheduled", "Confirmed", "Completed", "Cancelled"});
        styleComboBox(statusCombo);
        statusCombo.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.add(statusCombo);
        formPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        
        JLabel reasonLabel = new JLabel("Reason for Visit");
        reasonLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        reasonLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.add(reasonLabel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        
        reasonArea = new JTextArea(4, 20);
        reasonArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        reasonArea.setLineWrap(true);
        reasonArea.setWrapStyleWord(true);
        reasonArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(71, 85, 105), 1),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        
        JScrollPane reasonScroll = new JScrollPane(reasonArea);
        reasonScroll.setBorder(BorderFactory.createLineBorder(new Color(71, 85, 105), 1));
        reasonScroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.add(reasonScroll);
        
        JScrollPane scrollPane = new JScrollPane(formPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setBackground(new Color(30, 41, 59));
        
        JButton saveBtn = createStyledButton("Book Appointment", new Color(59, 130, 246));
        saveBtn.setIcon(Icons.of("calendar", 16));
        saveBtn.setPreferredSize(new Dimension(185, 38));
        JButton cancelBtn = createStyledButton("Cancel", new Color(156, 163, 175));
        cancelBtn.setIcon(Icons.of("close", 16));
        
        saveBtn.addActionListener(e -> saveAppointment());
        cancelBtn.addActionListener(e -> dispose());
        
        buttonPanel.add(cancelBtn);
        buttonPanel.add(saveBtn);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
        
        if (appointment != null) {
            loadAppointmentData();
        }
        
        setVisible(true);
    }
    
    private void addFormField(JPanel panel, String labelText, JComponent field) {
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(new Color(203, 213, 225));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(label);
        panel.add(Box.createRigidArea(new Dimension(0, 8)));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(field);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));
    }
    
    private JTextField createStyledTextField() {
        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(71, 85, 105), 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        return field;
    }
    
    private void styleComboBox(JComboBox<?> combo) {
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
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
        button.setPreferredSize(new Dimension(170, 38));
        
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
    
    private void loadPatients() {
        for (Patient p : patientDAO.getAllPatients()) {
            patientCombo.addItem(p);
        }
    }
    
    private void loadDoctors() {
        for (Doctor d : doctorDAO.getAllDoctors()) {
            doctorCombo.addItem(d);
        }
    }
    
    private void loadAppointmentData() {
        for (int i = 0; i < patientCombo.getItemCount(); i++) {
            if (patientCombo.getItemAt(i).getPatientId() == appointment.getPatientId()) {
                patientCombo.setSelectedIndex(i);
                break;
            }
        }
        for (int i = 0; i < doctorCombo.getItemCount(); i++) {
            if (doctorCombo.getItemAt(i).getDoctorId() == appointment.getDoctorId()) {
                doctorCombo.setSelectedIndex(i);
                break;
            }
        }
        
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm");
        dateField.setText(dateFormat.format(appointment.getAppointmentDate()));
        timeField.setText(timeFormat.format(appointment.getAppointmentDate()));
        statusCombo.setSelectedItem(appointment.getStatus());
        reasonArea.setText(appointment.getReason());
    }
    
    private void saveAppointment() {
        if (!validateInput()) return;
        
        try {
            if (appointment == null) {
                appointment = new Appointment();
                appointment.setCreatedBy(Session.getCurrentUserId());
            }
            
            Patient selectedPatient = (Patient) patientCombo.getSelectedItem();
            Doctor selectedDoctor = (Doctor) doctorCombo.getSelectedItem();
            
            appointment.setPatientId(selectedPatient.getPatientId());
            appointment.setDoctorId(selectedDoctor.getDoctorId());
            
            String dateTimeStr = dateField.getText().trim() + " " + timeField.getText().trim() + ":00";
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Date date = sdf.parse(dateTimeStr);
            appointment.setAppointmentDate(new Timestamp(date.getTime()));
            
            appointment.setStatus((String) statusCombo.getSelectedItem());
            appointment.setReason(reasonArea.getText().trim());
            appointment.setDeleted(false);
            
            boolean result;
            if (appointment.getAppointmentId() == 0) {
                result = appointmentDAO.addAppointment(appointment);
            } else {
                result = appointmentDAO.updateAppointment(appointment);
            }
            
            if (result) {
                JOptionPane.showMessageDialog(this, "Appointment saved successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Error saving appointment!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Invalid date/time format!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private boolean validateInput() {
        if (patientCombo.getSelectedItem() == null) {
            showError("Please select a patient!");
            return false;
        }
        if (doctorCombo.getSelectedItem() == null) {
            showError("Please select a doctor!");
            return false;
        }
        if (dateField.getText().trim().isEmpty() || timeField.getText().trim().isEmpty()) {
            showError("Date and Time are required!");
            return false;
        }
        return true;
    }
    
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Validation Error", JOptionPane.WARNING_MESSAGE);
    }
}