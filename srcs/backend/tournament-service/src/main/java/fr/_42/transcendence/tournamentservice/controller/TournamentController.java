package fr._42.transcendence.tournamentservice.controller;

import java.security.Principal;
import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fr._42.transcendence.tournamentservice.dto.InscriptionRequest;
import fr._42.transcendence.tournamentservice.dto.TournamentDto;
import fr._42.transcendence.tournamentservice.dto.UpdateTournamentRequest;
import fr._42.transcendence.tournamentservice.service.TournamentService;
import lombok.AllArgsConstructor;


/**
 * REST controller for tournament inscriptions.
 * Exposed by nginx under /social/inscription/.
 *
 */
@RestController
@RequestMapping("/tournament/inscription")
@AllArgsConstructor
public class TournamentController
{
	private final TournamentService tournamentService;

//======================== POST ENDPOINTS ===========================

	@PostMapping("/admin/create")
	public ResponseEntity<?>	createTournament(@Valid @RequestBody InscriptionRequest data)
	{
		TournamentDto createdTournament = tournamentService.tournamentInit(data);
		return ResponseEntity.ok().body(createdTournament);
	}

	@PostMapping("/{id}/join")
	public ResponseEntity<?>	joinTournament(Principal principal,@PathVariable Long id)
	{
		Long userId = Long.parseLong(principal.getName());
		tournamentService.petitionJoin(userId, id);
		return ResponseEntity.ok().body("Join");
	}

//======================== PUT ENDPOINTS =============================
	@PutMapping("/admin/{id}/change-config")
	public ResponseEntity<?>	changeDataTournament(@PathVariable Long id, @Valid @RequestBody UpdateTournamentRequest data)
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

	@GetMapping("/closed-list")
	public ResponseEntity<?>	inscriptionEnd()
	{
		List<TournamentDto>	endedlist = tournamentService.getInscriptionTimeEnd();
		return ResponseEntity.ok().body(endedlist);
	}

	@GetMapping("/{id}/get")
	public ResponseEntity<?>	getTournamentDto(@PathVariable Long id)
	{
		TournamentDto datos = tournamentService.getTournament(id);
		return ResponseEntity.ok().body(datos);
	}

	@GetMapping("/{id}/user-list")
	public ResponseEntity<?>	getUsersOfTournaments(@PathVariable Long id)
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

	@DeleteMapping("/{id}/leave")
	public ResponseEntity<?>	leaveTournament(Principal principal, @PathVariable Long id)
	{
		Long userId = Long.parseLong(principal.getName());
		tournamentService.petitionLeave(userId, id);
		return ResponseEntity.ok().body("leave");
	}

	@DeleteMapping("/admin/{id}/delete")
	public ResponseEntity<?>	tournamentDelete(@PathVariable Long id)
	{
		tournamentService.deleteTournament(id);
		return ResponseEntity.ok().body("Tournament deleted");
	}
}
