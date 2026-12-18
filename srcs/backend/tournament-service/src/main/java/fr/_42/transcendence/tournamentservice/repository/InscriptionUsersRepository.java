
package fr._42.transcendence.tournamentservice.repository;

import fr._42.transcendence.tournamentservice.entity.InscriptionUsers;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface InscriptionUsersRepository extends JpaRepository<InscriptionUsers, Long> {

	List<InscriptionUsers> findByTournamentId(Long tournamentId);

	List<InscriptionUsers> findByUserId(Long userId);

	boolean existsByTournamentIdAndUserId(Long tournamentId, Long userId);

	Optional<InscriptionUsers>	findByTournamentIdAndUserId(Long tournamentId, Long userId);
}
