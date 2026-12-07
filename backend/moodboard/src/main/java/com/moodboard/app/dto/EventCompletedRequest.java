package com.moodboard.app.dto;

import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EventCompletedRequest {
    @NotNull
    private Boolean completed;
}
