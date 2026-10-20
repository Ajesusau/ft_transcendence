package fr._42.transcendence.userservice.service;

import com.j256.twofactorauth.TimeBasedOneTimePasswordUtil;
import fr._42.transcendence.userservice.entity.User;
import fr._42.transcendence.userservice.exception.InvalidCredentialsException;
import fr._42.transcendence.userservice.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;

@Service
public class TwoFactorService {

    private final UserRepository userRepository;
    @Value("${app.appName}")
    private String appName;

    public TwoFactorService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    private String qrImageUri(String email, String secret) {
        String otpAuthUri = String.format("otpauth://totp/%s:%s?secret=%s&issuer=%s",
                appName, email, secret, appName);
        return "https://quickchart.io/qr?text="
                + URLEncoder.encode(otpAuthUri, StandardCharsets.UTF_8)
                + "&size=200";
    }

    public String fac2Generator(String email) {
        String secret = TimeBasedOneTimePasswordUtil.generateBase32Secret();
        User user = userRepository.findByEmail(email);
        user.setTwoFactorSecret(secret);
        userRepository.save(user);
        return qrImageUri(email, secret);
    }

    public boolean fac2Verify (String twoFactorSecret, int code){
        try {
            return TimeBasedOneTimePasswordUtil.validateCurrentNumber(twoFactorSecret, code, 10000);
        } catch (GeneralSecurityException e){
            throw new InvalidCredentialsException("2fa no valido");
        }
    }

    public void  fac2Enable (String email, int code){
        User user = userRepository.findByEmail(email);

            boolean isValid = fac2Verify(user.getTwoFactorSecret(), code);
            if(!isValid)
                throw new InvalidCredentialsException("2fa no valido");
            else {
                user.setTwoFactorEnabled(true);
                userRepository.save(user);
            }
    }

    public void  fac2Disable (String email, int code) {
        User user = userRepository.findByEmail(email);

        boolean isValid = fac2Verify(user.getTwoFactorSecret(), code);
        if (!isValid)
            throw new InvalidCredentialsException("2fa no valido");
        else {
            user.setTwoFactorEnabled(false);
            userRepository.save(user);
        }
    }
}
