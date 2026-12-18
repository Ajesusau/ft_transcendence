package fr._42.transcendence.tournamentservice.repository;

import java.time.Instant;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import fr._42.transcendence.tournamentservice.entity.Inscription;

@Repository
public interface InscriptionRepository extends JpaRepository<Inscription, Long>{

	List<Inscription> findByInscriptionEventFinalTimeBetween(Instant start, Instant end);
}
