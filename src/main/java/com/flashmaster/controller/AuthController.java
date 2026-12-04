package com.flashmaster.controller;

import com.flashmaster.dto.LoginRequest;
import com.flashmaster.dto.RegisterRequest;
import com.flashmaster.dto.TokenResponse;
import com.flashmaster.model.User;
import com.flashmaster.repository.UserRepository;
import com.flashmaster.security.JwtService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @PostMapping("/register")
    public ResponseEntity<TokenResponse> register(@Valid @RequestBody RegisterRequest req) {
        String email = req.email().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "E-mail já cadastrado");
        }
        User u = new User();
        u.setNome(req.nome());
        u.setEmail(email);
        u.setSenha(passwordEncoder.encode(req.senha()));
        userRepository.save(u);
        return ResponseEntity.status(HttpStatus.CREATED).body(new TokenResponse(jwtService.gerar(u), "Bearer"));
    }

    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest req) {
        User u = userRepository.findByEmail(req.email().trim().toLowerCase())
                .filter(x -> passwordEncoder.matches(req.senha(), x.getSenha()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "E-mail ou senha inválidos"));
        return new TokenResponse(jwtService.gerar(u), "Bearer");
    }
}
