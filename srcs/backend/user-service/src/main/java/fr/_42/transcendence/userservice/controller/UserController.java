package fr._42.transcendence.userservice.controller;

import fr._42.transcendence.userservice.entity.User;
import fr._42.transcendence.userservice.service.UserService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user")
class UserController {

    
    private final UserService userService;

    public UserController(UserService userService){
        this.userService = userService;
    }

    @GetMapping("/getUsers")
    public List<User> findAllUser() {
        return userService.findAllUser();
    }
}
