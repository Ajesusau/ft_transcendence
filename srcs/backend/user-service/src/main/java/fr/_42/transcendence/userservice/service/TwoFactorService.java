package fr._42.transcendence.userservice.service;

import com.j256.twofactorauth.TimeBasedOneTimePasswordUtil;
import fr._42.transcendence.userservice.entity.User;
import fr._42.transcendence.userservice.exception.ForbiddenOperationException;
import fr._42.transcendence.userservice.exception.InvalidCredentialsException;
import fr._42.transcendence.userservice.exception.UserNotFoundException;
import fr._42.transcendence.userservice.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;

@Service
public class TwoFactorService {

    private final UserRepository userRepository;
    private final EncryptionService encryptionService;
    @Value("${app.appName}")
    private String appName;

    public TwoFactorService(UserRepository userRepository, EncryptionService encryptionService) {
        this.userRepository = userRepository;
        this.encryptionService = encryptionService;
    }

    private String qrImageUri(String email, String secret) {
        String encodedIssuer = URLEncoder.encode(appName, StandardCharsets.UTF_8).replace("+", "%20");
        String encodedEmail = URLEncoder.encode(email, StandardCharsets.UTF_8);
        return String.format("otpauth://totp/%s:%s?secret=%s&issuer=%s",
                encodedIssuer, encodedEmail, secret, encodedIssuer);
    }

    public String fac2Generator(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new InvalidCredentialsException("User not found"));
        if (user.isTwoFactorEnabled())
            throw new ForbiddenOperationException("2FA is already enabled");
        String secret = TimeBasedOneTimePasswordUtil.generateBase32Secret();
        String encryptedSecret = encryptionService.textEncrypt(secret);
        user.setTwoFactorSecret(encryptedSecret);
        userRepository.save(user);
        return qrImageUri(user.getEmail(), secret);
    }

    public boolean fac2Verify (String twoFactorSecret, int code){
        try {
            return TimeBasedOneTimePasswordUtil.validateCurrentNumber(twoFactorSecret, code, 10000);
        } catch (GeneralSecurityException e){
            throw new InvalidCredentialsException("Invalid 2FA code");
        }
    }

    public void  fac2Enable (Long userId, int code){
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new InvalidCredentialsException("User not found"));
        if (user.isTwoFactorEnabled())
            throw new ForbiddenOperationException("2FA is already enabled");
        if (user.getTwoFactorSecret() == null)
            throw new InvalidCredentialsException("2FA has not been generated");
        String secret = encryptionService.textDecrypt(user.getTwoFactorSecret());
        boolean isValid = fac2Verify(secret, code);
        if(!isValid)
            throw new InvalidCredentialsException("Invalid 2FA code");
        user.setTwoFactorEnabled(true);
        userRepository.save(user);
    }

    public void  fac2Disable (Long userId, int code) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new InvalidCredentialsException("User not found"));
        if (!user.isTwoFactorEnabled())
            throw new ForbiddenOperationException("2FA is not enabled");
        if (user.getTwoFactorSecret() == null)
            throw new InvalidCredentialsException("2FA has not been generated");
        String secret = encryptionService.textDecrypt(user.getTwoFactorSecret());
        boolean isValid = fac2Verify(secret, code);
        if (!isValid)
            throw new InvalidCredentialsException("Invalid 2FA code");
        user.setTwoFactorEnabled(false);
        user.setTwoFactorSecret(null);
        userRepository.save(user);
    }

    public void adminFac2Disable(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found"));
        user.setTwoFactorEnabled(false);
        user.setTwoFactorSecret(null);
        userRepository.save(user);
    }
}
