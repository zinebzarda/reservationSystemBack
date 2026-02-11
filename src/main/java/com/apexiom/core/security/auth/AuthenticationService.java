package com.apexiom.core.security.auth;

import com.apexiom.core.security.config.JwtService;
import com.apexiom.core.security.token.Token;
import com.apexiom.core.security.token.TokenRepository;
import com.apexiom.core.security.token.TokenType;
import com.apexiom.modules.restaurant.entity.Restaurant;
import com.apexiom.modules.restaurant.repository.RestaurantRepository;
import com.apexiom.modules.user.entity.User;
import com.apexiom.modules.user.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.SecureRandom;

@Service
@RequiredArgsConstructor
public class AuthenticationService {

  private final UserRepository userRepository;
  private final RestaurantRepository restaurantRepository;
  private final TokenRepository tokenRepository;
  private final PasswordEncoder passwordEncoder;
  private final JwtService jwtService;
  private final AuthenticationManager authenticationManager;

  // ================= REGISTER =================
  public AuthenticationResponse register(RegisterRequest request, MultipartFile logo) throws IOException {

    // ===== LOGO =====
    String logoUrl = null;
    if (logo != null && !logo.isEmpty()) {
      String fileName = System.currentTimeMillis() + "_" + logo.getOriginalFilename();
      Path path = Paths.get("uploads/" + fileName);
      Files.createDirectories(path.getParent());
      Files.write(path, logo.getBytes());
      logoUrl = path.toString();
    }

    // ===== USER =====
    User user = User.builder()
            .name(request.getName())
            .email(request.getEmail())
            .phone(request.getPhone())
            .address(request.getAddress())
            .website(request.getWebsite())
            .logoUrl(logoUrl)
            .password(passwordEncoder.encode(request.getPassword()))
            .build();

    user = userRepository.save(user);

    // ===== RESTAURANT (ID RANDOM 8 DIGITS) =====
    Restaurant restaurant = Restaurant.builder()
            .id(generateRandom8DigitsId()) // 🔥 ID عشوائي
            .name(request.getRestaurantName())
            .address(request.getRestaurantAddress())
            .type(request.getRestaurantType())
            .owner(user)
            .build();

    restaurant = restaurantRepository.save(restaurant);

    // relation back
    user.setRestaurant(restaurant);

    // ===== TOKENS =====
    String jwtToken = jwtService.generateToken(user);
    String refreshToken = jwtService.generateRefreshToken(user);
    saveUserToken(user, jwtToken);

    // ===== RESPONSE =====
    return AuthenticationResponse.builder()
            .accessToken(jwtToken)
            .refreshToken(refreshToken)
            .user(
                    AuthenticationResponse.UserInfo.builder()
                            .id(user.getId())
                            .name(user.getName())
                            .email(user.getEmail())
                            .phone(user.getPhone())
                            .address(user.getAddress())
                            .website(user.getWebsite())
                            .logoUrl(user.getLogoUrl())
                            .restaurant(
                                    AuthenticationResponse.RestaurantInfo.builder()
                                            .id(restaurant.getId())
                                            .name(restaurant.getName())
                                            .address(restaurant.getAddress())
                                            .type(restaurant.getType())
                                            .build()
                            )
                            .build()
            )
            .build();
  }

  // ================= AUTHENTICATE =================
  public AuthenticationResponse authenticate(AuthenticationRequest request) {

    authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(
                    request.getEmail(),
                    request.getPassword()
            )
    );

    User user = userRepository.findByEmail(request.getEmail())
            .orElseThrow();

    String jwtToken = jwtService.generateToken(user);
    String refreshToken = jwtService.generateRefreshToken(user);

    revokeAllUserTokens(user);
    saveUserToken(user, jwtToken);

    AuthenticationResponse.UserInfo userInfo =
            AuthenticationResponse.UserInfo.builder()
                    .id(user.getId())
                    .name(user.getName())
                    .email(user.getEmail())
                    .phone(user.getPhone())
                    .address(user.getAddress())
                    .website(user.getWebsite())
                    .logoUrl(user.getLogoUrl())
                    .build();

    if (user.getRestaurant() != null) {
      Restaurant restaurant = user.getRestaurant();
      userInfo.setRestaurant(
              AuthenticationResponse.RestaurantInfo.builder()
                      .id(restaurant.getId())
                      .name(restaurant.getName())
                      .address(restaurant.getAddress())
                      .type(restaurant.getType())
                      .build()
      );
    }

    return AuthenticationResponse.builder()
            .accessToken(jwtToken)
            .refreshToken(refreshToken)
            .user(userInfo)
            .build();
  }

  // ================= TOKEN =================
  private void saveUserToken(User user, String jwtToken) {
    Token token = Token.builder()
            .user(user)
            .token(jwtToken)
            .tokenType(TokenType.BEARER)
            .expired(false)
            .revoked(false)
            .build();

    tokenRepository.save(token);
  }

  private void revokeAllUserTokens(User user) {
    var validTokens = tokenRepository.findAllValidTokenByUser(user.getId());
    if (validTokens.isEmpty()) return;

    validTokens.forEach(t -> {
      t.setExpired(true);
      t.setRevoked(true);
    });

    tokenRepository.saveAll(validTokens);
  }

  // ================= REFRESH TOKEN =================
  public void refreshToken(HttpServletRequest request, HttpServletResponse response) throws IOException {

    String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
    if (authHeader == null || !authHeader.startsWith("Bearer ")) return;

    String refreshToken = authHeader.substring(7);
    String email = jwtService.extractUsername(refreshToken);

    if (email != null) {
      User user = userRepository.findByEmail(email).orElseThrow();

      if (jwtService.isTokenValid(refreshToken, user)) {
        String accessToken = jwtService.generateToken(user);
        revokeAllUserTokens(user);
        saveUserToken(user, accessToken);

        AuthenticationResponse authResponse =
                AuthenticationResponse.builder()
                        .accessToken(accessToken)
                        .refreshToken(refreshToken)
                        .build();

        new ObjectMapper().writeValue(response.getOutputStream(), authResponse);
      }
    }
  }

  // ================= RANDOM ID (8 DIGITS) =================
  private Long generateRandom8DigitsId() {
    SecureRandom random = new SecureRandom();
    return 10_000_000L + random.nextInt(90_000_000);
  }
}
