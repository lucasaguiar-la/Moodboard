package com.moodboard.app.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ReorderEventsRequest {
    private List<Long> eventIds;
}
