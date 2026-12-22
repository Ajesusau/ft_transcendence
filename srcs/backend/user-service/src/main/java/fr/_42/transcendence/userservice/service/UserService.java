package fr._42.transcendence.userservice.service;

import fr._42.transcendence.userservice.dto.*;
import fr._42.transcendence.userservice.entity.User;
import fr._42.transcendence.userservice.entity.UserRole;
import fr._42.transcendence.userservice.exception.*;
import fr._42.transcendence.userservice.repository.UserRepository;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID; // I use that import to generate ramdom names photos

//File management java imports
import java.nio.file.Path;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.io.IOException;
import java.util.Set;

@Service
public class UserService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final InternalUserDataClient internalUserDataClient;
    private final TokenBlacklistService tokenBlacklistService;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, EmailService emailService, InternalUserDataClient internalUserDataClient, TokenBlacklistService tokenBlacklistService) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
	    this.emailService = emailService;
	    this.internalUserDataClient = internalUserDataClient;
	    this.tokenBlacklistService = tokenBlacklistService;
    }

	public String saveImgAvatar(Long userId, MultipartFile file) {
		validateAvatarFile(file);
		try {
			byte[] bytes = file.getBytes();
			validateImageMagicBytes(bytes, file.getContentType());
			String extension = extensionFromContentType(file.getContentType());
			return storeAvatar(userId, bytes, extension);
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
		String oldUrl = user.getAvatarUrl();
		if (oldUrl != null && !oldUrl.isBlank()) {
			try {
				Files.deleteIfExists(Path.of(oldUrl));
			} catch (IOException ignored) {
			}
		}
		user.setAvatarUrl(solveRoute.toString());
		userRepository.save(user);
		return resolveAvatarUrl(user);
	}

	public AvatarFileResponse getImgAvatar(Long userId) {
		User user = userRepository.findById(userId)
				.orElseThrow(() -> new UserNotFoundException("Usuario no encontrado"));

		if (user.getAvatarUrl() == null || user.getAvatarUrl().isBlank()) {
			throw new FileNotFoundException("Avatar image not found");
		}

		try {
			Path avatarUrl = Path.of(user.getAvatarUrl());
			byte[] bytes = Files.readAllBytes(avatarUrl);
			MediaType mediaType = mediaTypeFromPath(avatarUrl);
			return new AvatarFileResponse(bytes, mediaType);
		} catch (NoSuchFileException ex) {
			throw new FileNotFoundException("Avatar image not found");
		} catch (IOException ex) {
			throw new FileUploadFailedException("We can not save avatar image please try again");
		}
	}

	public void deleteAvatarFile(Long userId) {
		User user = userRepository.findById(userId)
				.orElseThrow(() -> new UserNotFoundException("Usuario no encontrado"));
		String avatarUrl = user.getAvatarUrl();
		if (avatarUrl == null || avatarUrl.isBlank()) {
			return;
		}

		try {
			Files.deleteIfExists(Path.of(avatarUrl));
		} catch (IOException ex) {
			throw new FileUploadFailedException("We can not delete avatar image please try again");
		}
		user.setAvatarUrl(null);
		userRepository.save(user);
	}

	public UserMeResponse getUserData(Long userId) {
		User user = userRepository.findById(userId)
				.orElseThrow(() -> new InvalidCredentialsException("Usuario no encontrado"));

		return new UserMeResponse(
				user.getId(),
				user.getName(),
				user.getUsername(),
				user.getEmail(),
				resolveAvatarUrl(user),
				user.isTwoFactorEnabled(),
				user.getRole()
		);
	}

	public UserMeResponse updateUserData(Long userId, UserUpdateRequest request) {
		User user = userRepository.findById(userId)
				.orElseThrow(() -> new InvalidCredentialsException("Usuario no encontrado"));
		if (!request.name().equals(user.getName())) {
			user.setName(request.name());
		}
		if (!request.username().equals(user.getUsername())) {
			if (userRepository.existsByUsername(request.username())) {
				throw new UserAlreadyExistsException("El nombre se usuario ya esta en uso");
			}
			user.setUsername(request.username());
		}
		if (!request.email().equals(user.getEmail())) {
			if (userRepository.existsByEmail(request.email())) {
				throw new UserAlreadyExistsException("El correo ya esta registrado");
			}
			user.setEmail(request.email());
		}
		userRepository.save(user);
		return getUserData(userId);
	}

	public User addUser(UserDTO userDTO) {
		if (userRepository.existsByEmail(userDTO.email()))
			throw new UserAlreadyExistsException("El correo ya está registrado");
		if (userRepository.existsByUsername(userDTO.username())) {
			throw new UserAlreadyExistsException("El nombre de usuario ya esta en uso");
		}
		if (userDTO.intra42Id() != null && userRepository.existsByIntra42Id(userDTO.intra42Id())) {
			throw new UserAlreadyExistsException("La cuenta de 42 ya está registrada");
		}
		User user = new User();
		user.setName(userDTO.name());
		user.setEmail(userDTO.email());
		user.setUsername(userDTO.username());
		user.setPassword(userDTO.password());
		user.setAvatarUrl(userDTO.avatarUrl());
		user.setIntra42Id(userDTO.intra42Id());
		userRepository.save(user);
		return user;
	}

	public UserProfileResponse getUserProfile(Long userId) {
		User user = userRepository.findById(userId)
				.orElseThrow(() -> new UserNotFoundException("Usuario no encontrado"));

		return new UserProfileResponse(
				user.getId(),
				user.getName(),
				user.getUsername(),
				resolveAvatarUrl(user)
		);
	}

	public void changeUserPassword(Long userId, ChangeUserPasswordRequest request) {
		User user = userRepository.findById(userId)
				.orElseThrow(() -> new InvalidCredentialsException("Usuario no encontrado"));
		if (user.getPassword() != null) {
			if (request.currentPassword() == null
					|| !passwordEncoder.matches(request.currentPassword(), user.getPassword())) {
				throw new InvalidCredentialsException("Credenciales invalidas");
			}
		}
		user.setPassword(passwordEncoder.encode(request.newPassword()));
		userRepository.save(user);
		tokenBlacklistService.revokeUserTokens(userId);
	}

	public boolean existsByUsername(String username) {
		return userRepository.existsByUsername(username);
	}

	public boolean existsByEmail(String email) {
		return userRepository.existsByEmail(email);
	}

	public User findByIntra42Id(Long intra42Id) {
		return userRepository.findByIntra42Id(intra42Id);
	}

	public User findById(Long userId) {
		return userRepository.findById(userId)
				.orElseThrow(() -> new InvalidCredentialsException("Usuario no encontrado"));
	}

	public List<AdminUserDataResponse> adminGetUsers() {
		return userRepository.findAll().stream()
				.map(this::toAdminUserDataResponse)
				.toList();
	}

	public AdminUserDataResponse adminGetUserData(Long userId) {
		User user = userRepository.findById(userId)
				.orElseThrow(() -> new UserNotFoundException("Usuario no encontrado"));

		return toAdminUserDataResponse(user);
	}

	public AdminUserDataResponse adminUpdateUserData(Long userId, AdminUserUpdateRequest request) {
		User user = userRepository.findById(userId)
				.orElseThrow(() -> new UserNotFoundException("Usuario no encontrado"));
		if (!request.name().equals(user.getName())) {
			user.setName(request.name());
		}
		if (!request.username().equals(user.getUsername())) {
			if (userRepository.existsByUsername(request.username())) {
				throw new UserAlreadyExistsException("El nombre se usuario ya esta en uso");
			}
			user.setUsername(request.username());
		}
		if (!request.email().equals(user.getEmail())) {
			if (userRepository.existsByEmail(request.email())) {
				throw new UserAlreadyExistsException("El correo ya esta registrado");
			}
			user.setEmail(request.email());
		}
		userRepository.save(user);
		return toAdminUserDataResponse(user);
	}

	public AdminUserDataResponse adminGrantPrivileges(Long userId) {
		User user = userRepository.findById(userId)
				.orElseThrow(() -> new UserNotFoundException("Usuario no encontrado"));
		if (user.getRole() == UserRole.ADMIN) {
			return toAdminUserDataResponse(user);
		}
		user.setRole(UserRole.ADMIN);
		userRepository.save(user);
		tokenBlacklistService.revokeUserTokens(userId);
		return toAdminUserDataResponse(user);
	}

	public AdminUserDataResponse adminRevokePrivileges(Long adminId, Long userId) {
		User user = userRepository.findById(userId)
				.orElseThrow(() -> new UserNotFoundException("Usuario no encontrado"));
		if (userId.equals(adminId)) {
			throw new ForbiddenOperationException("No puedes eliminar permisos a tu usuario");
		}
		if (user.getRole() == UserRole.USER) {
			return toAdminUserDataResponse(user);
		}
		if (userRepository.countByRole(UserRole.ADMIN) <= 1) {
			throw new ForbiddenOperationException("No puedes quitar permisos al último administrador. Asigna primero otro administrador.");
		}
		user.setRole(UserRole.USER);
		userRepository.save(user);
		tokenBlacklistService.revokeUserTokens(userId);
		return toAdminUserDataResponse(user);
	}

	@Transactional
	public void adminDeleteUser(Long adminId, Long userId, String confirmation) {
		User user = userRepository.findById(userId)
				.orElseThrow(() -> new UserNotFoundException("Usuario no encontrado"));
		if (userId.equals(adminId)) {
			throw new ForbiddenOperationException("No puedes eliminar tu usuario");
		}
		if (!user.getUsername().equals(confirmation)) {
			throw new InvalidRequestException("Confirmación inválida: escribe el username del usuario a eliminar");
		}
		if (user.getRole() == UserRole.ADMIN && userRepository.countByRole(UserRole.ADMIN) <= 1) {
			throw new ForbiddenOperationException("No puedes eliminar al último administrador. Asigna primero otro administrador.");
		}
		String email = user.getEmail();
		String username = user.getUsername();

		try {
			exportUserData(user.getId());
		} catch (EmailSendException ignored) {
		}
		deleteAvatarFile(user.getId());
		userRepository.deleteById(user.getId());
		userRepository.flush();
		internalUserDataClient.deleteSocialData(userId);
		internalUserDataClient.deleteTournamentData(userId);
		tokenBlacklistService.revokeUserTokens(user.getId());
		try {
			emailService.sendDeletionConfirmation(email, username);
		} catch (EmailSendException ignored) {
		}
	}

	public void exportUserData(Long userId) {
		User user = userRepository.findById(userId)
				.orElseThrow(() -> new InvalidCredentialsException("Usuario no encontrado"));
		byte[] avatarBytes = null;
		String avatarFilename = null;

		if (user.getAvatarUrl() != null && !user.getAvatarUrl().isBlank()) {
			Path path = Path.of(user.getAvatarUrl());
			if (Files.exists(path)) {
				try {
					avatarBytes = Files.readAllBytes(path);
					avatarFilename = "avatar" + extensionFromPath(path);
				} catch (IOException ex) {
					throw new FileUploadFailedException("...");
				}
			}
		}

		SocialUserDataExportResponse socialData = internalUserDataClient.exportSocialData(userId);
		TournamentUserDataExportResponse tournamentData = internalUserDataClient.exportTournamentData(userId);

		UserDataResponse data = new UserDataResponse(
				user.getId(),
				user.getName(),
				user.getUsername(),
				user.getEmail(),
				user.isTwoFactorEnabled(),
				user.getRole(),
				socialData.friendships(),
				socialData.chatMessages(),
				tournamentData.tournaments(),
				tournamentData.positions()
		);
		emailService.sendDataExport(user.getEmail(), data, avatarBytes, avatarFilename);
	}

	@Transactional
	public void deleteUser(Long userId, String confirmation){

		User user = userRepository.findById(userId)
				.orElseThrow(() -> new InvalidCredentialsException("Usuario no encontrado"));
		if (!user.getUsername().equals(confirmation)) {
			throw new InvalidCredentialsException("Confirmación inválida");
		}

		if(user.getRole() == UserRole.ADMIN && userRepository.countByRole(UserRole.ADMIN) <=1){
			throw new ForbiddenOperationException("No puedes eliminar tu cuenta porque eres el último administrador. Asigna primero otro administrador.");
		}

		String email = user.getEmail();
		String username = user.getUsername();

		try {
			exportUserData(user.getId());
		} catch (EmailSendException ignored) {
		}
		deleteAvatarFile(user.getId());
		userRepository.deleteById(userId);
		userRepository.flush();
		internalUserDataClient.deleteSocialData(userId);
		internalUserDataClient.deleteTournamentData(userId);
		tokenBlacklistService.revokeUserTokens(userId);
		try {
			emailService.sendDeletionConfirmation(email, username);
		} catch (EmailSendException ignored) {
		}
	}

	public List<UserProfileResponse> getUsersByIds(List<Long> ids) {
		return userRepository.findAllById(ids).stream()
				.map(user -> new UserProfileResponse(user.getId(), user.getName(), user.getUsername(), resolveAvatarUrl(user)))
				.toList();
	}

	public List<UserProfileResponse> searchByUsername(Long userId, String username) {
		if (username == null || username.isBlank()) {
			return List.of();
		}
		return userRepository.findTop20ByUsernameContainingIgnoreCaseAndIdNot(username.trim(), userId).stream()
				.map(user -> new UserProfileResponse(user.getId(), user.getName(), user.getUsername(), resolveAvatarUrl(user)))
				.toList();
	}

	private AdminUserDataResponse toAdminUserDataResponse(User user) {
		return new AdminUserDataResponse(
				user.getId(),
				user.getName(),
				user.getUsername(),
				user.getEmail(),
				resolveAvatarUrl(user),
				user.isTwoFactorEnabled(),
				user.getRole()
		);
	}

	private void validateAvatarFile(MultipartFile file) {
		if (file == null || file.isEmpty()) {
			throw new InvalidFileException("Debes enviar una imagen");
		}
		String contentType = file.getContentType();
		if (contentType == null || !Set.of("image/jpeg", "image/png", "image/webp").contains(contentType)) {
			throw new InvalidFileException("Solo se permiten imágenes JPEG, PNG o WebP");
		}
	}

	private void validateImageMagicBytes(byte[] bytes, String contentType) {
		boolean valid = false;
		if ("image/jpeg".equals(contentType)) {
			valid = bytes.length >= 3
					&& (bytes[0] & 0xFF) == 0xFF
					&& (bytes[1] & 0xFF) == 0xD8
					&& (bytes[2] & 0xFF) == 0xFF;
		} else if ("image/png".equals(contentType)) {
			valid = bytes.length >= 8
					&& (bytes[0] & 0xFF) == 0x89
					&& bytes[1] == 0x50
					&& bytes[2] == 0x4E
					&& bytes[3] == 0x47
					&& bytes[4] == 0x0D
					&& bytes[5] == 0x0A
					&& bytes[6] == 0x1A
					&& bytes[7] == 0x0A;
		} else if ("image/webp".equals(contentType)) {
			valid = bytes.length >= 12
					&& bytes[0] == 'R' && bytes[1] == 'I' && bytes[2] == 'F' && bytes[3] == 'F'
					&& bytes[8] == 'W' && bytes[9] == 'E' && bytes[10] == 'B' && bytes[11] == 'P';
		}
		if (!valid) {
			throw new InvalidFileException("El archivo no es una imagen JPEG, PNG o WebP válida");
		}
	}

	private String extensionFromPath(Path path) {
		String name = path.getFileName().toString().toLowerCase();
		if (name.endsWith(".png")) return ".png";
		if (name.endsWith(".webp")) return ".webp";
		if (name.endsWith(".jpg") || name.endsWith(".jpeg")) return ".jpg";
		throw new InvalidFileException("Formato de avatar no soportado");
	}

	private String extensionFromContentType(String contentType) {
		return switch (contentType) {
			case "image/jpeg" -> ".jpg";
			case "image/png" -> ".png";
			case "image/webp" -> ".webp";
			default -> throw new InvalidFileException("Solo se permiten imágenes JPEG, PNG o WebP");
		};
	}

	private MediaType mediaTypeFromPath(Path path) {
		String name = path.getFileName().toString().toLowerCase();
		if (name.endsWith(".png"))  return MediaType.IMAGE_PNG;
		if (name.endsWith(".webp")) return MediaType.parseMediaType("image/webp");
		if (name.endsWith(".jpg") || name.endsWith(".jpeg")) return MediaType.IMAGE_JPEG;
		throw new InvalidFileException("Formato de avatar no soportado");
	}

	private String resolveAvatarUrl(User user){
		String	avatar = null;
		if (user.getAvatarUrl() != null){
			avatar = "user/"+ user.getId() +"/avatar";
		}
		return avatar;
	}
}
