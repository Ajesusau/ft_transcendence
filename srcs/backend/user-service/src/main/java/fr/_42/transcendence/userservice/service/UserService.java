package fr._42.transcendence.userservice.service;

import fr._42.transcendence.userservice.dto.UserDTO;
import fr._42.transcendence.userservice.dto.UserProfileRequest;
import fr._42.transcendence.userservice.entity.User;
import fr._42.transcendence.userservice.exception.FileNotFoundException;
import fr._42.transcendence.userservice.exception.FileUploadFailedException;
import fr._42.transcendence.userservice.exception.InvalidCredentialsException;
import fr._42.transcendence.userservice.exception.UserAlreadyExistsException;
import fr._42.transcendence.userservice.repository.UserRepository;
import fr._42.transcendence.userservice.dto.UserProfileResponse;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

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

	public String saveImgAvatar(Long userId, MultipartFile file) {
		try {
			String original = file.getOriginalFilename();
			String extension = original.substring(original.lastIndexOf("."));
			return storeAvatar(userId, file.getBytes(), extension);
		} catch (IOException ex) {
			throw new FileUploadFailedException("We can not save avatar image please try again");
		}
	}

	public String storeAvatar(Long userId, byte[] bytes, String extension) {
		User user = userRepository.findById(userId)
				.orElseThrow(() -> new InvalidCredentialsException("Usuario no encontrado"));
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

	public byte[] getImgAvatar(Long userId)
	{
		User	user = userRepository.findById(userId)
				.orElseThrow(() -> new InvalidCredentialsException("Usuario no encontrado"));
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

	public UserProfileResponse getUserData(Long userId)
	{
		User    user = userRepository.findById(userId)
				.orElseThrow(() -> new InvalidCredentialsException("Usuario no encontrado"));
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

	public UserProfileResponse updateUserData(Long userId, UserProfileRequest userRequest){
		User    user = userRepository.findById(userId)
				.orElseThrow(() -> new InvalidCredentialsException("Usuario no encontrado"));
		if (!userRequest.name().equals(user.getName())){
			user.setName(userRequest.username());
		}
		if(!userRequest.username().equals(user.getUsername())){
			if(userRepository.existsByUsername(userRequest.username())){
				throw new UserAlreadyExistsException("El nombre se usuario ya esta en uso");
			}
			user.setUsername(userRequest.username());
		}
		if(!userRequest.email().equals(user.getEmail())){
			if(userRepository.existsByEmail(userRequest.email())){
				throw new UserAlreadyExistsException("El correo ya esta registrado");
			}
			user.setEmail(userRequest.email());
		}
		userRepository.save(user);
		return new UserProfileResponse(
				user.getName(),
				user.getUsername(),
				user.getEmail(),
				user.getAvatarUrl(),
				user.isTwoFactorEnabled()
		);
	}

    public User addUser (UserDTO userDTO){
        if(userRepository.existsByEmail(userDTO.email()))
            throw new UserAlreadyExistsException("El correo ya está registrado");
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

    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    public User findByEmail(String email){
        return userRepository.findByEmail(email);
    }

}
