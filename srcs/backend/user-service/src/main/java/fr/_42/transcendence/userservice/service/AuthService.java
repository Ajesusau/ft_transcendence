package fr._42.transcendence.userservice.service;

import fr._42.transcendence.userservice.entity.User;
import fr._42.transcendence.userservice.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder){
        this.userRepository = userRepository;
        this. passwordEncoder = passwordEncoder;
    }

    public boolean checkLoginData(String email, String password){
        User user = this.userRepository.findByEmail(email);
        if (user == null)
            return false;
        else
            return passwordEncoder.matches(password, user.getPassword());
    }

}
