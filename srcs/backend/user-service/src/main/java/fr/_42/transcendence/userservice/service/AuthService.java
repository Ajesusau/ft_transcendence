package fr._42.transcendence.userservice.service;

import fr._42.transcendence.userservice.config.JwtUtils;
import fr._42.transcendence.userservice.dto.LoginResponse;
import fr._42.transcendence.userservice.dto.RegisterRequest;
import fr._42.transcendence.userservice.dto.UserDTO;
import fr._42.transcendence.userservice.entity.User;
import fr._42.transcendence.userservice.exception.InvalidCredentialsException;
import fr._42.transcendence.userservice.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenBlacklistService blacklistService;
    private final JwtUtils jwtUtils;
    private final TwoFactorService twoFactorService;
    private final EncryptionService encryptionService;
    private final UserService userService;
    private final RedisTemplate<Object, Object> redisTemplate;
    private final EmailService emailService;

    @Value("${app.appUrl}")
    String appUrl;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, TokenBlacklistService blacklistService, JwtUtils jwtUtils, TwoFactorService twoFactorService, EncryptionService encryptionService, UserService userService, RedisTemplate<Object, Object> redisTemplate, EmailService emailService){
        this.userRepository = userRepository;
        this. passwordEncoder = passwordEncoder;
        this.blacklistService = blacklistService;
        this.jwtUtils = jwtUtils;
        this.twoFactorService = twoFactorService;
        this.encryptionService = encryptionService;
        this.userService = userService;
        this.redisTemplate = redisTemplate;
        this.emailService = emailService;
    }

    public void registerUser(RegisterRequest registerRequest){
        String passEncripted = passwordEncoder.encode(registerRequest.password());
        UserDTO userDTO = new UserDTO(
                registerRequest.name(),
                registerRequest.email(),
                registerRequest.username(),
                passEncripted,
                null
        );
        userService.addUser(userDTO);
    }

    public LoginResponse checkCredentials(String email, String password){
        User user = this.userRepository.findByEmail(email);
        if (user == null || user.getPassword() == null || !passwordEncoder.matches(password, user.getPassword()))
            throw new InvalidCredentialsException("Credenciales invalidas");
        return loginUser(user);
    }

    public LoginResponse loginUser(User user){
        String token;
        if(user.isTwoFactorEnabled()){
            token = jwtUtils.generate2faToken(user.getId());
            return new LoginResponse("2FA_REQUIRED", token, "Introduce tu código de 6 dígitos");
        } else {
            token = jwtUtils.generateJwToken(user.getId(), user.getRole().name());
            return new LoginResponse("COMPLETED", token, "Logueado correctamente");
        }
    }

    public LoginResponse loginVerify2fa(Long userId, int code, String fac2Token){
        User user = this.userRepository.findById(userId)
                .orElseThrow(() -> new InvalidCredentialsException("Credenciales invalidas"));
        if (!user.isTwoFactorEnabled() || user.getTwoFactorSecret() == null)
            throw new InvalidCredentialsException("2FA no activado");
        String secret = encryptionService.textDecrypt(user.getTwoFactorSecret());
        if (!twoFactorService.fac2Verify(secret, code))
            throw new InvalidCredentialsException("2fa no valido");
        long remainingTime = jwtUtils.getRemainingTime(fac2Token);
        blacklistService.blacklistToken(fac2Token, remainingTime);
        String token = jwtUtils.generateJwToken(user.getId(), user.getRole().name());
        return new LoginResponse("COMPLETED", token, "Logueado correctamente");
    }

    public void  logoutUser (String token){
        long remainingTime = jwtUtils.getRemainingTime(token);
        blacklistService.blacklistToken(token, remainingTime);
    }

    public void requestPasswordReset (String email){
        User user = userRepository.findByEmail(email);
        if(user != null && user.getPassword() != null){
            String token = UUID.randomUUID().toString();
            String resetLink = appUrl + "/change-password?token=" + token;
            redisTemplate.opsForValue().set("reset:" + token, String.valueOf(user.getId()), 15, TimeUnit.MINUTES);
            emailService.sendPasswordReset(user.getEmail(), resetLink);
        }
    }

    public void resetPassword(String token, String password){
        Object value = redisTemplate.opsForValue().getAndDelete("reset:" + token);
        if(value == null)
            throw new InvalidCredentialsException("Token invalido");
        String userId = value.toString();
        User user = userRepository.findById(Long.parseLong(userId))
                .orElseThrow(() -> new InvalidCredentialsException("Usuario no encontrado"));
        user.setPassword(passwordEncoder.encode(password));
        userRepository.save(user);
        blacklistService.revokeUserTokens(user.getId());
    }
}
