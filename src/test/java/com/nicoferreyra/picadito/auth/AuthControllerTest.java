package com.nicoferreyra.picadito.auth;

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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@AutoConfigureMockMvc
@Import(MyTestConfiguration.class)
@ActiveProfiles("test")
public class AuthControllerTest {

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
    void registerUser_validBody_returns201() throws Exception {
        registerUser("juju@gmail.com")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("juju@gmail.com"))
                .andExpect(jsonPath("$.name").value("nombre"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    @Test
    void registerUser_emailDuplicated_returns409() throws Exception {
        registerUser("juju@gmail.com").andExpect(status().isCreated());

        registerUser("juju@gmail.com").andExpect(status().isConflict());
    }

    @Test
    void registerUser_standarizedEmail_returns409() throws Exception {
        registerUser("EMAIL@gMail.com ").andExpect(status().isCreated());
        registerUser("email@gmail.com").andExpect(status().isConflict());
    }

    @Test
    void registerUser_emailInvalid_returns400() throws Exception {
        registerUser("email")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("email"));
    }

    @Test
    void registerUser_emailNull_returns400() throws Exception {
        String body = """
                {
                  "password": "123456789",
                  "name": "nombre"
                }
                """;

        mockMvc.perform(post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.errors[0].field").value("email"));
    }

    @Test
    void registerUser_passwordExceedsMaxBytes_returns400() throws Exception {
        String body = """
                {
                  "email": "nico@gmail.com",
                  "password": "%s",
                  "name": "nombre"
                }
                """.formatted("ñ".repeat(40));

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("password"));
    }

    @Test
    void loginUser_validBody_returns200() throws Exception {
        registerUser("email@gmail.com").andExpect(status().isCreated());
        loginUser("email@gmail.com", "123456789").andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.refreshToken").isNotEmpty());
    }


    @Test
    void loginUser_invalidEmail_returns401() throws Exception {
        registerUser("email@gmail.com").andExpect(status().isCreated());

        loginUser("emailInvalid@gmail.com", "123456789").andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.title").value("Credenciales incorrectas"));

    }

    @Test
    void loginUser_invalidPassword_returns401() throws Exception {
        registerUser("email@gmail.com").andExpect(status().isCreated());

        loginUser("email@gmail.com", "password").andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.title").value("Credenciales incorrectas"));

    }

    @Test
    void loginUser_passwordExceedsMaxBytes400() throws Exception {
        registerUser("email@gmail.com").andExpect(status().isCreated());

        loginUser("email@gmail.com", "%s".formatted("ñ").repeat(40))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("password"));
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
