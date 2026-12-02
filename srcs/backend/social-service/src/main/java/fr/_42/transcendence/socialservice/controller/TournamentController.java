package fr._42.transcendence.socialservice.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;

import java.util.List;
import java.security.Principal;
import java.util.Map;

import fr._42.transcendence.socialservice.dto.*;
import fr._42.transcendence.socialservice.service.*;
import fr._42.transcendence.socialservice.entity.Tournament;
import lombok.AllArgsConstructor;

/**
 * TournamentController
 */
@RestController
@RequestMapping("/tournaments")
@AllArgsConstructor
public class TournamentController
{
	private final tournamentService tournamentService;

//======================== POST ENDPOINTS ===========================

	@PostMapping("/create")
	public ResponseEntity<?>	CreateTournament(Principal principal, @RequestBody TournamentDto data)
	{
		TournamentDto createdTournament = tournamentService.tournamentInit(data);
		tournamentService.petitionJoin(principal.getName(), createdTournament.id());
		return ResponseEntity.ok().body(createdTournament);
	}

	@PostMapping("/join")
	public ResponseEntity<?>	JoinTournament(Principal principal, @RequestBody TournamentDto data)
	{
		tournamentService.petitionJoin(principal.getName(), data.id());
		return ResponseEntity.ok().body("Join");
	}

//======================== PUT ENDPOINTS =============================
	@PutMapping("/change-config")
	public ResponseEntity<?>	changeDataTournament(@RequestBody TournamentDto data)
	{
		tournamentService.changeDataTournament(data);
		return ResponseEntity.ok().body(tournamentService.getTournament(data.id()));
	}


//===================== GET ENDPOINTS ===============================
	@GetMapping("/list")
	public ResponseEntity<?>	allTournaments()
	{
		List<TournamentDto> tournamentList = tournamentService.getAllTournaments();
		return ResponseEntity.ok().body(tournamentList);
	}

	@GetMapping("/get")
	public ResponseEntity<?>	getTournamentDto(@RequestParam Long id)
	{
		TournamentDto datos = tournamentService.getTournament(id);
		return ResponseEntity.ok().body(datos);
	}

	@GetMapping("/user-list")
	public ResponseEntity<?>	getUsersOfTournaments(@RequestParam Long id)
	{
		List<String>	users = tournamentService.getlistusers(id);
		return ResponseEntity.ok().body(users);
	}

	@GetMapping("/get-mine")
	public ResponseEntity<?>	getTournamentJoined(Principal principal)
	{
		String	name = principal.getName();
		List<TournamentDto>	myTournaments = tournamentService.getMyTournament(name);

		return ResponseEntity.ok().body(myTournaments);
	}

//========================= DELETE ENDPOINTS ========================

	@DeleteMapping("/leave")
	public ResponseEntity<?>	leaveTournament(Principal principal, @RequestBody TournamentDto data)
	{
		tournamentService.petitionLeave(principal.getName(), data);
		return ResponseEntity.ok().body("leave");
	}

	@DeleteMapping("/delete")
	public ResponseEntity<?>	tournamentDelete(@RequestParam Long id)
	{
		tournamentService.deleteTournament(id);
		return ResponseEntity.ok().body("Tournament deleted");
	}
}
