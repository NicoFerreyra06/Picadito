package com.nicoferreyra.picadito.auth;

import com.nicoferreyra.picadito.config.MyTestConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import static org.junit.jupiter.api.Assertions.*;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

@SpringBootTest
@Import(MyTestConfiguration.class)
@ActiveProfiles("test")
public class RefreshTokenServiceTest {

    @Autowired private RefreshTokenService refreshTokenService;
    @Autowired private UserRepository userRepository;
    @Autowired private RefreshTokenRepository refreshTokenRepository;

    @BeforeEach
    public void setUp() {
        refreshTokenRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    public void createToken_returnsValidToken() {
        User user = User.builder()
                .email("test@gmail")
                .name("test")
                .hash("x").build();

        userRepository.save(user);

        String token = refreshTokenService.generateToken(user);

        List<RefreshToken> refreshTokens = refreshTokenRepository.findAll();
        assertEquals(1, refreshTokens.size());

        //validates that it is hashed
        RefreshToken refreshToken = refreshTokens.getFirst();
        assertNotEquals(token, refreshToken.getTokenHash());

        Instant now = Instant.now();
        assertTrue(refreshToken.isUsable(now.plus(Duration.ofDays(6)))); //It serves, It hasn't expired yet.
        assertFalse(refreshToken.isUsable(now.plus(Duration.ofDays(8)))); //It doesn't work, it expired
    }

}
