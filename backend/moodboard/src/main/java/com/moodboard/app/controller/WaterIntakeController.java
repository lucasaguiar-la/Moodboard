package com.moodboard.app.controller;

import com.moodboard.app.dto.WaterResponse;
import com.moodboard.app.security.AccessGuard;
import com.moodboard.app.service.WaterIntakeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

@RestController
@RequestMapping("/api/water")
public class WaterIntakeController {

    @Autowired
    private WaterIntakeService waterIntakeService;

    private LocalDate parseOrToday(String date) {
        return date != null ? LocalDate.parse(date) : LocalDate.now(ZoneId.of("America/Sao_Paulo"));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<WaterResponse> getToday(@PathVariable int userId,
                                                  @RequestParam(required = false) String date,
                                                  @RequestAttribute("userId") Integer authUserId) {
        AccessGuard.requireSelf(userId, authUserId);
        return ResponseEntity.ok(waterIntakeService.getCount(userId, parseOrToday(date)));
    }

    @PostMapping("/increment")
    public ResponseEntity<WaterResponse> increment(@RequestParam(required = false) String date,
                                                   @RequestAttribute("userId") Integer authUserId) {
        return ResponseEntity.ok(waterIntakeService.increment(authUserId, parseOrToday(date)));
    }

    @PostMapping("/decrement")
    public ResponseEntity<WaterResponse> decrement(@RequestParam(required = false) String date,
                                                   @RequestAttribute("userId") Integer authUserId) {
        return ResponseEntity.ok(waterIntakeService.decrement(authUserId, parseOrToday(date)));
    }

    @GetMapping("/user/{userId}/month")
    public ResponseEntity<List<WaterResponse>> getMonth(@PathVariable int userId,
                                                        @RequestParam int year,
                                                        @RequestParam int month,
                                                        @RequestAttribute("userId") Integer authUserId) {
        AccessGuard.requireSelf(userId, authUserId);
        if (month < 1 || month > 12) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(waterIntakeService.getMonth(userId, year, month));
    }

    @GetMapping("/user/{userId}/history")
    public ResponseEntity<List<WaterResponse>> getHistory(@PathVariable int userId,
                                                          @RequestParam(defaultValue = "7") int days,
                                                          @RequestAttribute("userId") Integer authUserId) {
        AccessGuard.requireSelf(userId, authUserId);
        return ResponseEntity.ok(waterIntakeService.getHistory(userId, Math.max(1, Math.min(days, 365))));
    }
}
