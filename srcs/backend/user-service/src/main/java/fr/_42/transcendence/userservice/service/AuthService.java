package fr._42.transcendence.userservice.service;

import fr._42.transcendence.userservice.entity.User;
import fr._42.transcendence.userservice.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;

    public AuthService(UserRepository userRepository){
        this.userRepository = userRepository;
    }

    public boolean checkLoginData(String email, String password){
        User user = this.userRepository.findByEmail(email);
        if (user == null)
            return false;
        else
            return user.getPassword().equals(password);
    }

}
