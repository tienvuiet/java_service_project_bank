package ra.demo.service.impl;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.multipart.MultipartFile;
import ra.demo.model.dto.request.AccountOpeningRequest;
import ra.demo.model.dto.response.AccountOpeningResponse;
import ra.demo.model.entity.KycProfile;
import ra.demo.model.entity.Role;
import ra.demo.model.entity.Status;
import ra.demo.model.entity.Users;
import ra.demo.repository.KycProfileRepository;
import ra.demo.repository.RoleRepository;
import ra.demo.repository.UserRepository;
import ra.demo.service.AccountOpeningService;
import ra.demo.service.FileStorageService;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AccountOpeningServiceImpl implements AccountOpeningService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final KycProfileRepository kycProfileRepository;
    private final FileStorageService fileStorageService;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    @Override
    public AccountOpeningResponse openAccount(AccountOpeningRequest request, MultipartFile idCardFrontFile) {
        if (userRepository.findUsersByUsername(request.getUsername()).isPresent()) {
            throw new IllegalStateException("Username da ton tai");
        }
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new IllegalStateException("Email da ton tai");
        }
        if (userRepository.findByPhoneNumber(request.getPhoneNumber()).isPresent()) {
            throw new IllegalStateException("So dien thoai da ton tai");
        }
        if (kycProfileRepository.findByIdNumber(request.getIdNumber()).isPresent()) {
            throw new IllegalStateException("So CCCD/Passport da ton tai");
        }

        Role customerRole = roleRepository.findByName("CUSTOMER")
                .orElseGet(() -> roleRepository.save(Role.builder()
                        .name("CUSTOMER")
                        .description("Khach hang")
                        .build()));

        Users user = Users.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .transactionPin(request.getTransactionPin() != null ? passwordEncoder.encode(request.getTransactionPin()) : null)
                .phoneNumber(request.getPhoneNumber())
                .email(request.getEmail())
                .isActive(false)
                .isKyc(false)
                .createdAt(LocalDateTime.now())
                .roles(List.of(customerRole))
                .build();
        user = userRepository.save(user);

        String fileUrl = fileStorageService.storeKycImage(idCardFrontFile, user.getUsername());

        KycProfile profile = KycProfile.builder()
                .idNumber(request.getIdNumber())
                .fullName(request.getFullName())
                .dob(request.getDob())
                .sex(request.getSex())
                .address(request.getAddress())
                .idCardFrontUrl(fileUrl)
                .status(Status.PENDING)
                .createdAt(LocalDateTime.now())
                .user(user)
                .build();
        profile = kycProfileRepository.save(profile);

        return AccountOpeningResponse.builder()
                .userId(user.getId())
                .kycProfileId(profile.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
                .idCardFrontUrl(profile.getIdCardFrontUrl())
                .status(profile.getStatus())
                .build();
    }
}
