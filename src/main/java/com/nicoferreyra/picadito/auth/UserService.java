package com.nicoferreyra.picadito.auth;

import com.nicoferreyra.picadito.auth.dto.RegisterRequest;
import com.nicoferreyra.picadito.auth.dto.UserResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;

    public UserResponse registerUser(RegisterRequest registerRequest) {

        if (userRepository.existsByEmail(registerRequest.email())) throw new EmailAlreadyUsedException(registerRequest.email());

        User user = User.builder()
                .email(registerRequest.email())
                .name(registerRequest.name())
                .hash(passwordEncoder.encode(registerRequest.password()))
                .build();

        User userSaved;
        try {
            userSaved = userRepository.save(user);
        } catch (DataIntegrityViolationException e) {
            throw new EmailAlreadyUsedException(registerRequest.email());
        }

        return UserResponse.from(userSaved);
    }

    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id).orElseThrow(UserNotFoundException::new);
        return UserResponse.from(user);
    }
}
