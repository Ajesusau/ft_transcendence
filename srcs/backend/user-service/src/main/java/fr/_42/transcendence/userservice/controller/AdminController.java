package fr._42.transcendence.userservice.controller;

import fr._42.transcendence.userservice.dto.AdminUserDataResponse;
import fr._42.transcendence.userservice.dto.AdminUserUpdateRequest;
import fr._42.transcendence.userservice.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/user/admin")
public class AdminController {
    private final UserService userService;

    public AdminController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/users")
    public ResponseEntity<List<AdminUserDataResponse>> listUsers() {
        List<AdminUserDataResponse> users = userService.adminGetUsers();
        return ResponseEntity.ok(users);
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<AdminUserDataResponse> getUser(@PathVariable Long id) {
        AdminUserDataResponse user = userService.adminGetUserData(id);
        return ResponseEntity.ok(user);
    }

    @PatchMapping("/users/{id}")
    public ResponseEntity<AdminUserDataResponse> updateUser(Principal principal,@PathVariable Long id, @Valid @RequestBody AdminUserUpdateRequest request) {
        Long adminId = Long.parseLong(principal.getName());
        AdminUserDataResponse user = userService.adminUpdateUserData(adminId, id, request);
        return ResponseEntity.ok(user);
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> deleteUser(Principal principal, @PathVariable Long id) {
        Long adminId = Long.parseLong(principal.getName());
        userService.adminDeleteUser(adminId, id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/users/{id}/avatar")
    public ResponseEntity<Void> deleteAvatar(@PathVariable Long id){
        userService.deleteAvatarFile(id);
        return ResponseEntity.noContent().build();
    }
}
