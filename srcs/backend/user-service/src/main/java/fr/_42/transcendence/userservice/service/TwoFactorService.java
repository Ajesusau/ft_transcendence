package fr._42.transcendence.userservice.service;

import com.j256.twofactorauth.TimeBasedOneTimePasswordUtil;
import fr._42.transcendence.userservice.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Service
public class TwoFactorService {

    private final UserRepository userRepository;

    public TwoFactorService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    private String qrImageUrl(String keyId, String secret) {
        String otpAuthUri = "otpauth://totp/" + keyId
                + "?secret=" + secret
                + "&issuer=Transcendencitos";

        return "https://quickchart.io/qr?text="
                + URLEncoder.encode(otpAuthUri, StandardCharsets.UTF_8)
                + "&size=200";
    }

    public String fac2Generator(String email) {
        String keyId = "Transcendencitos:" + email;
        String secret = TimeBasedOneTimePasswordUtil.generateBase32Secret();
        return qrImageUrl(keyId, secret);
    }
}
