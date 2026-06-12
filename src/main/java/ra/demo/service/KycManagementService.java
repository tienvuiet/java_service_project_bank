package ra.demo.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ra.demo.model.dto.response.KycProfileResponse;

public interface KycManagementService {
    Page<KycProfileResponse> getKycProfiles(Pageable pageable);
    KycProfileResponse getKycProfile(Long id);
    KycProfileResponse confirmKyc(Long id);
    KycProfileResponse rejectKyc(Long id);
}
