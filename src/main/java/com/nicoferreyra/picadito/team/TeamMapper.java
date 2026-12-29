package com.nicoferreyra.picadito.team;

import com.nicoferreyra.picadito.team.dto.TeamResponse;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface TeamMapper {

    TeamResponse toResponse(Team team);
}
