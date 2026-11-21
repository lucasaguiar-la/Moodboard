package com.moodboard.app.dto;

import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Setter
@Getter
public class NoteRequest {
    @Size(max = 255)

    private String title;
    @Size(max = 5000)
    private String content;
    private Long userId;
    @Size(max = 8)
    private List<Integer> moodIds;
    private LocalDateTime createdAt;

}
