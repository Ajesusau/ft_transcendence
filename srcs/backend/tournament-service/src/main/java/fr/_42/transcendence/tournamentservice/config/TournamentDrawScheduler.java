package fr._42.transcendence.tournamentservice.config;

import fr._42.transcendence.tournamentservice.domain.Tournament;
import fr._42.transcendence.tournamentservice.repository.TournamentRepository;
import fr._42.transcendence.tournamentservice.service.TournamentDrawService;
import fr._42.transcendence.tournamentservice.service.TournamentPointsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.util.Random;

@Component
public class TournamentDrawScheduler {

    private static final Logger log = LoggerFactory.getLogger(TournamentDrawScheduler.class);

    private final TournamentRepository tournamentRepository;
    private final TournamentPointsService tournamentPointsService;
    private final Clock clock;

    public TournamentDrawScheduler(
            TournamentRepository tournamentRepository,
            TournamentPointsService tournamentPointsService,
            Clock clock
    ) {
        this.tournamentRepository = tournamentRepository;
        this.tournamentPointsService = tournamentPointsService;
        this.clock = clock;
    }

    // Comprueba periódicamente si algún torneo ya puede sortearse.
    @Scheduled(fixedDelayString = "${tournament.draw.check-interval-ms:60000}")
    public void drawReadyTournaments() {
        for (Tournament tournament : tournamentRepository.findAll()) {
            try {
                TournamentDrawService.DrawOutcome outcome = tournamentPointsService.drawAndInitialize(
                        tournament.id(),
                        clock.instant(),
                        new Random()
                );
                if (outcome == TournamentDrawService.DrawOutcome.GENERATED) {
                    log.info("Sorteo generado para el torneo {}", tournament.id());
                }
            } catch (RuntimeException e) {
                log.error("Error al sortear el torneo {}", tournament.id(), e);
            }
        }
    }
}
