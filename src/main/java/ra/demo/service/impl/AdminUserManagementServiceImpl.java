package ra.demo.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import ra.demo.model.dto.request.AdminUserCreateRequest;
import ra.demo.model.dto.request.AdminUserUpdateRequest;
import ra.demo.model.dto.response.UserResponse;
import ra.demo.model.entity.Role;
import ra.demo.model.entity.Status;
import ra.demo.model.entity.Users;
import ra.demo.repository.KycProfileRepository;
import ra.demo.repository.RoleRepository;
import ra.demo.repository.UserRepository;
import ra.demo.service.AdminUserManagementService;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminUserManagementServiceImpl implements AdminUserManagementService {
    private static final List<String> DEFAULT_ROLES = List.of("CUSTOMER");

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final KycProfileRepository kycProfileRepository;

    @Override
    public Page<UserResponse> getUsers(Pageable pageable) {
        return userRepository.findUserResponses(pageable);
    }

    @Override
    public UserResponse getUser(Long id) {
        return userRepository.findUserResponseById(id)
                .orElseThrow(() -> new IllegalArgumentException("Khong tim thay user id: " + id));
    }

    @Transactional
    @Override
    public UserResponse createUser(AdminUserCreateRequest request) {
        validateUniqueUsername(request.getUsername(), null);
        validateUniqueEmail(request.getEmail(), null);
        validateUniquePhone(request.getPhoneNumber(), null);

        Users user = Users.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .email(request.getEmail())
                .phoneNumber(request.getPhoneNumber())
                .isActive(request.getActive() != null ? request.getActive() : true)
                .isKyc(request.getKyc() != null ? request.getKyc() : false)
                .createdAt(LocalDateTime.now())
                .roles(resolveRoles(request.getRoles()))
                .build();
        return toResponse(userRepository.save(user));
    }

    @Transactional
    @Override
    public UserResponse updateUser(Long id, AdminUserUpdateRequest request) {
        Users user = findUser(id);

        if (StringUtils.hasText(request.getPassword())) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }
        if (StringUtils.hasText(request.getEmail())) {
            validateUniqueEmail(request.getEmail(), id);
            user.setEmail(request.getEmail());
        }
        if (StringUtils.hasText(request.getPhoneNumber())) {
            validateUniquePhone(request.getPhoneNumber(), id);
            user.setPhoneNumber(request.getPhoneNumber());
        }
        if (request.getActive() != null) {
            user.setIsActive(request.getActive());
        }
        if (request.getKyc() != null) {
            user.setIsKyc(request.getKyc());
            kycProfileRepository.findByUserId(id).ifPresent(profile -> {
                profile.setStatus(Boolean.TRUE.equals(request.getKyc()) ? Status.CONFIRM : Status.REJECT);
                profile.setVerifiedAt(LocalDateTime.now());
                kycProfileRepository.save(profile);
            });
        }
        if (request.getRoles() != null && !request.getRoles().isEmpty()) {
            user.setRoles(resolveRoles(request.getRoles()));
        }

        return toResponse(userRepository.save(user));
    }

    @Transactional
    @Override
    public UserResponse deactivateUser(Long id) {
        Users user = findUser(id);
        user.setIsActive(false);
        return toResponse(userRepository.save(user));
    }

    private Users findUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Khong tim thay user id: " + id));
    }

    private List<Role> resolveRoles(List<String> roleNames) {
        List<String> names = roleNames == null || roleNames.isEmpty() ? DEFAULT_ROLES : roleNames;
        return names.stream()
                .map(String::trim)
                .filter(StringUtils::hasText)
                .map(String::toUpperCase)
                .map(name -> roleRepository.findByName(name)
                        .orElseGet(() -> roleRepository.save(Role.builder()
                                .name(name)
                                .description(name)
                                .build())))
                .toList();
    }

    private void validateUniqueUsername(String username, Long currentUserId) {
        userRepository.findUsersByUsername(username)
                .filter(user -> !user.getId().equals(currentUserId))
                .ifPresent(user -> {
                    throw new IllegalStateException("Username da ton tai");
                });
    }

    private void validateUniqueEmail(String email, Long currentUserId) {
        userRepository.findByEmail(email)
                .filter(user -> !user.getId().equals(currentUserId))
                .ifPresent(user -> {
                    throw new IllegalStateException("Email da ton tai");
                });
    }

    private void validateUniquePhone(String phoneNumber, Long currentUserId) {
        userRepository.findByPhoneNumber(phoneNumber)
                .filter(user -> !user.getId().equals(currentUserId))
                .ifPresent(user -> {
                    throw new IllegalStateException("So dien thoai da ton tai");
                });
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
