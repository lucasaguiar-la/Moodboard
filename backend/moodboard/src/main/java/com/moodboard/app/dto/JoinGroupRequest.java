package com.moodboard.app.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class JoinGroupRequest {
    @NotBlank
    @Size(max = 32)
    private String inviteCode;
    private int userId;
}
