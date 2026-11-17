package fr._42.transcendence.socialservice.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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

//======================== POST EDNPOINTS ===========================

	@PostMapping("/create")
	public ResponseEntity<?>	CreateTournament(Principal principal, @RequestBody TournamentDto data)
	{
		try 
		{
			TournamentDto createdTournament = tournamentService.tournamentInit(data);
			tournamentService.petitionJoin(principal.getName(), createdTournament.id());
			return ResponseEntity.ok().body(createdTournament);
		}
		catch(Exception e)
		{
			return  ResponseEntity.badRequest().body(e.getMessage());
		}
	}

	@PostMapping("/Join")
	public ResponseEntity<?>	JoinTournament(Principal principal, @RequestBody TournamentDto data)
	{
		try
		{
			tournamentService.petitionJoin(principal.getName(), data.id());
			return ResponseEntity.ok().body("Join");
		}
		catch(Exception e)
		{
			return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
		}
	}

//===================== GET ENDPOINTS ===============================

	@GetMapping("/get")
	public ResponseEntity<?>	getTournametDto(@RequestParam Long id)
	{
		try
		{
			TournamentDto datos = tournamentService.getTournament(id);

			return ResponseEntity.ok().body(datos);
		}
		catch(Exception e)
		{
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Tournament not found");
		}
	}

	@GetMapping("/User-list")
	public ResponseEntity<?>	getUsersOfTournaments(@RequestParam Long id)
	{
		try
		{
			List<String>	users = tournamentService.getlistusers(id);
			return ResponseEntity.ok().body(users);
		}
		catch(Exception e)
		{
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
		}
	
	}

//========================= DELETE ENDPOINTS ========================

	@DeleteMapping("/leave")
	public ResponseEntity<?>	leaveTournament(Principal principal, @RequestBody TournamentDto data)
	{
		try
		{
			tournamentService.petitionLeave(principal.getName(), data);
			return ResponseEntity.ok().body("leave");
			
		} catch (IllegalArgumentException e) {
			return ResponseEntity.badRequest().body(e.getMessage());
		}catch (java.util.NoSuchElementException e) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Tournament not found");
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
		}
	}

	@DeleteMapping("/delete")
	public ResponseEntity<?>	tournamentDelete(Principal principal, @RequestParam Long id)
	{
		try
		{
			tournamentService.deleteTournament(id);
			return ResponseEntity.ok().body("Tournament delete");
		}
		catch(Exception e)
		{
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Tournament not found");
		}
	}
}
