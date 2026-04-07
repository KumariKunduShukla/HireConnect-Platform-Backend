package com.hireconnect.subscription.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Data
public class Invoice {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int invoiceId; // Unique receipt number
    
    private int subscriptionId; // Which subscription is this for?
    private double amount;       // Total money paid
    private LocalDateTime paymentDate; // Date and Time of payment
    private String paymentMode;   // Online, UPI, Card
    private String transactionId; // Unique ID from the bank/gateway
}