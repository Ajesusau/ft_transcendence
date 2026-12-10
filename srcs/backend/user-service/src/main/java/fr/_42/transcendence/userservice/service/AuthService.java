package fr._42.transcendence.userservice.service;

import fr._42.transcendence.userservice.config.JwtUtils;
import fr._42.transcendence.userservice.dto.LoginResponse;
import fr._42.transcendence.userservice.dto.RegisterRequest;
import fr._42.transcendence.userservice.dto.UserDTO;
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
    private final UserService userService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, TokenBlacklistService blacklistService, JwtUtils jwtUtils, TwoFactorService twoFactorService, EncryptionService encryptionService, UserService userService){
        this.userRepository = userRepository;
        this. passwordEncoder = passwordEncoder;
        this.blacklistService = blacklistService;
        this.jwtUtils = jwtUtils;
        this.twoFactorService = twoFactorService;
        this.encryptionService = encryptionService;
        this.userService = userService;
    }

    public void registerUser(RegisterRequest registerRequest){
        if(userService.existsByEmail(registerRequest.email()))
            throw new UserAlreadyExistsException("El correo ya está registrado en el sistema.");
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
