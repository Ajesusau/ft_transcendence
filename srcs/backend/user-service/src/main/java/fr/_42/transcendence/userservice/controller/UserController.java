package fr._42.transcendence.userservice.controller;

import fr._42.transcendence.userservice.dto.ChangeUserPasswordRequest;
import fr._42.transcendence.userservice.dto.UserProfileRequest;
import fr._42.transcendence.userservice.dto.UserDataResponse;
import fr._42.transcendence.userservice.dto.UserProfileResponse;
import fr._42.transcendence.userservice.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;

import java.security.Principal;

@RestController
@RequestMapping("/user")
class UserController {

	
	private final UserService userService;

	public UserController(UserService userService){
		this.userService = userService;
	}
	
	@GetMapping("/me")
	public ResponseEntity<UserDataResponse> getUserData(Principal principal)
	{
		Long userId = Long.parseLong(principal.getName());
		UserDataResponse userData = userService.getUserData(userId);
		return ResponseEntity.ok(userData);
	}

	@PostMapping("/avatar")
	public ResponseEntity<?>	saveImgAvatar(Principal principal, @RequestParam("file") MultipartFile	file) {
		Long userId = Long.parseLong(principal.getName());
		String	route = userService.saveImgAvatar(userId, file);
		return ResponseEntity.status(HttpStatus.CREATED).body(route);
	}

	@GetMapping("{id}/avatar")
	public ResponseEntity<byte[]>	getImgAvatar(@PathVariable Long id) {
		byte[] photo = userService.getImgAvatar(id);

		return ResponseEntity.ok()
			.contentType(org.springframework.http.MediaType.IMAGE_JPEG)
			.body(photo);
	}

	@PatchMapping("me")
	public ResponseEntity<UserDataResponse>    updateProfile(Principal principal, @Valid @RequestBody UserProfileRequest userProfileRequest){
		Long userId = Long.parseLong(principal.getName());
		UserDataResponse userData = userService.updateUserData(userId, userProfileRequest);
		return ResponseEntity.ok(userData);
	}

	@GetMapping("{id}")
	public ResponseEntity<UserProfileResponse>	getUserProfile(@PathVariable Long id){
		UserProfileResponse userData = userService.getUserProfile(id);
		return ResponseEntity.ok(userData);
	}

	@PatchMapping("changePassword")
	public ResponseEntity.HeadersBuilder<?> changeUserPassword(Principal principal, @Valid @RequestBody ChangeUserPasswordRequest changeUserPasswordRequest){
		Long userId = Long.parseLong(principal.getName());
		userService.changeUserPassword(userId, changeUserPasswordRequest);
		return ResponseEntity.noContent();
	}
}
