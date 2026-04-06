package com.hireconnect.jobs.repository;

import com.hireconnect.jobs.entity.Job;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface JobRepository extends JpaRepository<Job, Integer> {
    /* * These methods allow Spring Data JPA to automatically 
     * generate search queries based on the field names.
     */
    Optional<Job> findByTitle(String title);
    List<Job> findByCategory(String category);
    List<Job> findByLocation(String location);
    List<Job> findByPostedBy(int recruiterId);
    List<Job> findByStatus(String status);
    List<Job> findByTitleContaining(String title);
}