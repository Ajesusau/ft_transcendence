package fr._42.transcendence.userservice.repository;

import fr._42.transcendence.userservice.entity.User;
import fr._42.transcendence.userservice.entity.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserRepository extends JpaRepository<User, Long> {
    User    findByEmail(String email);
    User    findByIntra42Id(Long intra42Id);
    boolean existsByEmail(String email);
    boolean existsByUsername(String username);
    boolean existsByIntra42Id(Long intra42Id);
    boolean existsByRole(UserRole role);
    long    countByRole(UserRole role);
    List<User> findTop20ByUsernameContainingIgnoreCaseAndIdNot(String username, Long id);
}
