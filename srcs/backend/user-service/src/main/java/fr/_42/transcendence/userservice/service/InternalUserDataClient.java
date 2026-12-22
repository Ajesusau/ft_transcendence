package fr._42.transcendence.userservice.service;

import fr._42.transcendence.userservice.config.JwtUtils;
import fr._42.transcendence.userservice.dto.SocialUserDataExportResponse;
import fr._42.transcendence.userservice.dto.TournamentUserDataExportResponse;
import fr._42.transcendence.userservice.exception.InternalServiceUnavailableException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;

@Service
public class InternalUserDataClient {

    private final RestClient restClient;
    private final JwtUtils jwtUtils;
    private final String socialServiceUrl;
    private final String tournamentServiceUrl;

    public InternalUserDataClient(
            JwtUtils jwtUtils,
            @Value("${app.services.social-url:http://social-service:8080}") String socialServiceUrl,
            @Value("${app.services.tournament-url:http://tournament-service:8080}") String tournamentServiceUrl) {
        this.restClient = RestClient.create();
        this.jwtUtils = jwtUtils;
        this.socialServiceUrl = socialServiceUrl;
        this.tournamentServiceUrl = tournamentServiceUrl;
    }

    public SocialUserDataExportResponse exportSocialData(Long userId) {
        try {
            SocialUserDataExportResponse response = restClient.get()
                    .uri(socialServiceUrl + "/internal/users/{userId}/export", userId)
                    .header("Authorization", "Bearer " + jwtUtils.generateInternalToken())
                    .retrieve()
                    .body(SocialUserDataExportResponse.class);
            if (response == null) {
                return new SocialUserDataExportResponse(List.of(), List.of());
            }
            return response;
        } catch (RestClientException ex) {
            throw new InternalServiceUnavailableException("No se pudieron obtener los datos sociales del usuario");
        }
    }

    public TournamentUserDataExportResponse exportTournamentData(Long userId) {
        try {
            TournamentUserDataExportResponse response = restClient.get()
                    .uri(tournamentServiceUrl + "/internal/users/{userId}/export", userId)
                    .header("Authorization", "Bearer " + jwtUtils.generateInternalToken())
                    .retrieve()
                    .body(TournamentUserDataExportResponse.class);
            if (response == null) {
                return new TournamentUserDataExportResponse(List.of(), List.of());
            }
            return response;
        } catch (RestClientException ex) {
            throw new InternalServiceUnavailableException("No se pudieron obtener los datos de torneos del usuario");
        }
    }

    public void deleteSocialData(Long userId) {
        try {
            restClient.delete()
                    .uri(socialServiceUrl + "/internal/users/{userId}", userId)
                    .header("Authorization", "Bearer " + jwtUtils.generateInternalToken())
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException ex) {
            throw new InternalServiceUnavailableException("No se pudieron eliminar los datos sociales del usuario");
        }
    }

    public void deleteTournamentData(Long userId) {
        try {
            restClient.delete()
                    .uri(tournamentServiceUrl + "/internal/users/{userId}", userId)
                    .header("Authorization", "Bearer " + jwtUtils.generateInternalToken())
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException ex) {
            throw new InternalServiceUnavailableException("No se pudieron eliminar los datos de torneos del usuario");
        }
    }
}
