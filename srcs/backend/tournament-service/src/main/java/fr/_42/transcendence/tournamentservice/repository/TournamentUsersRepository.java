
package fr._42.transcendence.tournamentservice.repository;

import fr._42.transcendence.tournamentservice.entity.TournamentUsers;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface TournamentUsersRepository extends JpaRepository<TournamentUsers, Long> {

	List<TournamentUsers> findByTournamentId(Long tournamentId);

	List<TournamentUsers> findByUserId(Long userId);

	boolean existsByTournamentIdAndUserId(Long tournamentId, Long userId);

	Optional<TournamentUsers>	findByTournamentIdAndUserId(Long tournamentId, Long userId);
}
