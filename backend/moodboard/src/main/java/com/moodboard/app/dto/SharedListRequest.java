package com.moodboard.app.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SharedListRequest {
    @NotBlank
    @Size(max = 100)
    private String name;
    @NotNull
    private Long groupId;
    private int userId;
}
