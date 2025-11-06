package com.ira.service;

import com.ira.exception.InvalidPasswordException;
import com.ira.exception.UserNotFoundException;
import com.ira.model.User;
import com.ira.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.Date;
import java.util.UUID;

@Service
public class AuthService {

    private final UserRepository userRepo;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthService(UserRepository userRepo, PasswordEncoder encoder, JwtService jwt) {
        this.userRepo = userRepo;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    public User register(String username, String password) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(encoder.encode(password));
        user.setCreatedBy("System");
        user.setCreatedDt(new Date());
        user.setApiKey(UUID.randomUUID().toString()); // generate API Key unik
        return userRepo.save(user);
    }

    public String login(String username, String password) {
        User user = userRepo.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException("User tidak ditemukan"));

        if (!encoder.matches(password, user.getPassword())) {
            throw new InvalidPasswordException("Password salah");
        }

        return jwt.generateToken(username);
    }
}
