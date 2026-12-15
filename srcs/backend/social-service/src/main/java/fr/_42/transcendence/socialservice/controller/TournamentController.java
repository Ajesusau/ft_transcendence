package fr._42.transcendence.socialservice.controller;

import java.security.Principal;
import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import fr._42.transcendence.socialservice.dto.InscriptionDto;
import fr._42.transcendence.socialservice.dto.TournamentDto;
import fr._42.transcendence.socialservice.dto.UpdateTournamentRequest;
import fr._42.transcendence.socialservice.service.TournamentService;
import lombok.AllArgsConstructor;

/**
 * TournamentController
 */
@RestController
@RequestMapping("/inscription")
@AllArgsConstructor
public class TournamentController
{
	private final TournamentService tournamentService;

//======================== POST ENDPOINTS ===========================

	@PostMapping("/create")
	public ResponseEntity<?>	createTournament(@Valid @RequestBody InscriptionDto data)
	{
		TournamentDto createdTournament = tournamentService.tournamentInit(data);
		return ResponseEntity.ok().body(createdTournament);
	}

	@PostMapping("/join")
	public ResponseEntity<?>	joinTournament(Principal principal,@RequestParam long id)
	{
		Long userId = Long.parseLong(principal.getName());
		tournamentService.petitionJoin(userId, id);
		return ResponseEntity.ok().body("Join");
	}

//======================== PUT ENDPOINTS =============================
	@PutMapping("/change-config")
	public ResponseEntity<?>	changeDataTournament(@RequestParam long id, @Valid @RequestBody UpdateTournamentRequest data)
	{
		tournamentService.changeDataTournament(id, data);
		return ResponseEntity.ok().body(tournamentService.getTournament(id));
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
		List<Long>	users = tournamentService.getlistusers(id);
		return ResponseEntity.ok().body(users);
	}

	@GetMapping("/get-mine")
	public ResponseEntity<?>	getTournamentJoined(Principal principal)
	{
		Long userId = Long.parseLong(principal.getName());
		List<TournamentDto>	myTournaments = tournamentService.getMyTournament(userId);

		return ResponseEntity.ok().body(myTournaments);
	}

//========================= DELETE ENDPOINTS ========================

	@DeleteMapping("/leave")
	public ResponseEntity<?>	leaveTournament(Principal principal, @RequestParam Long id)
	{
		Long userId = Long.parseLong(principal.getName());
		tournamentService.petitionLeave(userId, id);
		return ResponseEntity.ok().body("leave");
	}

	@DeleteMapping("/delete")
	public ResponseEntity<?>	tournamentDelete(@RequestParam Long id)
	{
		tournamentService.deleteTournament(id);
		return ResponseEntity.ok().body("Tournament deleted");
	}
}
