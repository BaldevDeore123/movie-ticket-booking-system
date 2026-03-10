
package com.example.ticket.repository;

import com.example.ticket.entity.Booking;
import com.example.ticket.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByUser(User user);  // ✅ Works only if Booking has a "user" field
}
