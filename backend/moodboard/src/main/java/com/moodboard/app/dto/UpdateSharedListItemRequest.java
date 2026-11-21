package com.moodboard.app.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateSharedListItemRequest {
    @NotBlank
    @Size(max = 150)
    private String title;
    private int userId;
}
