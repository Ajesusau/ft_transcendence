package fr._42.transcendence.socialservice.service;

import java.util.List;
import java.time.Instant;

import org.springframework.stereotype.Service;

import fr._42.transcendence.socialservice.dto.TournamentDto;
import fr._42.transcendence.socialservice.entity.Tournament;
import fr._42.transcendence.socialservice.entity.TournamentUsers;
import fr._42.transcendence.socialservice.repository.TournamentRepository;
import fr._42.transcendence.socialservice.repository.TournamentUsersRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service 
@RequiredArgsConstructor
public class tournamentService {

//=========================== axiliarfunctions

	private static void checkFieldsDto(TournamentDto	dto)
	{
		if (dto.Description().length() > 250)
			throw new IllegalArgumentException("canbiar despues");
	}
//==========================


	public final TournamentRepository		tournamentRepository;
	public final TournamentUsersRepository	tournamentUsersRepository;

	private TournamentDto mapToDto(Tournament tournament)
	{
		return new TournamentDto(
			tournament.getId(),
			tournament.getDescription(),
			tournament.getModal(),
			tournament.getInscriptionEventFinalTime(),
			tournament.getInitEventTime()
		);
	}

	public TournamentDto	tournamentInit(TournamentDto dto)
	{
		checkFieldsDto(dto);

		Tournament	newTournament = new Tournament();

		newTournament.setDescription(dto.Description());
		newTournament.setModal(dto.Modal());
		newTournament.setCreationEventTime(Instant.now());
		newTournament.setInitEventTime(dto.InitEventTime());
		newTournament.setInscriptionEventFinalTime(dto.InscriptionEventTime());

		Tournament saved = tournamentRepository.save(newTournament);
		return mapToDto(saved);
	}

	@Transactional
	public void	petitionJoin(String email,Long id )
	{
		Tournament		Tour = tournamentRepository.findById(id).orElseThrow();

		if (Instant.now().isAfter(Tour.getInscriptionEventFinalTime()))
			throw new IllegalArgumentException("time of inscription finished");
		if (tournamentUsersRepository.existsByTournamentIdAndUserEmail(id, email))
			throw new IllegalStateException("User already joined");

		TournamentUsers newParticipant = new TournamentUsers();

		newParticipant.setTournament(Tour);
		newParticipant.setUserEmail(email);

		tournamentUsersRepository.save(newParticipant);
	}

	@Transactional 
	public void	petitionLeave(String email, TournamentDto data)
	{
		Tournament tour = tournamentRepository.findById(data.id()).orElseThrow();

		if (Instant.now().isAfter(tour.getInitEventTime()))
			throw new IllegalArgumentException("el evento ya inicio");

		TournamentUsers participant = tournamentUsersRepository
			.findByTournamentIdAndUserEmail(data.id(), email)
			.orElseThrow(() -> new IllegalArgumentException("Not found user"));

		tournamentUsersRepository.delete(participant);
	}

	public TournamentDto	getTournament(Long id)
	{
		Tournament tour = tournamentRepository.findById(id).orElseThrow();
		return mapToDto(tour);
	}

	public List<String>	getlistusers(Long id)
	{
		List<String> usuarios = tournamentUsersRepository.findByTournamentId(id)
			.stream()
			.map(TournamentUsers::getUserEmail)
			.toList();

		return usuarios;
	}
}
