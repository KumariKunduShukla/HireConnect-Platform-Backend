package com.hireconnect.subscription.contoller;

import com.hireconnect.subscription.entity.Subscription;
import com.hireconnect.subscription.entity.Invoice;
import com.hireconnect.subscription.service.SubscriptionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/subscriptions")
public class SubscriptionResource {

    @Autowired
    private SubscriptionService subService;

    // --- SUBSCRIPTION ENDPOINTS ---

    //  Create a new subscription
    @PostMapping("/subscribe/{recruiterId}/{plan}")
    public ResponseEntity<Subscription> subscribe(@PathVariable int recruiterId, @PathVariable String plan) {
        return ResponseEntity.ok(subService.subscribe(recruiterId, plan));
    }

    // Cancel a subscription
    @PatchMapping("/cancel/{id}")
    public ResponseEntity<String> cancel(@PathVariable int id) {
        subService.cancelSubscription(id);
        return ResponseEntity.ok("Subscription successfully canceled.");
    }

    // Renew a subscription
    @PatchMapping("/renew/{id}")
    public ResponseEntity<Subscription> renew(@PathVariable int id) {
        return ResponseEntity.ok(subService.renewSubscription(id));
    }

    // View Recruiter History
    @GetMapping("/recruiter/{id}")
    public ResponseEntity<List<Subscription>> getByRecruiter(@PathVariable int id) {
        return ResponseEntity.ok(subService.getByRecruiter(id));
    }

    // --- INVOICE ENDPOINTS ---

    // View Receipts for a Subscription
    @GetMapping("/invoices/{subId}")
    public ResponseEntity<List<Invoice>> getInvoices(@PathVariable int subId) {
        return ResponseEntity.ok(subService.getInvoices(subId));
    }
}