package fr._42.transcendence.userservice.controller;

import fr._42.transcendence.userservice.dto.UserProfileRequest;
import fr._42.transcendence.userservice.dto.UserProfileResponse;
import fr._42.transcendence.userservice.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;

import javax.swing.*;
import java.security.Principal;

@RestController
@RequestMapping("/user")
class UserController {

	
	private final UserService userService;

	public UserController(UserService userService){
		this.userService = userService;
	}
	
	@GetMapping("/me")
	public ResponseEntity<UserProfileResponse>	getUserData(Principal principal)
	{
		Long userId = Long.parseLong(principal.getName());
		UserProfileResponse userData = userService.getUserData(userId);
		return ResponseEntity.ok(userData);
	}

	@PostMapping("/avatar")
	public ResponseEntity<?>	saveImgAvatar(Principal principal, @RequestParam("file") MultipartFile	file) {
		Long userId = Long.parseLong(principal.getName());
		String	route = userService.saveImgAvatar(userId, file);
		return ResponseEntity.status(HttpStatus.CREATED).body(route);
	}

	@GetMapping("/avatar")
	public ResponseEntity<byte[]>	getImgAvatar(Principal principal) {
		Long userId = Long.parseLong(principal.getName());
		byte[] photo = userService.getImgAvatar(userId);

		return ResponseEntity.ok()
			.contentType(org.springframework.http.MediaType.IMAGE_JPEG)
			.body(photo);
	}

	@PatchMapping("me")
	public ResponseEntity<UserProfileResponse>    updateProfile(Principal principal, @Valid @RequestBody UserProfileRequest userProfileRequest){
		Long userId = Long.parseLong(principal.getName());
		UserProfileResponse userData = userService.updateUserData(userId, userProfileRequest);
		return ResponseEntity.ok(userData);
	}
}
