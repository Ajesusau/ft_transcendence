package fr._42.transcendence.userservice.controller;

import fr._42.transcendence.userservice.dto.UserDtoResponse;
import fr._42.transcendence.userservice.entity.User;
import fr._42.transcendence.userservice.service.UserService;
import fr._42.transcendence.userservice.exception.*;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.ResponseEntity;
import org.bouncycastle.util.Bytes;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.Principal;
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
	
	@GetMapping("/data")
	public ResponseEntity<UserDtoResponse>	getUserData(Principal principal)
	{
		String	email = principal.getName();
		UserDtoResponse userData = userService.dataFile(email);
		return ResponseEntity.ok(userData);
	}

	@PostMapping("/avatar")
	public ResponseEntity<?>	saveImgAvatar(Principal principal, @RequestParam("file") MultipartFile	file) throws IOException{
		String	email = principal.getName();
		String	route = userService.saveImgAvatar(email, file);
		return ResponseEntity.status(HttpStatus.CREATED).body(route);
	}

	@GetMapping("/avatar")
	public ResponseEntity<byte[]> getImgAvatar(Principal principal) throws IOException{
		String email = principal.getName();
		byte[] photo = userService.getImgAvatar(email);

		return ResponseEntity.ok()
			.contentType(org.springframework.http.MediaType.IMAGE_JPEG)
			.body(photo);
	}
}
