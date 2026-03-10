package com.example.ticket.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "event")
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String date;

    private int totalSeats;          // Total seat capacity
    private String bookedSeats;      // Comma-separated seat numbers (e.g. "A1,A2,B3")

    // Optional: This can be derived dynamically
    public int getAvailableTickets() {
        if (bookedSeats == null || bookedSeats.isEmpty()) {
            return totalSeats;
        }
        return totalSeats - bookedSeats.split(",").length;
    }

    // Getters and Setters

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDate() {
        return date;
    }

    public int getTotalSeats() {
        return totalSeats;
    }

    public String getBookedSeats() {
        return bookedSeats;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public void setTotalSeats(int totalSeats) {
        this.totalSeats = totalSeats;
    }

    public void setBookedSeats(String bookedSeats) {
        this.bookedSeats = bookedSeats;
    }
}
