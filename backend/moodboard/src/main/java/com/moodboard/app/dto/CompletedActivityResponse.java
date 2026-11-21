package com.moodboard.app.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@AllArgsConstructor
public class CompletedActivityResponse {
    private LocalDate completedDate;
    private Long activityId;
    private String title;
}
