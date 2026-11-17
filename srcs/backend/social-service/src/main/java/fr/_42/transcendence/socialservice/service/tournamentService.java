package fr._42.transcendence.socialservice.service;

import java.util.List;
import java.time.Instant;

import org.springframework.stereotype.Service;

import fr._42.transcendence.socialservice.dto.TournamentDto;
import fr._42.transcendence.socialservice.entity.Tournament;
import fr._42.transcendence.socialservice.entity.TournamentUsers;
import fr._42.transcendence.socialservice.repository.TournamentRepository;
import fr._42.transcendence.socialservice.repository.TournamentUsersRepository;
import fr._42.transcendence.socialservice.exception.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service 
@RequiredArgsConstructor
public class tournamentService {

//=========================== axiliarfunctions

	private static void checkFieldsDto(TournamentDto	dto)
	{
		if (dto.Description().length() > 250)
			throw new InvalidData("Description to long");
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
		Tournament		Tour = tournamentRepository.findById(id).orElseThrow(()-> new TournamentNotFoundException("Can not join tournament not exist"));

		if (Instant.now().isAfter(Tour.getInscriptionEventFinalTime()))
			throw new InvalidData("time of inscription finished");
		if (tournamentUsersRepository.existsByTournamentIdAndUserEmail(id, email))
			throw new UserIsAlreadyJoinedException("User already joined");

		TournamentUsers newParticipant = new TournamentUsers();

		newParticipant.setTournament(Tour);
		newParticipant.setUserEmail(email);

		tournamentUsersRepository.save(newParticipant);
	}

	@Transactional 
	public void	petitionLeave(String email, TournamentDto data)
	{
		Tournament tour = tournamentRepository.findById(data.id()).orElseThrow(() -> new TournamentNotFoundException("Tournament not found"));

		if (Instant.now().isAfter(tour.getInitEventTime()))
			throw new TournamentAlreadyStartedException("Tournamet just started");

		TournamentUsers participant = tournamentUsersRepository
			.findByTournamentIdAndUserEmail(data.id(), email)
			.orElseThrow(() -> new TournamentNotFoundException("User not Found"));

		tournamentUsersRepository.delete(participant);
	}

	public TournamentDto	getTournament(Long id)
	{
		Tournament tour = tournamentRepository.findById(id).orElseThrow(() -> new TournamentNotFoundException("Tournament not found"));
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

	public void deleteTournament(Long id)
	{
		Tournament Tour = tournamentRepository.findById(id).orElseThrow(() -> new TournamentNotFoundException("Tournament not found"));
		tournamentRepository.delete(Tour);
	}
}
