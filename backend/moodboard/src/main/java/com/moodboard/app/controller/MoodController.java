package com.moodboard.app.controller;

import com.moodboard.app.dto.MoodHistoryResponse;
import com.moodboard.app.model.MoodTag;
import com.moodboard.app.service.MoodService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/moods")
@CrossOrigin(origins = "*")
public class MoodController {

    @Autowired
    private MoodService moodService;

    @GetMapping
    public ResponseEntity<List<MoodTag>> getAllMoodTags() {
        return ResponseEntity.ok(moodService.getAllMoodTags());
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<MoodHistoryResponse>> getMoodHistory(
            @PathVariable int userId,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month) {
        return ResponseEntity.ok(moodService.getMoodHistory(userId, year, month));
    }
}
