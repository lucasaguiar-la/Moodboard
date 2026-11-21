package com.moodboard.app.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SharedListItemRequest {
    @NotBlank
    @Size(max = 150)
    private String title;
    @NotNull
    private Long listId;
    private int userId;
}
