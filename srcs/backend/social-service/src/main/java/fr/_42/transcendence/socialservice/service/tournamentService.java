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
		if (dto.Description() == null || dto.Description().isBlank() || dto.Description().isEmpty() ||
			dto.Modal() == null || !(dto.Modal().equals("1 vs 1") || dto.Modal().equals("2 vs 2")))
			throw new InvalidData("Fields wrong or not completed");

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
			tournament.getName(),
			tournament.getDescription(),
			tournament.getModal(),
			tournament.getInscriptionEventFinalTime(),
			tournament.getInitEventTime(),
			tournament.getCapacity()
		);
	}

	public TournamentDto	tournamentInit(TournamentDto dto)
	{
		checkFieldsDto(dto);

		Tournament	newTournament = new Tournament();

		newTournament.setName(dto.name());
		newTournament.setDescription(dto.Description());
		newTournament.setModal(dto.Modal());
		newTournament.setCreationEventTime(Instant.now());
		newTournament.setInitEventTime(dto.InitEventTime());
		newTournament.setInscriptionEventFinalTime(dto.InscriptionEventTime());
		newTournament.setCapacity(0);

		Tournament saved = tournamentRepository.save(newTournament);
		return mapToDto(saved);
	}

	@Transactional
	public void	petitionJoin(String email,Long id, String role)
	{
		if (id == null)
			throw new InvalidData("Tournament Null id");
		Tournament		Tour = tournamentRepository.findById(id).orElseThrow(()-> new TournamentNotFoundException("Can not join tournament not exist"));

		if (Tour.getCapacity() >= Tournament.MAX_CAPACITY && role.equals("ROLE_USER"))
			throw new UserIsAlreadyJoinedException("Capacity of tournament complete");
		if (Instant.now().isAfter(Tour.getInscriptionEventFinalTime()))
			throw new InvalidData("time of inscription finished");
		if (tournamentUsersRepository.existsByTournamentIdAndUserEmail(id, email))
			throw new UserIsAlreadyJoinedException("User already joined");

		TournamentUsers newParticipant = new TournamentUsers();

		newParticipant.setTournament(Tour);
		newParticipant.setUserEmail(email);
		newParticipant.setRole(role);

		if (role.equals("ROLE_USER"))
			Tour.setCapacity(Tour.getCapacity() + 1);

		tournamentUsersRepository.save(newParticipant);
	}

	@Transactional 
	public void	petitionLeave(String email, TournamentDto data)
	{
		if (data.id() == null)
			throw new InvalidData("Tournament Null id");
		Tournament tour = tournamentRepository.findById(data.id()).orElseThrow(() -> new TournamentNotFoundException("Tournament not found"));

		if (Instant.now().isAfter(tour.getInitEventTime()))
			throw new TournamentAlreadyStartedException("Tournamet just started");

		TournamentUsers participant = tournamentUsersRepository
			.findByTournamentIdAndUserEmail(data.id(), email)
			.orElseThrow(() -> new TournamentNotFoundException("User not Found"));

		if (participant.getRole().equals("ROLE_USER"))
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
			throw new InvalidData("Tournametn id not exist");
		List<String> usuarios = tournamentUsersRepository.findByTournamentId(id)
			.stream()
			.filter(tu -> "ROLE_USER".equals(tu.getRole()))
			.map(TournamentUsers::getUserEmail)
			.toList();
		if(usuarios.isEmpty())
			throw new EmptyTournament("Tournament is empty");
		return usuarios;
	}

	public void deleteTournament(Long id)
	{
		Tournament Tour = tournamentRepository.findById(id).orElseThrow(() -> new TournamentNotFoundException("Tournament not found"));
		tournamentRepository.delete(Tour);
	}

	public List<TournamentDto>	getAllTournamenets()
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
}
