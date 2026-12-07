package com.moodboard.app.controller;

import com.moodboard.app.dto.CalendarEventRequest;
import com.moodboard.app.dto.CalendarEventUpdateRequest;
import com.moodboard.app.dto.EventCompletedRequest;
import com.moodboard.app.dto.ReorderEventsRequest;
import com.moodboard.app.model.CalendarEvent;
import com.moodboard.app.security.AccessGuard;
import com.moodboard.app.service.CalendarEventService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/events")
public class CalendarEventController {

    @Autowired
    private CalendarEventService eventService;

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<CalendarEvent>> getEvents(
            @PathVariable int userId,
            @RequestParam int year,
            @RequestParam int month,
            @RequestAttribute("userId") Integer authUserId) {
        AccessGuard.requireSelf(userId, authUserId);
        return ResponseEntity.ok(eventService.getEventsByMonth(userId, year, month));
    }

    @PostMapping
    public ResponseEntity<CalendarEvent> createEvent(@Valid @RequestBody CalendarEventRequest request,
                                                     @RequestAttribute("userId") Integer authUserId) {
        request.setUserId(authUserId);
        return new ResponseEntity<>(eventService.createEvent(request), HttpStatus.CREATED);
    }

    @PutMapping("/reorder")
    public ResponseEntity<Void> reorderEvents(@Valid @RequestBody ReorderEventsRequest request,
                                              @RequestAttribute("userId") Integer authUserId) {
        eventService.reorderEvents(request.getEventIds(), authUserId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<CalendarEvent> updateEvent(@PathVariable Long id,
                                                     @Valid @RequestBody CalendarEventUpdateRequest request,
                                                     @RequestAttribute("userId") Integer authUserId) {
        return ResponseEntity.ok(eventService.updateEvent(id, request, authUserId));
    }

    @PutMapping("/{id}/completed")
    public ResponseEntity<CalendarEvent> setCompleted(@PathVariable Long id,
                                                      @Valid @RequestBody EventCompletedRequest request,
                                                      @RequestAttribute("userId") Integer authUserId) {
        return ResponseEntity.ok(eventService.setCompleted(id, request.getCompleted(), authUserId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEvent(@PathVariable Long id,
                                            @RequestAttribute("userId") Integer authUserId) {
        eventService.deleteEvent(id, authUserId);
        return ResponseEntity.noContent().build();
    }
}
