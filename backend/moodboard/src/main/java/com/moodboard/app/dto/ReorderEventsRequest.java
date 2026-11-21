package com.moodboard.app.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ReorderEventsRequest {
    @NotEmpty
    @Size(max = 200)
    private List<Long> eventIds;
}
