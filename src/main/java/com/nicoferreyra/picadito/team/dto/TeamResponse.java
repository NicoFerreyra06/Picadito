package com.nicoferreyra.picadito.team.dto;

public record TeamResponse(
        Long id,
        String name,
        String inviteCode,
        int votingHours
) {
}
