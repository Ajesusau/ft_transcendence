package fr._42.transcendence.userservice.controller;

import fr._42.transcendence.userservice.dto.*;
import fr._42.transcendence.userservice.exception.InvalidRequestException;
import fr._42.transcendence.userservice.service.AuthService;
import fr._42.transcendence.userservice.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/user")
class UserController {

	private static final int MAX_BATCH_IDS = 100;

	private final UserService userService;
    private final AuthService authService;

    UserController(UserService userService, AuthService authService){
		this.userService = userService;
	    this.authService = authService;
    }

	@GetMapping("/me")
	public ResponseEntity<UserMeResponse> getUserData(Principal principal)	{
		Long userId = Long.parseLong(principal.getName());
		return ResponseEntity.ok(userService.getUserData(userId));
	}

	@PostMapping("/avatar")
	public ResponseEntity<?>	saveImgAvatar(Principal principal, @RequestParam("file") MultipartFile	file) {
		Long userId = Long.parseLong(principal.getName());
		String	route = userService.saveImgAvatar(userId, file);
		return ResponseEntity.status(HttpStatus.CREATED).body(route);
	}

	@GetMapping("/{id}/avatar")
	public ResponseEntity<byte[]>	getImgAvatar(@PathVariable Long id) {
		AvatarFileResponse avatar = userService.getImgAvatar(id);
		return ResponseEntity.ok()
				.contentType(avatar.mediaType())
				.body(avatar.bytes());
	}

	@PatchMapping("/me")
	public ResponseEntity<UserMeResponse>    updateProfile(Principal principal, @Valid @RequestBody UserUpdateRequest request){
		Long userId = Long.parseLong(principal.getName());
		return ResponseEntity.ok(userService.updateUserData(userId, request));
	}

	@GetMapping("/{id}")
	public ResponseEntity<UserProfileResponse>	getUserProfile(@PathVariable Long id){
		return ResponseEntity.ok(userService.getUserProfile(id));
	}

	@PatchMapping("/change-password")
	public ResponseEntity<Void> changeUserPassword(Principal principal, @Valid @RequestBody ChangeUserPasswordRequest request){
		Long userId = Long.parseLong(principal.getName());
		userService.changeUserPassword(userId, request);
		return ResponseEntity.noContent().build();
	}

	@DeleteMapping("/avatar")
	public ResponseEntity<Void> deleteAvatar(Principal principal){
		Long userId = Long.parseLong(principal.getName());
		userService.deleteAvatarFile(userId);
		return ResponseEntity.noContent().build();
	}

	@DeleteMapping("/me")
	public ResponseEntity<Void> deleteUser(Principal principal,
										   @RequestHeader(value = "Authorization", required = false) String authHeader,
										   @Valid @RequestBody DeleteUserRequest request){
		Long userId = Long.parseLong(principal.getName());
		userService.deleteUser(userId, request.confirmation());
		if (authHeader != null && authHeader.startsWith("Bearer ")) {
			String token = authHeader.substring(7);
			authService.logoutUser(token);
		}
		return ResponseEntity.noContent().build();
	}

	@GetMapping("/me/export")
	public ResponseEntity<Void> exportUserData(Principal principal){
		Long userId = Long.parseLong(principal.getName());
		userService.exportUserData(userId);
		return ResponseEntity.noContent().build();
	}

	@PostMapping("/batch")
	public ResponseEntity<List<UserProfileResponse>> getUsersByIds(@RequestBody List<Long> ids) {
		if (ids == null || ids.isEmpty())
			return ResponseEntity.ok(List.of());
		if (ids.size() > MAX_BATCH_IDS)
			throw new InvalidRequestException("too many ids (max " + MAX_BATCH_IDS + ")");
		List<Long> uniqueIds = ids.stream().filter(java.util.Objects::nonNull).distinct().toList();
		return ResponseEntity.ok(userService.getUsersByIds(uniqueIds));
	}

	@GetMapping("/search")
	public ResponseEntity<List<UserProfileResponse>> searchUsers(Principal principal, @RequestParam String username) {
		Long userId = Long.parseLong(principal.getName());
		return ResponseEntity.ok(userService.searchByUsername(userId, username));
	}
}
