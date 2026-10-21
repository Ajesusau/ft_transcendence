package fr._42.transcendence.userservice.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.encrypt.Encryptors;
import org.springframework.security.crypto.encrypt.TextEncryptor;
import org.springframework.stereotype.Service;

@Service
public class EncryptionService {

    private final TextEncryptor encryptor;

    public EncryptionService(@Value("${app.encrypterPassword}") String password,
                             @Value("${app.encrypterSaltHex}") String saltHex) {
        this.encryptor = Encryptors.text(password, saltHex);
    }

    public String textEncrypt(String decryptedText) {
        return encryptor.encrypt(decryptedText);
    }

    public String textDecrypt(String encryptedText) {
        return encryptor.decrypt(encryptedText);
    }
}
