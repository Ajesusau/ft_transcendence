package fr._42.transcendence.userservice.repository;

import fr._42.transcendence.userservice.entity.User;
import fr._42.transcendence.userservice.entity.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
    User findByEmail(String email);
    boolean existsByEmail(String email);
    boolean existsByUsername(String username);
    boolean existsByRole(UserRole role);
}
