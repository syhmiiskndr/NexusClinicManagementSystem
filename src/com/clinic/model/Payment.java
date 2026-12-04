package com.clinic.model;

import java.sql.Timestamp;

public class Payment {
    private int paymentId;
    private int appointmentId;
    private double totalAmount;
    private int pointsRedeemed;
    private double discountAmount;
    private double finalAmountPaid;
    private String paymentMethod;
    private String paymentStatus;
    private String transactionId;
    private Timestamp paymentDate;
    private int processedBy;
    
    public Payment() {}
    
    public Payment(int paymentId, int appointmentId, double totalAmount, 
                   int pointsRedeemed, double discountAmount, double finalAmountPaid,
                   String paymentMethod, String paymentStatus, Timestamp paymentDate) {
        this.paymentId = paymentId;
        this.appointmentId = appointmentId;
        this.totalAmount = totalAmount;
        this.pointsRedeemed = pointsRedeemed;
        this.discountAmount = discountAmount;
        this.finalAmountPaid = finalAmountPaid;
        this.paymentMethod = paymentMethod;
        this.paymentStatus = paymentStatus;
        this.paymentDate = paymentDate;
    }
    
    // Getters and Setters
    public int getPaymentId() { return paymentId; }
    public void setPaymentId(int paymentId) { this.paymentId = paymentId; }
    
    public int getAppointmentId() { return appointmentId; }
    public void setAppointmentId(int appointmentId) { this.appointmentId = appointmentId; }
    
    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }
    
    public int getPointsRedeemed() { return pointsRedeemed; }
    public void setPointsRedeemed(int pointsRedeemed) { this.pointsRedeemed = pointsRedeemed; }
    
    public double getDiscountAmount() { return discountAmount; }
    public void setDiscountAmount(double discountAmount) { this.discountAmount = discountAmount; }
    
    public double getFinalAmountPaid() { return finalAmountPaid; }
    public void setFinalAmountPaid(double finalAmountPaid) { this.finalAmountPaid = finalAmountPaid; }
    
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    
    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }
    
    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }
    
    public Timestamp getPaymentDate() { return paymentDate; }
    public void setPaymentDate(Timestamp paymentDate) { this.paymentDate = paymentDate; }
    
    public int getProcessedBy() { return processedBy; }
    public void setProcessedBy(int processedBy) { this.processedBy = processedBy; }
}