package com.nicoferreyra.picadito.auth;

import com.nicoferreyra.picadito.config.MyTestConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.ActiveProfiles;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@Import(MyTestConfiguration.class)
@ActiveProfiles("test")
public class JwtServiceTest {

    @Autowired JwtService jwtService;
    @Autowired JwtDecoder decoder;

    @Test
    public void createToken_returnsValidToken() {
        User user = User.builder()
                .email("test@gmail")
                .name("test").build();

        String token = jwtService.generateToken(user);
        Jwt decode = decoder.decode(token);

        assertEquals("test@gmail", decode.getSubject());
        assertEquals(Duration.ofMinutes(15),
                Duration.between(decode.getIssuedAt(), decode.getExpiresAt()));

    }
}
