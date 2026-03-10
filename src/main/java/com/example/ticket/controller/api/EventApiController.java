package com.example.ticket.controller.api;

import com.example.ticket.entity.Event;
import com.example.ticket.repository.EventRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/events")
public class EventApiController {

    @Autowired
    private EventRepository eventRepo;

    // GET all events
    @GetMapping
    public List<Event> getAllEvents() {
        return eventRepo.findAll();
    }

    // POST a new event (for admin usage)
    @PostMapping
    public ResponseEntity<Event> addEvent(@RequestBody Event event) {
        Event savedEvent = eventRepo.save(event);
        return ResponseEntity.ok(savedEvent);
    }

    // ✅ GET event by ID — used to show seat availability
    @GetMapping("/{id}")
    public ResponseEntity<Event> getEventById(@PathVariable Long id) {
        return eventRepo.findById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
}
