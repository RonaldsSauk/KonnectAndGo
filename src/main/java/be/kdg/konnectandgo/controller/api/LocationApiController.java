package be.kdg.konnectandgo.controller.api;

import be.kdg.konnectandgo.controller.api.dto.LiveLocationSessionDto;
import be.kdg.konnectandgo.controller.api.dto.MessageDto;
import be.kdg.konnectandgo.controller.api.dto.SendLocationRequest;
import be.kdg.konnectandgo.controller.api.dto.StartLiveLocationRequest;
import be.kdg.konnectandgo.controller.api.dto.UpdateLiveLocationRequest;
import be.kdg.konnectandgo.service.LocationService;
import be.kdg.konnectandgo.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class LocationApiController {

    private final LocationService locationService;
    private final UserService userService;

    public LocationApiController(LocationService locationService, UserService userService) {
        this.locationService = locationService;
        this.userService = userService;
    }

    @PostMapping("/api/location/send")
    public ResponseEntity<MessageDto> sendStatic(@RequestBody @Valid SendLocationRequest request,
                                                 @AuthenticationPrincipal OidcUser oidcUser) {
        var user = userService.getUserByEmail(oidcUser.getEmail());
        if (user.isEmpty()) return ResponseEntity.status(401).build();

        return locationService
                .sendStaticLocation(user.get().getUserId(), request.chatId(), request.latitude(), request.longitude())
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(403).build());
    }

    @PostMapping("/api/live/start")
    public ResponseEntity<LiveLocationSessionDto> startLive(@RequestBody @Valid StartLiveLocationRequest request,
                                                            @AuthenticationPrincipal OidcUser oidcUser) {
        var user = userService.getUserByEmail(oidcUser.getEmail());
        if (user.isEmpty()) return ResponseEntity.status(401).build();

        return locationService
                .startLiveLocation(user.get().getUserId(), request.chatId(), request.duration())
                .map(dto -> ResponseEntity.status(201).body(dto))
                .orElseGet(() -> ResponseEntity.status(403).build());
    }

    @PostMapping("/api/live/update")
    public ResponseEntity<Void> updateLive(@RequestBody @Valid UpdateLiveLocationRequest request,
                                           @AuthenticationPrincipal OidcUser oidcUser) {
        var user = userService.getUserByEmail(oidcUser.getEmail());
        if (user.isEmpty()) return ResponseEntity.status(401).build();

        boolean ok = locationService.updateLiveLocation(user.get().getUserId(), request.sessionId(),
                request.latitude(), request.longitude());
        return ok ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    @PostMapping("/api/live/stop/{sessionId}")
    public ResponseEntity<Void> stopLive(@PathVariable Long sessionId,
                                         @AuthenticationPrincipal OidcUser oidcUser) {
        var user = userService.getUserByEmail(oidcUser.getEmail());
        if (user.isEmpty()) return ResponseEntity.status(401).build();

        boolean ok = locationService.stopLiveLocation(user.get().getUserId(), sessionId);
        return ok ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    @GetMapping("/api/live/active/{chatId}")
    public ResponseEntity<List<LiveLocationSessionDto>> activeSessions(@PathVariable Long chatId) {
        return ResponseEntity.ok(locationService.getActiveSessions(chatId));
    }
}
