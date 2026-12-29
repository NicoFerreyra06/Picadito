package com.nicoferreyra.picadito.team;

import com.nicoferreyra.picadito.auth.User;
import com.nicoferreyra.picadito.auth.UserNotFoundException;
import com.nicoferreyra.picadito.auth.UserRepository;
import com.nicoferreyra.picadito.team.dto.TeamRequest;
import com.nicoferreyra.picadito.team.dto.TeamResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TeamService {

    private final TeamMapper teamMapper;
    private final InviteCodeGenerator inviteCodeGenerator;

    private final TeamRepository teamRepository;
    private final MembershipRepository membershipRepository;
    private final UserRepository userRepository;

    private static final int MAX_CODE_ATTEMPTS = 5;

    @Transactional
    public TeamResponse create(TeamRequest teamRequest, Long userId) {

        User user = userRepository.findById(userId).orElseThrow(UserNotFoundException::new);

        String codeUnique = generateUniqueInviteCode();

        Team teamSaved = teamRepository.save(Team.builder().
                name(teamRequest.name())
                .inviteCode(codeUnique)
                .build());

        membershipRepository.save(Membership.builder().user(user).team(teamSaved).role(TeamRole.ADMIN).build());

        return teamMapper.toResponse(teamSaved);
    }

    private String generateUniqueInviteCode(){

        for (int i = 0; i < MAX_CODE_ATTEMPTS; i++){
            String inviteCode = inviteCodeGenerator.generate();

            if (!teamRepository.existsByInviteCode(inviteCode)){
                return inviteCode;
            }
        }
        throw new InviteCodeGenerationException();
    }
}
