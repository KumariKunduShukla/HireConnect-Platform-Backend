package com.hireconnect.subscription.service;

import com.hireconnect.subscription.entity.*;
import com.hireconnect.subscription.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class SubscriptionServiceImpl implements SubscriptionService {

    @Autowired
    private SubscriptionRepository subRepo;

    @Autowired
    private InvoiceRepository invoiceRepo;

    //  Creates a new plan and triggers an invoice
    @Override
    public Subscription subscribe(int recruiterId, String plan) {
        Subscription sub = new Subscription();
        sub.setRecruiterId(recruiterId);
        sub.setPlan(plan);
        sub.setStartDate(LocalDate.now());
        sub.setEndDate(LocalDate.now().plusMonths(1)); // Sets 1 month validity
        sub.setStatus("Active");

        // Logic to set price based on plan type
        if (plan.equalsIgnoreCase("Professional")) sub.setAmountPaid(999.0);
        else if (plan.equalsIgnoreCase("Enterprise")) sub.setAmountPaid(2999.0);
        else sub.setAmountPaid(0.0);

        Subscription savedSub = subRepo.save(sub);
        
        // Internal call to generate the bill immediately
        generateInvoice(savedSub);
        
        return savedSub;
    }

    // Changes status to Canceled
    @Override
    public void cancelSubscription(int id) {
        Subscription sub = subRepo.findById(id)
            .orElseThrow(() -> new RuntimeException("Subscription ID " + id + " not found"));
        sub.setStatus("Canceled");
        subRepo.save(sub);
    }

    // Extends the end date by another month
    @Override
    public Subscription renewSubscription(int id) {
        Subscription sub = subRepo.findById(id)
            .orElseThrow(() -> new RuntimeException("Subscription not found"));
        sub.setEndDate(sub.getEndDate().plusMonths(1));
        sub.setStatus("Active");
        
        Subscription renewed = subRepo.save(sub);
        generateInvoice(renewed); // Create a new invoice for the renewal
        return renewed;
    }

    // Logic to create a payment receipt
    @Override
    public Invoice generateInvoice(Subscription sub) {
        Invoice inv = new Invoice();
        inv.setSubscriptionId(sub.getSubscriptionId());
        inv.setAmount(sub.getAmountPaid());
        inv.setPaymentDate(LocalDateTime.now());
        inv.setPaymentMode("Online");
        // Creates a unique Transaction ID for the receipt
        inv.setTransactionId("TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        
        return invoiceRepo.save(inv);
    }

    // Retrieves all receipts for a specific plan
    @Override
    public List<Invoice> getInvoices(int subId) {
        return invoiceRepo.findBySubscriptionId(subId);
    }
        
     // Add this at the bottom of the class, before the final closing brace }
        @Override
        public List<Subscription> getByRecruiter(int recruiterId) {
            return subRepo.findByRecruiterId(recruiterId);
        }
    
}