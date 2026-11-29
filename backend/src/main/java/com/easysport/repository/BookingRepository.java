package com.easysport.repository;

import com.easysport.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, String> {
    List<Booking> findByUserIdOrderByCreatedAtDesc(String userId);
    List<Booking> findAllByOrderByCreatedAtDesc();
    List<Booking> findByStatus(String status);
    List<Booking> findByStatusIn(Collection<String> statuses);
    List<Booking> findByRecurringPackageId(String recurringPackageId);
}
