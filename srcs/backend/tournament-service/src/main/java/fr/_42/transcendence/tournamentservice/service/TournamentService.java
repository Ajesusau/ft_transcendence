package fr._42.transcendence.tournamentservice.service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import jakarta.transaction.Transactional;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import fr._42.transcendence.tournamentservice.dto.InscriptionRequest;
import fr._42.transcendence.tournamentservice.dto.TournamentDto;
import fr._42.transcendence.tournamentservice.dto.TournamentWebsocketEvent;
import fr._42.transcendence.tournamentservice.dto.UpdateTournamentRequest;
import fr._42.transcendence.tournamentservice.entity.Tournament;
import fr._42.transcendence.tournamentservice.entity.TournamentUsers;
import fr._42.transcendence.tournamentservice.exception.CapacityIsFullException;
import fr._42.transcendence.tournamentservice.exception.InscriptionClosedException;
import fr._42.transcendence.tournamentservice.exception.InvalidData;
import fr._42.transcendence.tournamentservice.exception.TournamentAlreadyStartedException;
import fr._42.transcendence.tournamentservice.exception.TournamentNotFoundException;
import fr._42.transcendence.tournamentservice.exception.UserIsAlreadyJoinedException;
import fr._42.transcendence.tournamentservice.repository.TournamentRepository;
import fr._42.transcendence.tournamentservice.repository.TournamentUsersRepository;
import lombok.RequiredArgsConstructor;

@Service 
@RequiredArgsConstructor
public class TournamentService {


	public final TournamentRepository		tournamentRepository;
	public final TournamentUsersRepository	tournamentUsersRepository;
	public final ApplicationEventPublisher	events;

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

	public TournamentDto	tournamentInit(InscriptionRequest dto)
	{

		Tournament	newTournament = new Tournament();

		newTournament.setName(dto.name());
		newTournament.setDescription(dto.description());
		newTournament.setCreationEventTime(Instant.now());
		newTournament.setInitEventTime(dto.initEventTime());
		newTournament.setInscriptionEventFinalTime(dto.inscriptionEventTime());
		newTournament.setCapacity(0);

		Tournament saved = tournamentRepository.save(newTournament);

		events.publishEvent(new TournamentWebsocketEvent("CREATED", mapToDto(saved)));
		return mapToDto(saved);
	}

	@Transactional
	public void	petitionJoin(Long userId,Long id)
	{
		if (id == null)
			throw new InvalidData("Tournament null id");
		Tournament		Tour = tournamentRepository.findById(id).orElseThrow(()-> new TournamentNotFoundException("Cannot join tournament:does not exist"));

		if (Tour.getCapacity() >= Tournament.MAX_CAPACITY)
			throw new CapacityIsFullException("Capacity of tournament complete");
		if (Instant.now().isAfter(Tour.getInscriptionEventFinalTime()))
			throw new InscriptionClosedException("time of inscription finished");
		if (tournamentUsersRepository.existsByTournamentIdAndUserId(id, userId))
			throw new UserIsAlreadyJoinedException("User already joined");

		TournamentUsers newParticipant = new TournamentUsers();

		newParticipant.setTournament(Tour);
		newParticipant.setUserId(userId);

		Tour.setCapacity(Tour.getCapacity() + 1);

		tournamentUsersRepository.save(newParticipant);
		events.publishEvent(new TournamentWebsocketEvent("UPDATE", mapToDto(Tour)));
	}

	@Transactional 
	public void	petitionLeave(Long userId, Long id)
	{
		Tournament tour = tournamentRepository.findById(id).orElseThrow(() -> new TournamentNotFoundException("Tournament not found"));

		if (Instant.now().isAfter(tour.getInitEventTime()))
			throw new TournamentAlreadyStartedException("Tournament just started");

		TournamentUsers participant = tournamentUsersRepository
			.findByTournamentIdAndUserId(id, userId)
			.orElseThrow(() -> new TournamentNotFoundException("User not found"));

		tour.setCapacity(tour.getCapacity() - 1 );
		tournamentUsersRepository.delete(participant);
		events.publishEvent(new TournamentWebsocketEvent("UPDATE", mapToDto(tour)));
	}

	public TournamentDto	getTournament(Long id)
	{
		Tournament tour = tournamentRepository.findById(id).orElseThrow(() -> new TournamentNotFoundException("Tournament not found"));
		return mapToDto(tour);
	}

	public List<Long>	getlistusers(Long id)
	{
		if (id == null)
			throw new InvalidData("Tournament id does not exist");
		List<Long> usuarios = tournamentUsersRepository.findByTournamentId(id)
			.stream()
			.map(TournamentUsers::getUserId)
			.toList();
		return usuarios;
	}

	public void deleteTournament(Long id)
	{
		Tournament Tour = tournamentRepository.findById(id).orElseThrow(() -> new TournamentNotFoundException("Tournament not found"));
		tournamentRepository.delete(Tour);
		events.publishEvent(new TournamentWebsocketEvent("DELETE", mapToDto(Tour)));
	}

	public List<TournamentDto>	getAllTournaments()
	{
		return tournamentRepository.findAll().stream().map(this::mapToDto).toList();
	}

	public List<TournamentDto>	getMyTournament(Long userId)
	{
		return tournamentUsersRepository.findByUserId(userId)
			.stream()
			.map(TournamentUsers::getTournament)
			.map(this::mapToDto)
			.toList();
	}

	@Transactional
	public void	changeDataTournament(Long id,UpdateTournamentRequest data)
	{
		Tournament	tour = tournamentRepository.findById(id).orElseThrow(() -> new TournamentNotFoundException("Tournament not found"));
		
		if (Instant.now().isAfter(tour.getInitEventTime()))
			throw new TournamentAlreadyStartedException("Tournament in progress");
		
		tour.setName(data.name());
		tour.setDescription(data.description());
		tour.setInscriptionEventFinalTime(data.inscriptionEventTime());
		tour.setInitEventTime(data.initEventTime());
		tournamentRepository.save(tour);
		events.publishEvent(new TournamentWebsocketEvent("UPDATE",mapToDto(tour)));

	}

	public List<TournamentDto>	getInscriptionTimeEnd()
	{
		Instant					present = Instant.now();
		Instant					past = present.minus(24, ChronoUnit.HOURS);
		List <TournamentDto>	ended = tournamentRepository
								.findByInscriptionEventFinalTimeBetween(past, present)
								.stream().map(this::mapToDto)
								.toList();

		return  ended;
	}
}
