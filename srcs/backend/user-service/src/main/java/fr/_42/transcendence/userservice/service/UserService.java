package fr._42.transcendence.userservice.service;

import fr._42.transcendence.userservice.entity.User;
import fr._42.transcendence.userservice.exception.FileNotFoundException;
import fr._42.transcendence.userservice.exception.FileUploadFailedException;
import fr._42.transcendence.userservice.repository.UserRepository;
import fr._42.transcendence.userservice.dto.UserDtoResponse;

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
		User	user = userRepository.findByEmail(email);
		Path	route = Path.of("/uploads/avatarImg");

		String	fileName= UUID.randomUUID() + file.getOriginalFilename().substring(file.getOriginalFilename().lastIndexOf("."));
		Path	solveRoute =  route.resolve(fileName);

		try {
			Files.createDirectories(route);
			file.transferTo(solveRoute);
		}
		catch (IOException ex)
		{
			throw new FileUploadFailedException("We can not save avatar image please try again");
		}
		user.setAvatarRoute(solveRoute.toString());
		userRepository.save(user);

		return solveRoute.toString();
	}
	
	public byte[] getImgAvatar(String email) 
	{
		User	user = userRepository.findByEmail(email);
		try {
			Path	rutaArchivo = Path.of(user.getAvatarRoute());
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

	public UserDtoResponse	dataFile(String email)
	{
		User			user = userRepository.findByEmail(email);
		UserDtoResponse	fileDataResponse = new UserDtoResponse();

		fileDataResponse.setName(user.getName());
		fileDataResponse.setUsername(user.getUsername());
		fileDataResponse.setEmail(user.getEmail());
		fileDataResponse.setPasword(user.getPassword());

		return fileDataResponse;
	}
}
