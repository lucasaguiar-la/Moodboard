package com.moodboard.app.controller;

import com.moodboard.app.dto.ActivityRequest;
import com.moodboard.app.dto.ActivityResponse;
import com.moodboard.app.dto.CompletedActivityResponse;
import com.moodboard.app.model.Activity;
import com.moodboard.app.security.AccessGuard;
import com.moodboard.app.service.ActivityService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/activities")
public class ActivityController {

    @Autowired
    private ActivityService activityService;

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ActivityResponse>> getActivities(@PathVariable int userId,
                                                                @RequestAttribute("userId") Integer authUserId) {
        AccessGuard.requireSelf(userId, authUserId);
        return ResponseEntity.ok(activityService.getActivitiesByUser(userId));
    }

    @PostMapping
    public ResponseEntity<Activity> createActivity(@Valid @RequestBody ActivityRequest request,
                                                   @RequestAttribute("userId") Integer authUserId) {
        request.setUserId(authUserId);
        return new ResponseEntity<>(activityService.createActivity(request), HttpStatus.CREATED);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteActivity(@PathVariable Long id,
                                               @RequestAttribute("userId") Integer authUserId) {
        activityService.deleteActivity(id, authUserId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/complete")
    public ResponseEntity<Void> completeActivity(@PathVariable Long id,
                                                 @RequestAttribute("userId") Integer authUserId) {
        activityService.completeActivity(id, authUserId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}/complete/today")
    public ResponseEntity<Void> uncompleteActivity(@PathVariable Long id,
                                                   @RequestAttribute("userId") Integer authUserId) {
        activityService.uncompleteActivity(id, authUserId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/user/{userId}/streak")
    public ResponseEntity<Map<String, Integer>> getStreak(@PathVariable int userId,
                                                          @RequestAttribute("userId") Integer authUserId) {
        AccessGuard.requireSelf(userId, authUserId);
        return ResponseEntity.ok(Map.of("streak", activityService.getStreak(userId)));
    }

    @GetMapping("/user/{userId}/completions")
    public ResponseEntity<List<CompletedActivityResponse>> getCompletions(
            @PathVariable int userId,
            @RequestParam int year,
            @RequestParam int month,
            @RequestAttribute("userId") Integer authUserId) {
        AccessGuard.requireSelf(userId, authUserId);
        return ResponseEntity.ok(activityService.getCompletionsByMonth(userId, year, month));
    }

    @GetMapping("/user/{userId}/completed-dates")
    public ResponseEntity<List<LocalDate>> getCompletedDates(
            @PathVariable int userId,
            @RequestParam int year,
            @RequestParam int month,
            @RequestAttribute("userId") Integer authUserId) {
        AccessGuard.requireSelf(userId, authUserId);
        return ResponseEntity.ok(activityService.getCompletedDatesByMonth(userId, year, month));
    }
}
