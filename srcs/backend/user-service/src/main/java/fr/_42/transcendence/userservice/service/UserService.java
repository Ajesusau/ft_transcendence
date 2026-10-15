package fr._42.transcendence.userservice.service;

import fr._42.transcendence.userservice.entity.User;
import fr._42.transcendence.userservice.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.nio.file.Path;
import java.nio.file.Files;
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

	public String saveImgAvatar(String email, MultipartFile file) throws IOException{
		User	user = userRepository.findByEmail(email);
		Path	route = Path.of("/uploads/avatarImg");
		String	fileName= user.getId() + "_" + file.getOriginalFilename();
		Path	solveRoute =  route.resolve(fileName);

		Files.createDirectories(route);
		file.transferTo(solveRoute);
		user.setAvatarRoute(solveRoute.toString());
		userRepository.save(user);

		return solveRoute.toString();
	}
	
	public byte[] getImgAvatar(String email) throws IOException {
		User user = userRepository.findByEmail(email);
		Path rutaArchivo = Path.of(user.getAvatarRoute());
			return Files.readAllBytes(rutaArchivo);
	}
}
