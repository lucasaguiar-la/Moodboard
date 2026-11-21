package com.moodboard.app.dto;

import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class NoteUpdateRequest {
    @Size(max = 255)
    private String title;
    @Size(max = 5000)
    private String content;
}
