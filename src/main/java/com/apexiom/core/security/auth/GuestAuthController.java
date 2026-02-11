package com.apexiom.core.security.auth;

import com.apexiom.modules.guest.entity.Guest;
import com.apexiom.modules.guest.service.GuestService;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Guest Authentication", description = "Guest Google authentication")
public class GuestAuthController {

    private final GoogleTokenVerifierService googleTokenVerifierService;
    private final GuestService guestService;

    @Operation(summary = "Authenticate guest with Google ID token (no JWT issued)")
    @PostMapping("/guest/google")
    public ResponseEntity<GuestAuthResponse> authenticateGuestWithGoogle(@RequestBody GuestIdTokenRequest request) {
        GoogleIdToken.Payload payload = googleTokenVerifierService.verifyIdToken(request.getIdToken());
        String sub = payload.getSubject();
        String email = payload.getEmail();
        boolean emailVerified = Boolean.TRUE.equals(payload.getEmailVerified());
        String name = (String) payload.get("name");
        String picture = (String) payload.get("picture");

        Guest guest = guestService.upsertFromGoogle("GOOGLE", sub, email, name, picture, emailVerified);

        GuestAuthResponse resp = new GuestAuthResponse();
        resp.setGuestId(guest.getId());
        resp.setEmail(guest.getEmail());
        resp.setName(guest.getName());
        resp.setPictureUrl(guest.getPictureUrl());
        resp.setEmailVerified(Boolean.TRUE.equals(guest.getEmailVerified()));
        return ResponseEntity.ok(resp);
    }

    @Data
    public static class GuestIdTokenRequest {
        private String idToken;
    }

    @Data
    public static class GuestAuthResponse {
        private long guestId;
        private String email;
        private String name;
        private String pictureUrl;
        private boolean emailVerified;
    }
}


