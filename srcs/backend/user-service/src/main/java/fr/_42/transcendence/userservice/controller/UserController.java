package fr._42.transcendence.userservice.controller;

import fr._42.transcendence.userservice.entity.User;
import fr._42.transcendence.userservice.service.UserService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.Map;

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
	public ResponseEntity<?>	saveImgAvatar(
			@PathVariable String email,
			@RequestParam("file") MultipartFile	file) throw IOException
	{
		String route = userService.saveImgAvatar(email, file);
		return ResponseEntity.ok(Map.of("avatar Route", route));
	}
}
