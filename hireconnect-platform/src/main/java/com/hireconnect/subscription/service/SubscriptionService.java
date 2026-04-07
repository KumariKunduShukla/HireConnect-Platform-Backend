package com.hireconnect.subscription.service;

import com.hireconnect.subscription.entity.Subscription;
import com.hireconnect.subscription.entity.Invoice;
import java.util.List;

public interface SubscriptionService {
	
    Subscription subscribe(int recruiterId, String plan);
    void cancelSubscription(int subscriptionId);
    Subscription renewSubscription(int subscriptionId);
    
    // ADD THIS LINE to fix your error on Line 33:
    List<Subscription> getByRecruiter(int recruiterId); 
    
    List<Invoice> getInvoices(int subId);
    Invoice generateInvoice(Subscription sub);
 
}