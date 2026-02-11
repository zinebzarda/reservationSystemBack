package com.apexiom.core.security.auth;

import com.apexiom.modules.guest.entity.Guest;
import com.apexiom.modules.guest.service.GuestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.view.RedirectView;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

@Controller
@RequestMapping("/api/auth/guest/google")
@RequiredArgsConstructor
@Tag(name = "Guest Google OAuth2", description = "Authorization-code flow for guest login")
public class GuestOAuthController {

    private final GoogleOAuthService googleOAuthService;
    private final GuestService guestService;

    @Value("${spring.security.oauth2.client.provider.google.authorization-uri}")
    private String authorizationUri;

    @Value("${spring.security.oauth2.client.registration.google.client-id}")
    private String clientId;

    @Value("${spring.security.oauth2.client.registration.google.redirect-uri}")
    private String redirectUri;

    @Value("${spring.security.oauth2.client.registration.google.scope}")
    private String scope;

    @Operation(summary = "Start Google OAuth2 login (redirect to Google)")
    @GetMapping("/authorize")
    public RedirectView authorize() throws UnsupportedEncodingException {
        String url = authorizationUri +
                "?client_id=" + url(clientId) +
                "&redirect_uri=" + url(redirectUri) +
                "&response_type=code" +
                "&scope=" + url(scope.replace(",", " ")) +
                "&access_type=offline" +
                "&prompt=consent";
        return new RedirectView(url);
    }

    @Operation(summary = "Handle Google OAuth2 callback (exchange code, upsert guest)")
    @GetMapping("/callback")
    public ResponseEntity<GuestOAuthCallbackResponse> callback(@RequestParam("code") String code) {
        GoogleOAuthService.TokenResponse tokens = googleOAuthService.exchangeCodeForTokens(code);
        Map<String, Object> info = googleOAuthService.fetchUserInfo(tokens.getAccess_token());

        String sub = (String) info.get("sub");
        String email = (String) info.get("email");
        boolean emailVerified = Boolean.TRUE.equals(info.get("email_verified"));
        String name = (String) info.get("name");
        String picture = (String) info.get("picture");

        Guest guest = guestService.upsertFromGoogle("GOOGLE", sub, email, name, picture, emailVerified);

        GuestOAuthCallbackResponse resp = new GuestOAuthCallbackResponse();
        resp.setGuestId(guest.getId());
        resp.setEmail(guest.getEmail());
        resp.setName(guest.getName());
        resp.setPictureUrl(guest.getPictureUrl());
        resp.setEmailVerified(Boolean.TRUE.equals(guest.getEmailVerified()));
        resp.setIdToken(tokens.getId_token());
        resp.setAccessToken(tokens.getAccess_token());
        return ResponseEntity.ok(resp);
    }

    private static String url(String v) throws UnsupportedEncodingException {
        return URLEncoder.encode(v, StandardCharsets.UTF_8.name());
    }

    public static class GuestOAuthCallbackResponse {
        private long guestId;
        private String email;
        private String name;
        private String pictureUrl;
        private boolean emailVerified;
        private String idToken;
        private String accessToken;

        public long getGuestId() { return guestId; }
        public void setGuestId(long guestId) { this.guestId = guestId; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getPictureUrl() { return pictureUrl; }
        public void setPictureUrl(String pictureUrl) { this.pictureUrl = pictureUrl; }
        public boolean isEmailVerified() { return emailVerified; }
        public void setEmailVerified(boolean emailVerified) { this.emailVerified = emailVerified; }
        public String getIdToken() { return idToken; }
        public void setIdToken(String idToken) { this.idToken = idToken; }
        public String getAccessToken() { return accessToken; }
        public void setAccessToken(String accessToken) { this.accessToken = accessToken; }
    }
}


