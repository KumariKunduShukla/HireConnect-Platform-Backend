package com.hireconnect.subscription.repository;

import com.hireconnect.subscription.entity.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface SubscriptionRepository extends JpaRepository<Subscription, Integer> {

    // List all plans bought by a specific recruiter
    List<Subscription> findByRecruiterId(int recruiterId);

    //  Filter plans by 'Active', 'Canceled', or 'Expired'
    List<Subscription> findByStatus(String status);

    // Find the one plan that is currently running for a recruiter
    @Query("SELECT s FROM Subscription s WHERE s.recruiterId = ?1 AND s.status = 'Active'")
    Optional<Subscription> findActiveByRecruiterId(int recruiterId);

    // Get total count of users on 'Professional', 'Enterprise', etc.
    long countByPlan(String plan);
}