package fr._42.transcendence.tournamentservice.config;

import fr._42.transcendence.tournamentservice.service.TournamentPointsService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Clock;

@Component
public class TournamentDrawScheduler {

    private final TournamentPointsService tournamentPointsService;
    private final Clock clock;

    public TournamentDrawScheduler(
            TournamentPointsService tournamentPointsService,
            Clock clock
    ) {
        this.tournamentPointsService = tournamentPointsService;
        this.clock = clock;
    }

    // Comprueba periódicamente si algún torneo ya puede sortearse.
    @Scheduled(fixedDelayString = "${tournament.draw.check-interval-ms:60000}")
    public void drawReadyTournaments() {
        tournamentPointsService.drawReadyTournaments(clock.instant());
    }
}
