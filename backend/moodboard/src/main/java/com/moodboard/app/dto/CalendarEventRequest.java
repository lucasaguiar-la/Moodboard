package com.moodboard.app.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Setter
public class CalendarEventRequest {
    @NotBlank
    @Size(max = 150)
    private String title;
    @Size(max = 1000)
    private String description;
    @NotNull
    private LocalDate eventDate;
    private LocalTime eventTime;
    private int userId;
}
