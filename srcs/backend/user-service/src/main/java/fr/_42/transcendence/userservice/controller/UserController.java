package fr._42.transcendence.userservice.controller;

import fr._42.transcendence.userservice.entity.User;
import fr._42.transcendence.userservice.service.UserService;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.ResponseEntity;
import org.bouncycastle.util.Bytes;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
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

	@PostMapping("/{email}/avatar")
	public ResponseEntity<?>	saveImgAvatar(@PathVariable String email, @RequestParam("file") MultipartFile	file) throws IOException{
		String route = userService.saveImgAvatar(email, file);
		return ResponseEntity.status(HttpStatus.CREATED).body(route);
	}

	@GetMapping("/{email}/avatar")
	public ResponseEntity<byte[]> getImgAvatar(@PathVariable String email) throws IOException {
		byte[] photo = userService.getImgAvatar(email);

		return ResponseEntity.ok()
			.contentType(org.springframework.http.MediaType.IMAGE_JPEG)
			.body(photo);
	}
}
