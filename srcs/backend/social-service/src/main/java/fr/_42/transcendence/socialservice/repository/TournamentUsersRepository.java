
package fr._42.transcendence.socialservice.repository;

import fr._42.transcendence.socialservice.entity.TournamentUsers;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface TournamentUsersRepository extends JpaRepository<TournamentUsers, Long> {

	List<TournamentUsers> findByTournamentId(Long tournamentId);

	List<TournamentUsers> findByUserEmail(String userEmail);

	boolean existsByTournamentIdAndUserEmail(Long tournamentId, String userEmail);

	Optional<TournamentUsers>	findByTournamentIdAndUserEmail(Long tournamentId, String userEmail);
}
