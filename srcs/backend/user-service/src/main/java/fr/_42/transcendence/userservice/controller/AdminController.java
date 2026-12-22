package fr._42.transcendence.userservice.controller;

import fr._42.transcendence.userservice.dto.AdminUserDataResponse;
import fr._42.transcendence.userservice.dto.AdminUserUpdateRequest;
import fr._42.transcendence.userservice.dto.DeleteUserRequest;
import fr._42.transcendence.userservice.service.TwoFactorService;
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
    private final TwoFactorService twoFactorService;

    public AdminController(UserService userService, TwoFactorService twoFactorService) {
        this.userService = userService;
        this.twoFactorService = twoFactorService;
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
    public ResponseEntity<AdminUserDataResponse> updateUser(@PathVariable Long id, @Valid @RequestBody AdminUserUpdateRequest request) {
        AdminUserDataResponse user = userService.adminUpdateUserData(id, request);
        return ResponseEntity.ok(user);
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> deleteUser(Principal principal, @PathVariable Long id,
                                           @Valid @RequestBody DeleteUserRequest request) {
        Long adminId = Long.parseLong(principal.getName());
        userService.adminDeleteUser(adminId, id, request.confirmation());
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/users/{id}/avatar")
    public ResponseEntity<Void> deleteAvatar(@PathVariable Long id){
        userService.deleteAvatarFile(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/users/{id}/2fa")
    public ResponseEntity<Void> disableUser2fa(@PathVariable Long id){
        twoFactorService.adminFac2Disable(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/users/{id}/privileges")
    public ResponseEntity<AdminUserDataResponse> grantAdminPrivileges(@PathVariable Long id) {
        AdminUserDataResponse user = userService.adminGrantPrivileges(id);
        return ResponseEntity.ok(user);
    }

    @DeleteMapping("/users/{id}/privileges")
    public ResponseEntity<AdminUserDataResponse> revokeAdminPrivileges(Principal principal, @PathVariable Long id) {
        Long adminId = Long.parseLong(principal.getName());
        AdminUserDataResponse user = userService.adminRevokePrivileges(adminId, id);
        return ResponseEntity.ok(user);
    }
}
