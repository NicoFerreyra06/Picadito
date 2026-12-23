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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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

    @Test
    void refresh_validToken_returns200() throws Exception {
        registerUser("email@gmail.com").andExpect(status().isCreated());

        String json = loginUser("email@gmail.com", "123456789").andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String tokenViejo = JsonPath.read(json, "$.refreshToken");

        String jsonNuevo = refreshToken(tokenViejo)
                .andExpect(status().isOk())
                .andReturn().getResponse()
                .getContentAsString();

        String tokenNuevo = JsonPath.read(jsonNuevo, "$.refreshToken");

        assertNotEquals(tokenViejo, tokenNuevo);
    }

    @Test
    void refresh_usedToken_returns401() throws Exception {
        registerUser("email@gmail.com").andExpect(status().isCreated());

        String json = loginUser("email@gmail.com", "123456789").andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String tokenViejo = JsonPath.read(json, "$.refreshToken");

        refreshToken(tokenViejo)
                .andExpect(status().isOk());

        refreshToken(tokenViejo)
                .andExpect(status().isUnauthorized());
    }

    @Test
    void refresh_unknownToken_returns401() throws Exception {
        registerUser("email@gmail.com").andExpect(status().isCreated());

        refreshToken("x").andExpect(status().isUnauthorized());
    }

    @Test
    void refresh_fullRotation_tokens_returns200() throws Exception {
        registerUser("nico@gmail.com").andExpect(status().isCreated());

        String json1 = loginUser("nico@gmail.com", "123456789")
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();

        String refreshToken1 = JsonPath.read(json1, "$.refreshToken");

        String json2 = refreshToken(refreshToken1)
                .andExpect(status().isOk())
                .andReturn().getResponse()
                .getContentAsString();

        String accessToken2 =  JsonPath.read(json2, "$.accessToken");
        String refreshToken2 = JsonPath.read(json2, "$.refreshToken");

        // Peticion a /api/v1/me
        getMe(accessToken2).andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("nico@gmail.com"));

        refreshToken(refreshToken1).andExpect(status().isUnauthorized());

        refreshToken(refreshToken2).andExpect(status().isOk());
    }

    @Test
    void logout_validToken_returns200() throws Exception {
        registerUser("nico@gmail.com").andExpect(status().isCreated());

        String json = loginUser("nico@gmail.com", "123456789")
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();

        String refreshToken = JsonPath.read(json, "$.refreshToken");

        logout(refreshToken).andExpect(status().isNoContent());
    }

    @Test
    void logout_validToken_revokesRefreshToken () throws Exception {
        registerUser("nico@gmail.com").andExpect(status().isCreated());

        String json = loginUser("nico@gmail.com", "123456789")
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();

        String refreshToken = JsonPath.read(json, "$.refreshToken");

        logout(refreshToken).andExpect(status().isNoContent());
        refreshToken(refreshToken).andExpect(status().isUnauthorized());
    }

    @Test
    void logout_unknownToken_returns204 () throws Exception {
        logout("%s".formatted("a").repeat(40)).andExpect(status().isNoContent());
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

    private ResultActions refreshToken(String token) throws Exception {
        String body = """
                {
                  "refreshToken": "%s"
                }
        """.formatted(token);

        return mockMvc.perform(post("/api/v1/auth/refresh")
                .header("Authorization", "Bearer x") // simula un access token vencido
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }

    private ResultActions logout (String token) throws Exception {
        String body = """
                {
                  "refreshToken": "%s"
                }
        """.formatted(token);

        return mockMvc.perform(post("/api/v1/auth/logout")
                .header("Authorization", "Bearer x")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }

    private ResultActions getMe(String accessToken) throws Exception {
        return mockMvc.perform(get("/api/v1/me")
                        .header("Authorization", "Bearer " + accessToken));

    }
}
