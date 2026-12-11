package fr._42.transcendence.userservice.service;

import fr._42.transcendence.userservice.dto.UserDTO;
import fr._42.transcendence.userservice.entity.User;
import fr._42.transcendence.userservice.exception.FileNotFoundException;
import fr._42.transcendence.userservice.exception.FileUploadFailedException;
import fr._42.transcendence.userservice.exception.UserAlreadyExistsException;
import fr._42.transcendence.userservice.repository.UserRepository;
import fr._42.transcendence.userservice.dto.UserProfileResponse;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID; // I use that import to generate ramdom names photos

//File management java imports
import java.nio.file.Path;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.io.IOException;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository){
        this.userRepository = userRepository;
    }

    public List<User> findAllUser(){
        return userRepository.findAll();
    }

	public String saveImgAvatar(String email, MultipartFile file) {
		try {
			String original = file.getOriginalFilename();
			String extension = original.substring(original.lastIndexOf("."));
			return storeAvatar(email, file.getBytes(), extension);
		} catch (IOException ex) {
			throw new FileUploadFailedException("We can not save avatar image please try again");
		}
	}

	public String storeAvatar(String email, byte[] bytes, String extension) {
		User user = userRepository.findByEmail(email);
		Path route = Path.of("/uploads/avatarImg");
		Path solveRoute = route.resolve(UUID.randomUUID() + extension);

		try {
			Files.createDirectories(route);
			Files.write(solveRoute, bytes);
		} catch (IOException ex) {
			throw new FileUploadFailedException("We can not save avatar image please try again");
		}

		user.setAvatarUrl(solveRoute.toString());
		userRepository.save(user);
		return solveRoute.toString();
	}

	public byte[] getImgAvatar(String email)
	{
		User	user = userRepository.findByEmail(email);
		try {
			Path	rutaArchivo = Path.of(user.getAvatarUrl());
			return Files.readAllBytes(rutaArchivo);
		}
		catch(NoSuchFileException ex)
		{
			throw new FileNotFoundException("Avatar image not found");
		}
		catch(IOException ex)
		{
			throw new FileUploadFailedException("We can not save avatar image please try again");
		}
	}

	public UserProfileResponse getUserData(String email)
	{
		User	user = userRepository.findByEmail(email);
		String	avatar = null;
		if (user.getAvatarUrl() != null){
			avatar = "user/avatar";
		}
        return new UserProfileResponse(
                user.getName(),
                user.getUsername(),
                user.getEmail(),
				avatar,
                user.isTwoFactorEnabled()
        );
	}

    public User addUser (UserDTO userDTO){
        if(userRepository.existsByEmail(userDTO.email()))
            throw new UserAlreadyExistsException("El correo ya está registrado.");
        if(userRepository.existsByUsername(userDTO.username())){
            throw new UserAlreadyExistsException("El nombre de usuario ya esta en uso");
        }
        User user = new User();
        user.setName(userDTO.name());
        user.setEmail(userDTO.email());
        user.setUsername(userDTO.username());
        user.setPassword(userDTO.password());
        user.setAvatarUrl(userDTO.avatarUrl());
        userRepository.save(user);
        return user;
    }

    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    public User findByEmail(String email){
        return userRepository.findByEmail(email);
    }

}
