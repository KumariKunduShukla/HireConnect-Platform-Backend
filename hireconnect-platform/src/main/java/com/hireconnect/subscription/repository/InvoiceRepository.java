package com.hireconnect.subscription.repository;

import com.hireconnect.subscription.entity.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface InvoiceRepository extends JpaRepository<Invoice, Integer> {

    // Find the receipt for a specific plan ID
    List<Invoice> findBySubscriptionId(int subscriptionId);

    // Find all receipts belonging to a recruiter across all their plans
    // We use a Sub-Query to look inside the Subscription table
    @Query("SELECT i FROM Invoice i WHERE i.subscriptionId IN " +
           "(SELECT s.subscriptionId FROM Subscription s WHERE s.recruiterId = ?1)")
    List<Invoice> findByRecruiterId(int recruiterId);

    // Get the most recent invoice generated in the whole system
    @Query("SELECT i FROM Invoice i ORDER BY i.paymentDate DESC LIMIT 1")
    Optional<Invoice> findLatest();
}