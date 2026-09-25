package fr._42.transcendence.userservice.controller;

import fr._42.transcendence.userservice.entity.User;
import fr._42.transcendence.userservice.service.UserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@RestController
@RequestMapping("/")
class UserController {

    UserService userService;

    @GetMapping("/getUsers")
    public List<User> findAllUser() {
        return userService.findAllUser();
    }
}
