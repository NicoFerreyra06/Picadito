package com.nicoferreyra.picadito.auth;

import com.nicoferreyra.picadito.auth.dto.LoginRequest;
import com.nicoferreyra.picadito.auth.dto.RefreshRequest;
import com.nicoferreyra.picadito.auth.dto.TokenResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;

    public TokenResponse login (LoginRequest loginRequest) {

        User user = userRepository.findByEmail(loginRequest.email())
                .orElseThrow(InvalidCredentialsException::new);

        if (!passwordEncoder.matches(loginRequest.password(), user.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }

        return new TokenResponse(jwtService.generateToken(user),
                refreshTokenService.generateToken(user));
    }

    @Transactional
    public TokenResponse refreshToken (String refreshToken) {
        User user = refreshTokenService.redeemToken(refreshToken);

        return new TokenResponse(jwtService.generateToken(user),
                refreshTokenService.generateToken(user));
    }

    @Transactional
    public void logOut (String refreshToken) {
        refreshTokenService.revokeToken(refreshToken);
    }
}
