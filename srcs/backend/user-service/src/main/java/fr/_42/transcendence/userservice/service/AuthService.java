package fr._42.transcendence.userservice.service;

import fr._42.transcendence.userservice.config.JwtUtils;
import fr._42.transcendence.userservice.dto.LoginResponse;
import fr._42.transcendence.userservice.dto.RegisterRequest;
import fr._42.transcendence.userservice.entity.User;
import fr._42.transcendence.userservice.exception.InvalidCredentialsException;
import fr._42.transcendence.userservice.exception.UserAlreadyExistsException;
import fr._42.transcendence.userservice.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenBlacklistService blacklistService;
    private final JwtUtils jwtUtils;
    private final TwoFactorService twoFactorService;
    private final EncryptionService encryptionService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, TokenBlacklistService blacklistService, JwtUtils jwtUtils, TwoFactorService twoFactorService, EncryptionService encryptionService){
        this.userRepository = userRepository;
        this. passwordEncoder = passwordEncoder;
        this.blacklistService = blacklistService;
        this.jwtUtils = jwtUtils;
        this.twoFactorService = twoFactorService;
        this.encryptionService = encryptionService;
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

    public LoginResponse loginUser(String email, String password){
        User user = this.userRepository.findByEmail(email);
        if (user == null || !passwordEncoder.matches(password, user.getPassword()))
            throw new InvalidCredentialsException("Credenciales invalidas");
        if(user.isTwoFactorEnabled()){
            String token = jwtUtils.generateJwToken(user.getEmail(), "2FA", user.getId());
            return new LoginResponse("2FA_REQUIRED", token, "Introduce tu código de 6 dígitos");
        } else {
            String token = jwtUtils.generateJwToken(user.getEmail(), "USER", user.getId());
            return new LoginResponse("COMPLETED", token, "Logueado correctamente");
        }
    }

    public LoginResponse loginVerify2fa(String email, int code){
        User user = this.userRepository.findByEmail(email);

        if (user == null)
            throw new InvalidCredentialsException("Credenciales invalidas");
        String secret = encryptionService.textDecrypt(user.getTwoFactorSecret());
        if (!twoFactorService.fac2Verify(secret, code))
            throw new InvalidCredentialsException("2fa no valido");
        String token = jwtUtils.generateJwToken(user.getEmail(), "USER", user.getId());
        return new LoginResponse("COMPLETED", token, "Logueado correctamente");
    }

    public void  logoutUser (String token){
        long remainingTime = jwtUtils.getRemainingTime(token);
        blacklistService.blacklistToken(token, remainingTime);
    }
}
