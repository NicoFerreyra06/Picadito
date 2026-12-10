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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(MyTestConfiguration.class)
@ActiveProfiles("test")
public class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    public void setup() {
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
}
