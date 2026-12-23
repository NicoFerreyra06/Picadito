package com.nicoferreyra.picadito.auth;

import com.jayway.jsonpath.JsonPath;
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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(MyTestConfiguration.class)
@ActiveProfiles("test")
public class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @BeforeEach
    public void setup() {
        refreshTokenRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void getMe_validToken_returns200() throws Exception {
        registerUser("nico@gmail.com").andExpect(status().isCreated());

        String json = loginUser("nico@gmail.com", "123456789")
                .andReturn().getResponse().getContentAsString();

        String accessToken = JsonPath.read(json, "$.accessToken");

        mockMvc.perform(get("/api/v1/me")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("nico@gmail.com"));
    }

    @Test
    void getMe_withoutToken_returns401() throws Exception {
        mockMvc.perform(get("/api/v1/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void  getMe_alteredToken_returns401() throws Exception {
        registerUser("nico@gmail.com").andExpect(status().isCreated());

        String json = loginUser("nico@gmail.com", "123456789")
                .andReturn().getResponse().getContentAsString();

        String accessToken = JsonPath.read(json, "$.accessToken");

        mockMvc.perform(get("/api/v1/me")
                        .header("Authorization", "Bearer " + accessToken + "x"))
                .andExpect(status().isUnauthorized());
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
