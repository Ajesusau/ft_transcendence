package fr._42.transcendence.userservice.service;

import fr._42.transcendence.userservice.config.JwtUtils;
import fr._42.transcendence.userservice.dto.RegisterRequest;
import fr._42.transcendence.userservice.entity.User;
import fr._42.transcendence.userservice.exception.InvalidCredentialsException;
import fr._42.transcendence.userservice.exception.UserAlreadyExistsException;
import fr._42.transcendence.userservice.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenBlacklistService blacklistService;
    private final JwtUtils jwtUtils;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, TokenBlacklistService blacklistService, JwtUtils jwtUtils){
        this.userRepository = userRepository;
        this. passwordEncoder = passwordEncoder;
        this.blacklistService = blacklistService;
        this.jwtUtils = jwtUtils;
    }

    public void registerUser(RegisterRequest registerRequest){
        if(userRepository.existsByEmail(registerRequest.email()))
            throw new UserAlreadyExistsException("El correo ya está registrado en el sistema.");
        String passEncripted = passwordEncoder.encode(registerRequest.password());
        User user = new User();
        user.setName(registerRequest.name());
        user.setEmail(registerRequest.email());
        user.setUsername(registerRequest.username());
        user.setPassword(passEncripted);
        userRepository.save(user);
    }

    public String loginUser(String email, String password){
        User user = this.userRepository.findByEmail(email);
        if (user == null || !passwordEncoder.matches(password, user.getPassword()))
            throw new InvalidCredentialsException("Credenciales invalidas");
        return jwtUtils.generateJwtToken(email);
    }

    public void  logoutUser (String token){
        long remainingTime = jwtUtils.getRemainingTime(token);
        blacklistService.blacklistToken(token, remainingTime);
    }
}
