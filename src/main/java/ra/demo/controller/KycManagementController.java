package ra.demo.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ra.demo.model.dto.response.ApiDataResponse;
import ra.demo.model.dto.response.KycProfileResponse;
import ra.demo.service.KycManagementService;

@RestController
@RequestMapping("/api/v1/kyc")
@RequiredArgsConstructor
public class KycManagementController {
    private final KycManagementService kycManagementService;

    @GetMapping
    public ResponseEntity<ApiDataResponse<Page<KycProfileResponse>>> getKycProfiles(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction
    ) {
        Sort sort = Sort.by(Sort.Direction.fromString(direction), sortBy);
        return ResponseEntity.ok(new ApiDataResponse<>(
                true,
                "Lay danh sach ho so KYC thanh cong",
                kycManagementService.getKycProfiles(PageRequest.of(page, size, sort)),
                null,
                HttpStatus.OK
        ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiDataResponse<KycProfileResponse>> getKycProfile(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiDataResponse<>(
                true,
                "Lay ho so KYC thanh cong",
                kycManagementService.getKycProfile(id),
                null,
                HttpStatus.OK
        ));
    }

    @PatchMapping("/{id}/confirm")
    public ResponseEntity<ApiDataResponse<KycProfileResponse>> confirmKyc(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiDataResponse<>(
                true,
                "Duyet ho so KYC thanh cong",
                kycManagementService.confirmKyc(id),
                null,
                HttpStatus.OK
        ));
    }

    @PatchMapping("/{id}/reject")
    public ResponseEntity<ApiDataResponse<KycProfileResponse>> rejectKyc(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiDataResponse<>(
                true,
                "Tu choi ho so KYC thanh cong",
                kycManagementService.rejectKyc(id),
                null,
                HttpStatus.OK
        ));
    }
}
