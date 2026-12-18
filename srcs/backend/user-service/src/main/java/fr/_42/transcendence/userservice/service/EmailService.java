package fr._42.transcendence.userservice.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import fr._42.transcendence.userservice.dto.UserDataResponse;
import fr._42.transcendence.userservice.exception.EmailSendException;
import org.springframework.beans.factory.annotation.Value;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;


@Service
public class EmailService {

    @Value("${spring.mail.username}")
    private String from;
    private final JavaMailSender mailSender;
    private final ObjectMapper objectMapper;

    public EmailService(JavaMailSender mailSender, ObjectMapper objectMapper) {
        this.mailSender = mailSender;
        this.objectMapper = objectMapper;
    }

    public void sendDataExport(String to, UserDataResponse data, byte[] avatarBytes, String avatarFilename) {
        try {
            String json = objectMapper
                    .writerWithDefaultPrettyPrinter()
                    .writeValueAsString(data);

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(from);
            helper.setTo(to);
            helper.setSubject("Transcendencitos — data export");
            helper.setText(
                    "Hello,\n\nAs requested, attached is your personal data in JSON format.\n\n— Transcendencitos",
                    false
            );
            helper.addAttachment(
                    "user-data.json",
                    new ByteArrayResource(json.getBytes(StandardCharsets.UTF_8))
            );

            if (avatarBytes != null && avatarBytes.length > 0) {
                helper.addAttachment(
                        avatarFilename,
                        new ByteArrayResource(avatarBytes)
                );
            }

            mailSender.send(message);
        } catch (MessagingException | JsonProcessingException | MailException e) {
            throw new EmailSendException("No se pudo enviar el correo con la exportación de datos");
        }
    }

    public void sendDeletionConfirmation(String to, String username) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(from);
            message.setTo(to);
            message.setSubject("Transcendencitos — account deleted");
            message.setText(
                    "Hi " + username + ",\n\n"
                            + "Your account and associated personal data have been deleted.\n\n"
                            + "— Transcendencitos"
            );
            mailSender.send(message);
        } catch (MailException e) {
            throw new EmailSendException("No se pudo enviar el correo de confirmación de borrado");
        }
    }

    public void sendPasswordReset(String to, String resetLink) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(from);
            message.setTo(to);
            message.setSubject("Transcendencitos — reset password");
            message.setText(
                    "Use this link to change your password (valid 15 min):\n\n"
                            + resetLink + "\n\nIf you didn't ask for this, ignore the email."
            );
            mailSender.send(message);
        } catch (MailException e) {
            throw new EmailSendException("No se pudo enviar el correo de recuperación de contraseña");
        }
    }
}
