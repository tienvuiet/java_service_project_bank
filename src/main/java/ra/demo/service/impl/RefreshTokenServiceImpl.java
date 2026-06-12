package ra.demo.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;
import ra.demo.model.dto.request.RefreshTokenRequest;
import ra.demo.model.dto.response.JWTResponse;
import ra.demo.model.entity.RefreshToken;
import ra.demo.model.entity.Users;
import ra.demo.repository.RefreshTokenRepository;
import ra.demo.repository.UserRepository;
import ra.demo.security.jwt.JWTProvider;
import ra.demo.security.principal.CustomUserDetails;
import ra.demo.service.RefreshTokenService;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
public class RefreshTokenServiceImpl implements RefreshTokenService {
    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;
    private final JWTProvider jwtProvider;
    private final UserDetailsService userDetailsService;

    @Value("${jwt-refresh-expired}")
    private Long jwtRefreshExpired;

    @Override
    public RefreshToken createRefreshToken(String username) {
        Users user = userRepository.findUsersByUsername(username)
                .orElseThrow(() -> new RuntimeException("Khong ton tai user: " + username));

        RefreshToken refreshToken = RefreshToken.builder()
                .user(user)
                .token(java.util.UUID.randomUUID().toString())
                .expiryDate(LocalDateTime.now().plus(jwtRefreshExpired, ChronoUnit.MILLIS))
                .revoked(false)
                .createdAt(LocalDateTime.now())
                .build();
        return refreshTokenRepository.save(refreshToken);
    }

    @Override
    public RefreshToken verifyExpiration(RefreshToken token) {
        if (token.getExpiryDate().isBefore(LocalDateTime.now())) {
            token.setRevoked(true);
            refreshTokenRepository.save(token);
            throw new RuntimeException("Refresh token da het han");
        }
        if (Boolean.TRUE.equals(token.getRevoked())) {
            throw new RuntimeException("Refresh token da bi thu hoi");
        }
        return token;
    }

    @Override
    public JWTResponse refreshToken(RefreshTokenRequest req) {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(req.getRefreshToken())
                .orElseThrow(() -> new RuntimeException("Token khong ton tai"));

        verifyExpiration(refreshToken);

        String username = refreshToken.getUser().getUsername();
        String newAccessToken = jwtProvider.generateToken(username);
        CustomUserDetails userDetails = (CustomUserDetails) userDetailsService.loadUserByUsername(username);

        return JWTResponse.builder()
                .username(userDetails.getUsername())
                .email(userDetails.getEmail())
                .phoneNumber(userDetails.getPhoneNumber())
                .active(userDetails.getActive())
                .kyc(userDetails.getKyc())
                .authorities(userDetails.getAuthorities())
                .token(newAccessToken)
                .refreshToken(refreshToken.getToken())
                .build();
    }
}
