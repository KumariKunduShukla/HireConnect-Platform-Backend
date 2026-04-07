package com.hireconnect.subscription.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Entity
@Data
public class Subscription {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int subscriptionId;
    private int recruiterId;
    private String plan;
    private LocalDate startDate;
    private LocalDate endDate;
    private String status;
    private double amountPaid;

    // Required by your table: isActive()
    public boolean isActive() {
        return "Active".equalsIgnoreCase(this.status) && 
               (endDate != null && endDate.isAfter(LocalDate.now()));
    }
}