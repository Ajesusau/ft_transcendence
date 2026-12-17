package fr._42.transcendence.userservice.config;

import fr._42.transcendence.userservice.entity.User;
import fr._42.transcendence.userservice.entity.UserRole;
import fr._42.transcendence.userservice.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminUserInitializer implements ApplicationRunner {

    @Value("${app.admin.email}")
    private String email;
    @Value("${app.admin.username}")
    private String username;
    @Value("${app.admin.password}")
    private String password;
    @Value("${app.admin.name:Admin}")
    private String name;

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminUserInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        if(!userRepository.existsByRole(UserRole.ADMIN)){
            if(!userRepository.existsByEmail(email) && !userRepository.existsByUsername(username)) {
                User admin = new User();
                admin.setName(name);
                admin.setEmail(email);
                admin.setUsername(username);
                admin.setPassword(passwordEncoder.encode(password));
                admin.setRole(UserRole.ADMIN);
                userRepository.save(admin);
            }
        }
    }
}
