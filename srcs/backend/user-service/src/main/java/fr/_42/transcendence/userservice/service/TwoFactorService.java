package fr._42.transcendence.userservice.service;

import com.j256.twofactorauth.TimeBasedOneTimePasswordUtil;
import fr._42.transcendence.userservice.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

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
        return qrImageUri(email, secret);
    }
}
