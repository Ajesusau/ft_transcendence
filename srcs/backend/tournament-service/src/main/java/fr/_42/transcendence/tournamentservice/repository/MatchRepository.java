package fr._42.transcendence.tournamentservice.repository;

import fr._42.transcendence.tournamentservice.domain.Match;

import java.util.List;
import java.util.Optional;

public interface MatchRepository {

    enum ResultAdvanceOutcome {
        RECORDED,
        MATCH_NOT_FOUND,
        ALREADY_PLAYED,
        NOT_READY_TO_PLAY,
        NEXT_MATCH_NOT_FOUND,
        NEXT_SLOT_OCCUPIED
    }

    List<Match> findByTournamentId(long tournamentId);

    List<Match> findByTournamentIdForUpdate(long tournamentId);

    boolean saveBracketIfAbsent(long tournamentId, List<Match> matches);

    Optional<Match> findById(long tournamentId, long matchId);

    boolean saveResultIfUnplayed(Match match);

    ResultAdvanceOutcome recordResultAndAdvance(Match matchWithScore);

    boolean existsByTournamentId(long tournamentId);
}
