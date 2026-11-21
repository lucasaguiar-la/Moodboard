package com.moodboard.app.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateSharedListItemRequest {
    private String title;
    private int userId;
}
