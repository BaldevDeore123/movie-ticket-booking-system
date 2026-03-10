package com.example.ticket.controller.api;

import com.example.ticket.entity.Booking;
import com.example.ticket.entity.Event;
import com.example.ticket.entity.User;
import com.example.ticket.repository.BookingRepository;
import com.example.ticket.repository.EventRepository;
import com.example.ticket.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/bookings")
public class BookingApiController {

    @Autowired
    private BookingRepository bookingRepo;

    @Autowired
    private EventRepository eventRepo;

    @Autowired
    private UserRepository userRepo;

    // ✅ Book a ticket with payment
    @PostMapping
    public ResponseEntity<?> book(@RequestBody Map<String, Object> payload) {
        try {
            // Logging payload for debugging
            System.out.println("Received booking payload: " + payload);

            // Safely extract and validate input data
            Object userIdObj = payload.get("userId");
            Object eventIdObj = payload.get("eventId");
            Object seatsObj = payload.get("seats");
            Object paymentAmountObj = payload.get("paymentAmount");

            if (userIdObj == null || eventIdObj == null || seatsObj == null || paymentAmountObj == null) {
                return ResponseEntity.badRequest().body("Missing required booking data (userId, eventId, seats, or paymentAmount)");
            }

            Long userId = Long.parseLong(userIdObj.toString());
            Long eventId = Long.parseLong(eventIdObj.toString());

            List<String> seats;
            try {
                seats = (List<String>) seatsObj;
            } catch (ClassCastException e) {
                return ResponseEntity.badRequest().body("Invalid format for seats (should be a list of strings)");
            }

            double paymentAmount = Double.parseDouble(paymentAmountObj.toString());

            // Fetch user and event
            User user = userRepo.findById(userId).orElse(null);
            Event event = eventRepo.findById(eventId).orElse(null);

            if (user == null || event == null) {
                return ResponseEntity.badRequest().body("Invalid user or event");
            }

            // Check already booked seats
            List<String> bookedSeats = new ArrayList<>();
            if (event.getBookedSeats() != null && !event.getBookedSeats().isBlank()) {
                bookedSeats.addAll(Arrays.asList(event.getBookedSeats().split(",")));
            }

            for (String seat : seats) {
                if (bookedSeats.contains(seat)) {
                    return ResponseEntity.badRequest().body("Seat already booked: " + seat);
                }
            }

            // Add new seats to the event
            bookedSeats.addAll(seats);
            event.setBookedSeats(String.join(",", bookedSeats));
            eventRepo.save(event);

            // Save booking with seats and payment
            Booking booking = new Booking();
            booking.setUser(user);
            booking.setEvent(event);
            booking.setSeats(String.join(",", seats));
            booking.setPaymentAmount(paymentAmount);
            bookingRepo.save(booking);

            return ResponseEntity.ok(booking);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body("Booking failed: " + e.getMessage());
        }
    }

    // ✅ Get all bookings for a user
    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getBookingsForUser(@PathVariable Long userId) {
        User user = userRepo.findById(userId).orElse(null);
        if (user == null) {
            return ResponseEntity.badRequest().body("Invalid user");
        }
        List<Booking> bookings = bookingRepo.findByUser(user);
        return ResponseEntity.ok(bookings);
    }

    // ✅ Cancel a booking
    @DeleteMapping("/{id}")
    public ResponseEntity<?> cancelBooking(@PathVariable Long id) {
        Booking booking = bookingRepo.findById(id).orElse(null);
        if (booking == null) {
            return ResponseEntity.notFound().build();
        }

        Event event = booking.getEvent();
        if (event != null && booking.getSeats() != null) {
            Set<String> currentSeats = new HashSet<>();
            if (event.getBookedSeats() != null && !event.getBookedSeats().isBlank()) {
                currentSeats.addAll(Arrays.asList(event.getBookedSeats().split(",")));
            }

            currentSeats.removeAll(Arrays.asList(booking.getSeats().split(",")));
            event.setBookedSeats(String.join(",", currentSeats));
            eventRepo.save(event);
        }

        bookingRepo.delete(booking);
        return ResponseEntity.ok("Booking cancelled");
    }
}
