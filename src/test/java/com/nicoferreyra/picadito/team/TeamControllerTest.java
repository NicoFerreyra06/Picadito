package com.nicoferreyra.picadito.team;

import com.jayway.jsonpath.JsonPath;
import com.nicoferreyra.picadito.auth.RefreshTokenRepository;
import com.nicoferreyra.picadito.auth.UserRepository;
import com.nicoferreyra.picadito.config.MyTestConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.List;

import static org.hamcrest.Matchers.hasLength;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(MyTestConfiguration.class)
@ActiveProfiles("test")
public class TeamControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private TeamRepository teamRepository;
    @Autowired
    private MembershipRepository membershipRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @BeforeEach
    void setUp() {
        membershipRepository.deleteAll();
        teamRepository.deleteAll();
        refreshTokenRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void createTeam_validBody_returns201() throws Exception {
        registerUser("nico@gmail.com").andExpect(status().isCreated());

        String json = loginUser("nico@gmail.com", "123456789").andReturn().getResponse().getContentAsString();

        String accessToken = JsonPath.read(json, "$.accessToken");

        String body = """
                {"name": "  teamTest  "}
                """;

        mockMvc.perform(post("/api/v1/teams")
                .header("Authorization", "Bearer " + accessToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body)).andExpect(status().isCreated())
                    .andExpect(jsonPath("$.name").value("teamTest"))
                    .andExpect(jsonPath("$.id").isNumber())
                    .andExpect(jsonPath("$.inviteCode").value(hasLength(8)))
                    .andExpect(jsonPath("$.votingHours").value(48));

        List<Membership> memberships = membershipRepository.findAll();
        assertEquals(1, memberships.size());

        Membership membership = memberships.getFirst();

        assertEquals(true, membership.getActive());
        assertEquals(TeamRole.ADMIN, membership.getRole());
    }

    @Test
    void createTeam_withoutToken_returns401() throws Exception {
        String body = """
                {"name": "teamTest"}
                """;

        mockMvc.perform(post("/api/v1/teams")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void createTeam_blankName_returns400() throws Exception {
        registerUser("nico@gmail.com").andExpect(status().isCreated());

        String json = loginUser("nico@gmail.com", "123456789").andReturn().getResponse().getContentAsString();
        String accessToken = JsonPath.read(json, "$.accessToken");

        String body = """
                {"name": "   "}
                """;

        mockMvc.perform(post("/api/v1/teams")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("name"));
    }

    private ResultActions registerUser(String email) throws Exception {
        String body = """
                {
                  "email": "%s",
                  "password": "123456789",
                  "name": "nombre"
                }
                """.formatted(email);

        return mockMvc.perform(post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }

    private ResultActions loginUser(String email, String password) throws Exception {
        String body = """
                {
                  "email": "%s",
                  "password": "%s"
                }
                """.formatted(email, password);

        return mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }
}
