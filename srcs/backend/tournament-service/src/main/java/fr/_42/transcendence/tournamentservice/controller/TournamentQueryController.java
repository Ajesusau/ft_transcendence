package fr._42.transcendence.tournamentservice.controller;

import fr._42.transcendence.tournamentservice.dto.TournamentApiDtos.TournamentBracketResponse;
import fr._42.transcendence.tournamentservice.dto.TournamentApiDtos.TournamentDetailsResponse;
import fr._42.transcendence.tournamentservice.dto.TournamentApiDtos.TournamentRankingResponse;
import fr._42.transcendence.tournamentservice.dto.TournamentApiDtos.TournamentStateResponse;
import fr._42.transcendence.tournamentservice.service.TournamentReadService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Objects;

@RestController
@RequestMapping("/tournament")
public class TournamentQueryController {

    private final TournamentReadService tournamentReadService;

    public TournamentQueryController(TournamentReadService tournamentReadService) {
        this.tournamentReadService = Objects.requireNonNull(tournamentReadService);
    }

    @GetMapping("/{id}")
    public TournamentDetailsResponse getDetails(@PathVariable("id") long tournamentId) {
        return tournamentReadService.getDetails(tournamentId);
    }

    @GetMapping("/{id}/state")
    public TournamentStateResponse getState(@PathVariable("id") long tournamentId) {
        return tournamentReadService.getState(tournamentId);
    }

    @GetMapping("/{id}/bracket")
    public TournamentBracketResponse getBracket(@PathVariable("id") long tournamentId) {
        return tournamentReadService.getBracket(tournamentId);
    }

    @GetMapping("/{id}/ranking")
    public TournamentRankingResponse getRanking(@PathVariable("id") long tournamentId) {
        return tournamentReadService.getRanking(tournamentId);
    }
}
