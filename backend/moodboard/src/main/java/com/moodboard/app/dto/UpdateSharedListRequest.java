package com.moodboard.app.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateSharedListRequest {
    private String name;
    private int userId;
}
