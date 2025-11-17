package org.example.morocco_ascendant_platform.controller;

import org.example.morocco_ascendant_platform.dto.auth.JwtAuthenticationResponse;
import org.example.morocco_ascendant_platform.dto.auth.LoginRequest;
import org.example.morocco_ascendant_platform.dto.auth.RegisterRequest;
import org.example.morocco_ascendant_platform.enums.Role;
import org.example.morocco_ascendant_platform.model.User;
import org.example.morocco_ascendant_platform.model.VerificationToken;
import org.example.morocco_ascendant_platform.repository.UserRepository;
import org.example.morocco_ascendant_platform.repository.VerificationTokenRepository;
import org.example.morocco_ascendant_platform.security.JwtTokenProvider;
import org.example.morocco_ascendant_platform.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.time.LocalDateTime;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    AuthenticationManager authenticationManager;

    @Autowired
    UserRepository userRepository;

    @Autowired
    PasswordEncoder passwordEncoder;

    @Autowired
    JwtTokenProvider tokenProvider;

    @Autowired
    VerificationTokenRepository verificationTokenRepository;

    @Autowired
    EmailService emailService;

    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@RequestBody LoginRequest loginRequest) {

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getEmail(),
                        loginRequest.getPassword()
                )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        String jwt = tokenProvider.generateToken(authentication);
        logger.info("User logged in successfully: {}", loginRequest.getEmail());
        return ResponseEntity.ok(new JwtAuthenticationResponse(jwt, "Bearer"));
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody RegisterRequest registerRequest) {
        if(userRepository.findByEmail(registerRequest.getEmail()).isPresent()) {
            logger.warn("Registration attempt with existing email: {}", registerRequest.getEmail());
            return new ResponseEntity<>("Email Address already in use!", HttpStatus.BAD_REQUEST);
        }

        User user = new User();
        user.setName(registerRequest.getName());
        user.setEmail(registerRequest.getEmail());
        user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        user.setRole(Role.USER);
        user.setEnabled(false);

        User result = userRepository.save(user);
        logger.info("User registered successfully: {}", result.getEmail());

        VerificationToken verificationToken = new VerificationToken(result);
        verificationTokenRepository.save(verificationToken);

        String appUrl = ServletUriComponentsBuilder.fromCurrentContextPath().build().toUriString();
        String confirmationUrl = appUrl + "/api/auth/confirm?token=" + verificationToken.getToken();

        emailService.sendEmail(user.getEmail(), "Complete your Registration!", "To confirm your email address, please click the link below:\n" + confirmationUrl);
        logger.info("Verification email sent to: {}", user.getEmail());

        return new ResponseEntity<>("User registered successfully. Please check your email to verify your account.", HttpStatus.OK);
    }

    @GetMapping("/confirm")
    public ResponseEntity<?> confirmUserAccount(@RequestParam("token") String token) {
        Optional<VerificationToken> verificationTokenOptional = verificationTokenRepository.findByToken(token);

        if (verificationTokenOptional.isEmpty()) {
            logger.warn("Account confirmation failed: Invalid token provided: {}", token);
            return new ResponseEntity<>("Invalid token.", HttpStatus.BAD_REQUEST);
        }

        VerificationToken verificationToken = verificationTokenOptional.get();

        if (verificationToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            verificationTokenRepository.delete(verificationToken);
            logger.warn("Account confirmation failed: Expired token provided: {}", token);
            return new ResponseEntity<>("Token has expired. Please register again.", HttpStatus.BAD_REQUEST);
        }

        User user = verificationToken.getUser();
        user.setEnabled(true);
        userRepository.save(user);

        verificationTokenRepository.delete(verificationToken);
        logger.info("Account verified successfully for user: {}", user.getEmail());

        return new ResponseEntity<>("Account verified successfully!", HttpStatus.OK);
    }
}
