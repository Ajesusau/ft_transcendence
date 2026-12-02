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
public class TournamentService {

//=========================== auxiliary functions

	private static void checkFieldsDto(TournamentDto	dto)
	{
		if (dto.description() == null || dto.description().isBlank()
				|| dto.description().isEmpty()|| dto.name() == null || dto.name().isEmpty()
				|| dto.initEventTime() == null || dto.inscriptionEventTime() == null
				|| dto.initEventTime().isBefore(Instant.now()) 
				|| dto.inscriptionEventTime().isBefore(Instant.now()))
			throw new InvalidData("Fields wrong or not completed");

		if (dto.inscriptionEventTime().isAfter(dto.initEventTime()))
			throw new InvalidData("Inscription must end before tournament starts");

		if (dto.description().length() > 250)
			throw new InvalidData("Description too long");
	}
//==========================


	public final TournamentRepository		tournamentRepository;
	public final TournamentUsersRepository	tournamentUsersRepository;

	private TournamentDto mapToDto(Tournament tournament)
	{
		return new TournamentDto(
			tournament.getId(),
			tournament.getName(),
			tournament.getDescription(),
			tournament.getInscriptionEventFinalTime(),
			tournament.getInitEventTime(),
			tournament.getCapacity(),
			Tournament.MAX_CAPACITY
		);
	}

	public TournamentDto	tournamentInit(TournamentDto dto)
	{
		checkFieldsDto(dto);

		Tournament	newTournament = new Tournament();

		newTournament.setName(dto.name());
		newTournament.setDescription(dto.description());
		newTournament.setCreationEventTime(Instant.now());
		newTournament.setInitEventTime(dto.initEventTime());
		newTournament.setInscriptionEventFinalTime(dto.inscriptionEventTime());
		newTournament.setCapacity(0);

		Tournament saved = tournamentRepository.save(newTournament);
		return mapToDto(saved);
	}

	@Transactional
	public void	petitionJoin(String email,Long id)
	{
		if (id == null)
			throw new InvalidData("Tournament null id");
		Tournament		Tour = tournamentRepository.findById(id).orElseThrow(()-> new TournamentNotFoundException("Cannot join tournament:does not exist"));

		if (Tour.getCapacity() >= Tournament.MAX_CAPACITY)
			throw new CapacityIsFullException("Capacity of tournament complete");
		if (Instant.now().isAfter(Tour.getInscriptionEventFinalTime()))
			throw new InscriptionClosedException("time of inscription finished");
		if (tournamentUsersRepository.existsByTournamentIdAndUserEmail(id, email))
			throw new UserIsAlreadyJoinedException("User already joined");

		TournamentUsers newParticipant = new TournamentUsers();

		newParticipant.setTournament(Tour);
		newParticipant.setUserEmail(email);

		Tour.setCapacity(Tour.getCapacity() + 1);

		tournamentUsersRepository.save(newParticipant);
	}

	@Transactional 
	public void	petitionLeave(String email, TournamentDto data)
	{
		if (data.id() == null)
			throw new InvalidData("Tournament null id");
		Tournament tour = tournamentRepository.findById(data.id()).orElseThrow(() -> new TournamentNotFoundException("Tournament not found"));

		if (Instant.now().isAfter(tour.getInitEventTime()))
			throw new TournamentAlreadyStartedException("Tournament just started");

		TournamentUsers participant = tournamentUsersRepository
			.findByTournamentIdAndUserEmail(data.id(), email)
			.orElseThrow(() -> new TournamentNotFoundException("User not found"));

		tour.setCapacity(tour.getCapacity() - 1 );
		tournamentUsersRepository.delete(participant);
	}

	public TournamentDto	getTournament(Long id)
	{
		Tournament tour = tournamentRepository.findById(id).orElseThrow(() -> new TournamentNotFoundException("Tournament not found"));
		return mapToDto(tour);
	}

	public List<String>	getlistusers(Long id)
	{
		if (id == null)
			throw new InvalidData("Tournament id does not exist");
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

	public List<TournamentDto>	getAllTournaments()
	{
		return tournamentRepository.findAll().stream().map(this::mapToDto).toList();
	}

	public List<TournamentDto>	getMyTournament(String email)
	{
		return tournamentUsersRepository.findByUserEmail(email)
			.stream()
			.map(TournamentUsers::getTournament)
			.map(this::mapToDto)
			.toList();
	}

	@Transactional
	public void	changeDataTournament(TournamentDto data)
	{
		if (data.id() == null)
			throw  new InvalidData("Tournament null id");
		Tournament	tour = tournamentRepository.findById(data.id()).orElseThrow(() -> new TournamentNotFoundException("Tournament not found"));
		
		if (Instant.now().isAfter(tour.getInitEventTime()))
			throw new TournamentAlreadyStartedException("Tournament in progress");
		
		checkFieldsDto(data);
		tour.setName(data.name());
		tour.setDescription(data.description());
		tour.setInscriptionEventFinalTime(data.inscriptionEventTime());
		tour.setInitEventTime(data.initEventTime());
		tournamentRepository.save(tour);

	}
}
