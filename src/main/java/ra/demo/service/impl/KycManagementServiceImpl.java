package ra.demo.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ra.demo.model.dto.response.KycProfileResponse;
import ra.demo.model.entity.KycProfile;
import ra.demo.model.entity.Status;
import ra.demo.model.entity.Users;
import ra.demo.repository.KycProfileRepository;
import ra.demo.repository.UserRepository;
import ra.demo.service.KycManagementService;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class KycManagementServiceImpl implements KycManagementService {
    private final KycProfileRepository kycProfileRepository;
    private final UserRepository userRepository;

    @Override
    public Page<KycProfileResponse> getKycProfiles(Pageable pageable) {
        return kycProfileRepository.findAll(pageable).map(this::toResponse);
    }

    @Override
    public KycProfileResponse getKycProfile(Long id) {
        return toResponse(findKycProfile(id));
    }

    @Transactional
    @Override
    public KycProfileResponse confirmKyc(Long id) {
        KycProfile profile = findKycProfile(id);
        Users user = profile.getUser();
        profile.setStatus(Status.CONFIRM);
        profile.setVerifiedAt(LocalDateTime.now());
        user.setIsKyc(true);
        user.setIsActive(true);
        userRepository.save(user);
        return toResponse(kycProfileRepository.save(profile));
    }

    @Transactional
    @Override
    public KycProfileResponse rejectKyc(Long id) {
        KycProfile profile = findKycProfile(id);
        Users user = profile.getUser();
        profile.setStatus(Status.REJECT);
        profile.setVerifiedAt(LocalDateTime.now());
        user.setIsKyc(false);
        userRepository.save(user);
        return toResponse(kycProfileRepository.save(profile));
    }

    private KycProfile findKycProfile(Long id) {
        return kycProfileRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Khong tim thay ho so KYC id: " + id));
    }

    private KycProfileResponse toResponse(KycProfile profile) {
        Users user = profile.getUser();
        return KycProfileResponse.builder()
                .id(profile.getId())
                .idNumber(profile.getIdNumber())
                .fullName(profile.getFullName())
                .dob(profile.getDob())
                .sex(profile.getSex())
                .address(profile.getAddress())
                .idCardFrontUrl(profile.getIdCardFrontUrl())
                .status(profile.getStatus())
                .verifiedAt(profile.getVerifiedAt())
                .createdAt(profile.getCreatedAt())
                .userId(user != null ? user.getId() : null)
                .username(user != null ? user.getUsername() : null)
                .userKyc(user != null ? user.getIsKyc() : null)
                .build();
    }
}
