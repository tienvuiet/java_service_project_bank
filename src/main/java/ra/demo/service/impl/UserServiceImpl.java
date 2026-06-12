package ra.demo.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import ra.demo.model.dto.request.UserDTO;
import ra.demo.model.dto.request.UserLogin;
import ra.demo.model.dto.response.JWTResponse;
import ra.demo.model.dto.response.UserResponse;
import ra.demo.model.entity.RefreshToken;
import ra.demo.model.entity.Role;
import ra.demo.model.entity.Users;
import ra.demo.repository.RoleRepository;
import ra.demo.repository.UserRepository;
import ra.demo.security.jwt.JWTProvider;
import ra.demo.security.principal.CustomUserDetails;
import ra.demo.service.RefreshTokenService;
import ra.demo.service.UserService;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JWTProvider jwtProvider;
    private final RefreshTokenService refreshTokenService;
    private final RoleRepository roleRepository;

    @Override
    public Users registerUser(UserDTO userDTO) {
        if (userRepository.findUsersByUsername(userDTO.getUsername()).isPresent()) {
            throw new IllegalStateException("Username da ton tai");
        }
        if (userRepository.findByEmail(userDTO.getEmail()).isPresent()) {
            throw new IllegalStateException("Email da ton tai");
        }
        if (userRepository.findByPhoneNumber(userDTO.getPhoneNumber()).isPresent()) {
            throw new IllegalStateException("So dien thoai da ton tai");
        }

        Role customerRole = roleRepository.findByName("CUSTOMER")
                .orElseGet(() -> roleRepository.save(Role.builder()
                        .name("CUSTOMER")
                        .description("Khach hang")
                        .build()));

        Users users = Users.builder()
                .username(userDTO.getUsername())
                .password(passwordEncoder.encode(userDTO.getPassword()))
                .phoneNumber(userDTO.getPhoneNumber())
                .email(userDTO.getEmail())
                .isActive(true)
                .isKyc(false)
                .createdAt(LocalDateTime.now())
                .roles(List.of(customerRole))
                .build();
        return userRepository.save(users);
    }

    @Override
    public JWTResponse login(UserLogin userLogin) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(userLogin.getUsername(), userLogin.getPassword())
            );
            CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
            String token = jwtProvider.generateToken(userDetails.getUsername());
            RefreshToken refreshToken = refreshTokenService.createRefreshToken(userDetails.getUsername());
            return JWTResponse.builder()
                    .username(userDetails.getUsername())
                    .email(userDetails.getEmail())
                    .phoneNumber(userDetails.getPhoneNumber())
                    .active(userDetails.getActive())
                    .kyc(userDetails.getKyc())
                    .authorities(userDetails.getAuthorities())
                    .token(token)
                    .refreshToken(refreshToken.getToken())
                    .build();
        } catch (AuthenticationException e) {
            throw new RuntimeException("Sai username hoac password", e);
        }
    }

    @Override
    public List<UserResponse> getUsers() {
        return userRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    private UserResponse toResponse(Users user) {
        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .phoneNumber(user.getPhoneNumber())
                .email(user.getEmail())
                .active(user.getIsActive())
                .kyc(user.getIsKyc())
                .createdAt(user.getCreatedAt())
                .roles(user.getRoles() == null ? List.of() : user.getRoles().stream().map(Role::getName).toList())
                .build();
    }
}
