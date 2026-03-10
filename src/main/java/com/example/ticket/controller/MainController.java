package com.example.ticket.controller;

import com.example.ticket.entity.Booking;
import com.example.ticket.entity.Event;
import com.example.ticket.entity.User;
import com.example.ticket.repository.BookingRepository;
import com.example.ticket.repository.EventRepository;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@Controller
public class MainController {

    @Autowired
    private EventRepository eventRepo;

    @Autowired
    private BookingRepository bookingRepo;

    // ✅ Redirect to index.html if logged in, else login.html
    @GetMapping("/")
    public String home(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) return "redirect:/login.html";
        return "redirect:/index.html";
    }

    // ✅ Redirect to static booking page with eventId in query param
    @GetMapping("/book/{id}")
    public String bookRedirect(@PathVariable Long id, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) return "redirect:/login.html";

        return "redirect:/book.html?eventId=" + id;
    }

    // ✅ Redirect to my bookings page (JS will fetch bookings using REST API)
    @GetMapping("/my-bookings")
    public String viewBookings(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) return "redirect:/login.html";

        return "redirect:/mybookings.html";
    }

    // ✅ Cancel booking and update seats
    @GetMapping("/cancel/{id}")
    public String cancelBooking(@PathVariable Long id, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) return "redirect:/login.html";

        Booking booking = bookingRepo.findById(id).orElse(null);
        if (booking != null && booking.getUser().getId().equals(user.getId())) {
            Event event = booking.getEvent();

            Set<String> current = new HashSet<>();
            if (event.getBookedSeats() != null && !event.getBookedSeats().isEmpty()) {
                current.addAll(Arrays.asList(event.getBookedSeats().split(",")));
            }

            if (booking.getSeats() != null) {
                current.removeAll(Arrays.asList(booking.getSeats().split(",")));
            }

            event.setBookedSeats(String.join(",", current));
            eventRepo.save(event);

            bookingRepo.delete(booking);
        }

        return "redirect:/mybookings.html";
    }

    // ✅ Redirect to add event form if admin
    @GetMapping("/admin/add-event")
    public String addEventForm(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || user.getRole() != User.Role.ADMIN)
            return "redirect:/login.html";

        return "redirect:/add-event.html";
    }
}
