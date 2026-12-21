package fr._42.transcendence.tournamentservice.service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import jakarta.transaction.Transactional;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import fr._42.transcendence.tournamentservice.dto.InscriptionDto;
import fr._42.transcendence.tournamentservice.dto.InscriptionRequest;
import fr._42.transcendence.tournamentservice.dto.InscriptionWebsocketEvent;
import fr._42.transcendence.tournamentservice.dto.UpdateInscriptionRequest;
import fr._42.transcendence.tournamentservice.entity.Inscription;
import fr._42.transcendence.tournamentservice.entity.InscriptionUsers;
import fr._42.transcendence.tournamentservice.exception.CapacityIsFullException;
import fr._42.transcendence.tournamentservice.exception.InscriptionClosedException;
import fr._42.transcendence.tournamentservice.exception.InscriptionNotFoundException;
import fr._42.transcendence.tournamentservice.exception.InvalidData;
import fr._42.transcendence.tournamentservice.exception.UserIsAlreadyJoinedException;
import fr._42.transcendence.tournamentservice.repository.InscriptionRepository;
import fr._42.transcendence.tournamentservice.repository.InscriptionUsersRepository;
import lombok.RequiredArgsConstructor;

@Service 
@RequiredArgsConstructor
public class InscriptionService {


	public final InscriptionRepository		tournamentRepository;
	public final InscriptionUsersRepository	tournamentUsersRepository;
	public final ApplicationEventPublisher	events;

	private InscriptionDto mapToDto(Inscription tournament)
	{
		return new InscriptionDto(
			tournament.getId(),
			tournament.getName(),
			tournament.getDescription(),
			tournament.getLocation(),
			tournament.getInscriptionEventFinalTime(),
			tournament.getInitEventTime(),
			tournament.getCapacity(),
			Inscription.MAX_CAPACITY
		);
	}

	public InscriptionDto	tournamentInit(InscriptionRequest dto)
	{

		Inscription	newTournament = new Inscription();

		newTournament.setName(dto.name());
		newTournament.setDescription(dto.description());
		newTournament.setLocation(dto.location());
		newTournament.setCreationEventTime(Instant.now());
		newTournament.setInitEventTime(dto.initEventTime());
		newTournament.setInscriptionEventFinalTime(dto.inscriptionEventTime());
		newTournament.setCapacity(0);

		Inscription saved = tournamentRepository.save(newTournament);

		events.publishEvent(new InscriptionWebsocketEvent("CREATED", mapToDto(saved)));
		return mapToDto(saved);
	}

	@Transactional
	public void	petitionJoin(Long userId,Long id)
	{
		if (id == null)
			throw new InvalidData("Tournament null id");
		Inscription		Tour = tournamentRepository.findWithLockById(id).orElseThrow(()-> new InscriptionNotFoundException("Cannot join tournament:does not exist"));

		if (Tour.getCapacity() >= Inscription.MAX_CAPACITY)
			throw new CapacityIsFullException("Capacity of tournament complete");
		if (Instant.now().isAfter(Tour.getInscriptionEventFinalTime()))
			throw new InscriptionClosedException("time of inscription finished");
		if (tournamentUsersRepository.existsByTournamentIdAndUserId(id, userId))
			throw new UserIsAlreadyJoinedException("User already joined");

		InscriptionUsers newParticipant = new InscriptionUsers();

		newParticipant.setTournament(Tour);
		newParticipant.setUserId(userId);

		Tour.setCapacity(Tour.getCapacity() + 1);

		tournamentUsersRepository.save(newParticipant);
		events.publishEvent(new InscriptionWebsocketEvent("UPDATE", mapToDto(Tour)));
	}

	@Transactional 
	public void	petitionLeave(Long userId, Long id)
	{
		Inscription tour = tournamentRepository.findWithLockById(id).orElseThrow(() -> new InscriptionNotFoundException("Tournament not found"));

		if (Instant.now().isAfter(tour.getInscriptionEventFinalTime()))
			throw new InscriptionClosedException("Cannot leave tournament: inscription is closed");

		InscriptionUsers participant = tournamentUsersRepository
			.findByTournamentIdAndUserId(id, userId)
			.orElseThrow(() -> new InscriptionNotFoundException("User not found"));

		tour.setCapacity(tour.getCapacity() - 1 );
		tournamentUsersRepository.delete(participant);
		events.publishEvent(new InscriptionWebsocketEvent("UPDATE", mapToDto(tour)));
	}

	public InscriptionDto	getTournament(Long id)
	{
		Inscription tour = tournamentRepository.findById(id).orElseThrow(() -> new InscriptionNotFoundException("Tournament not found"));
		return mapToDto(tour);
	}

	public List<Long>	getlistusers(Long id)
	{
		if (id == null)
			throw new InvalidData("Tournament id does not exist");
		List<Long> usuarios = tournamentUsersRepository.findByTournamentId(id)
			.stream()
			.map(InscriptionUsers::getUserId)
			.toList();
		return usuarios;
	}

	public void deleteTournament(Long id)
	{
		Inscription Tour = tournamentRepository.findById(id).orElseThrow(() -> new InscriptionNotFoundException("Tournament not found"));
		tournamentRepository.delete(Tour);
		events.publishEvent(new InscriptionWebsocketEvent("DELETE", mapToDto(Tour)));
	}

	public List<InscriptionDto>	getAllTournaments()
	{
		return tournamentRepository.findAll().stream().map(this::mapToDto).toList();
	}

	public List<InscriptionDto>	getMyTournament(Long userId)
	{
		if (userId == null)
			throw new InvalidData("Invalid user id");
		return tournamentUsersRepository.findByUserId(userId)
			.stream()
			.map(InscriptionUsers::getTournament)
			.map(this::mapToDto)
			.toList();
	}

	@Transactional
	public void	changeDataTournament(Long id,UpdateInscriptionRequest data)
	{
		Inscription	tour = tournamentRepository.findById(id).orElseThrow(() -> new InscriptionNotFoundException("Tournament not found"));
		
		if (Instant.now().isAfter(tour.getInscriptionEventFinalTime()))
			throw new InscriptionClosedException("Cannot modify tournament: inscription is closed");
	
		tour.setName(data.name());
		tour.setDescription(data.description());
		tour.setLocation(data.location());
		tour.setInscriptionEventFinalTime(data.inscriptionEventTime());
		tour.setInitEventTime(data.initEventTime());
		tournamentRepository.save(tour);
		events.publishEvent(new InscriptionWebsocketEvent("UPDATE",mapToDto(tour)));

	}

	public List<InscriptionDto>	getInscriptionTimeEnd()
	{
		Instant					present = Instant.now();
		Instant					past = present.minus(24, ChronoUnit.HOURS);
		List <InscriptionDto>	ended = tournamentRepository
								.findByInscriptionEventFinalTimeBetween(past, present)
								.stream().map(this::mapToDto)
								.toList();

		return  ended;
	}
}
