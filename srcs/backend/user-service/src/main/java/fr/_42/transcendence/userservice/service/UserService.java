package fr._42.transcendence.userservice.service;

import fr._42.transcendence.userservice.dto.UserDTO;
import fr._42.transcendence.userservice.entity.User;
import fr._42.transcendence.userservice.exception.UserAlreadyExistsException;
import fr._42.transcendence.userservice.repository.UserRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {
    
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository){
        this.userRepository = userRepository;
    }

    public List<User> findAllUser(){
        return userRepository.findAll();
    }

    public User addUser (UserDTO userDTO){
        if(userRepository.existsByEmail(userDTO.email()))
            throw new UserAlreadyExistsException("El correo ya está registrado.");
        if(userRepository.existsByUsername(userDTO.username())){
            throw new UserAlreadyExistsException("El nombre de usuario ya esta en uso");
        }
        User user = new User();
        user.setName(userDTO.name());
        user.setEmail(userDTO.email());
        user.setUsername(userDTO.username());
        user.setPassword(userDTO.password());
        user.setAvatarUrl(userDTO.avatarUrl());
        userRepository.save(user);
        return user;
    }

    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    public User findByEmail(String email){
        return userRepository.findByEmail(email);
    }

}
