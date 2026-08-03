package com.meudiario.Diary.controller;

import com.meudiario.Diary.dto.WaterResponse;
import com.meudiario.Diary.service.WaterIntakeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

@RestController
@RequestMapping("/api/water")
@CrossOrigin(origins = "*")
public class WaterIntakeController {

    @Autowired
    private WaterIntakeService waterIntakeService;

    private LocalDate parseOrToday(String date) {
        return date != null ? LocalDate.parse(date) : LocalDate.now(ZoneId.of("America/Sao_Paulo"));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<WaterResponse> getToday(@PathVariable int userId, @RequestParam(required = false) String date) {
        return ResponseEntity.ok(waterIntakeService.getCount(userId, parseOrToday(date)));
    }

    @PostMapping("/increment")
    public ResponseEntity<WaterResponse> increment(@RequestParam int userId, @RequestParam(required = false) String date) {
        return ResponseEntity.ok(waterIntakeService.increment(userId, parseOrToday(date)));
    }

    @PostMapping("/decrement")
    public ResponseEntity<WaterResponse> decrement(@RequestParam int userId, @RequestParam(required = false) String date) {
        return ResponseEntity.ok(waterIntakeService.decrement(userId, parseOrToday(date)));
    }

    @GetMapping("/user/{userId}/history")
    public ResponseEntity<List<WaterResponse>> getHistory(@PathVariable int userId,
                                                           @RequestParam(defaultValue = "7") int days) {
        return ResponseEntity.ok(waterIntakeService.getHistory(userId, days));
    }
}
