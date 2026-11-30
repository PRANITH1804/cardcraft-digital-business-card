package com.pranith.cardcraft.controller;

import com.pranith.cardcraft.dto.AuthDtos.AuthResponse;
import com.pranith.cardcraft.dto.AuthDtos.LoginRequest;
import com.pranith.cardcraft.dto.AuthDtos.RegisterRequest;
import com.pranith.cardcraft.exception.ApiExceptions.ConflictException;
import com.pranith.cardcraft.model.AppUser;
import com.pranith.cardcraft.repository.UserRepository;
import com.pranith.cardcraft.security.JwtService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthController(AuthenticationManager authenticationManager,
                          UserRepository userRepository,
                          PasswordEncoder passwordEncoder,
                          JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new ConflictException("An account with this email already exists");
        }
        AppUser user = userRepository.save(
                new AppUser(request.name().trim(), email, passwordEncoder.encode(request.password())));
        return authenticate(user.getEmail(), request.password());
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authenticate(request.email().trim().toLowerCase(), request.password());
    }

    private AuthResponse authenticate(String email, String password) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, password));
        UserDetails principal = (UserDetails) authentication.getPrincipal();
        AppUser user = userRepository.findByEmail(principal.getUsername()).orElseThrow();
        return new AuthResponse(jwtService.generateToken(principal), "Bearer", user.getName(), user.getEmail(),
                jwtService.getExpirationMs());
    }
}
