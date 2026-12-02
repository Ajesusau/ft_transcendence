package fr._42.transcendence.socialservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import fr._42.transcendence.socialservice.entity.Tournament;

@Repository
public interface TournamentRepository extends JpaRepository<Tournament, Long>{

	
}
