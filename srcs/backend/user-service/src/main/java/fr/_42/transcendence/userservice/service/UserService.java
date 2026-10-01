package fr._42.transcendence.userservice.service;

import fr._42.transcendence.userservice.entity.User;
import fr._42.transcendence.userservice.repository.UserRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {
    
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository){
        this.userRepository = userRepository;
    }

    public void addUserDb(User user){
        userRepository.save(user);
    }

    public List<User> findAllUser(){
        return userRepository.findAll();
    }
}
