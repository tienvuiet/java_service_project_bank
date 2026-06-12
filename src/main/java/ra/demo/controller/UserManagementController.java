package ra.demo.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ra.demo.model.dto.request.AdminChangePasswordRequest;
import ra.demo.model.dto.request.AdminUserCreateRequest;
import ra.demo.model.dto.request.AdminUserUpdateRequest;
import ra.demo.model.dto.request.ResetUserPinRequest;
import ra.demo.model.dto.response.ApiDataResponse;
import ra.demo.model.dto.response.UserResponse;
import ra.demo.service.AdminUserManagementService;
import ra.demo.service.UserPasswordService;
import ra.demo.service.UserPinService;

import java.util.Set;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserManagementController {
    private static final Set<String> ALLOWED_USER_SORT_FIELDS = Set.of(
            "id",
            "username",
            "phoneNumber",
            "email",
            "active",
            "kyc",
            "createdAt"
    );

    private final AdminUserManagementService userManagementService;
    private final UserPinService userPinService;
    private final UserPasswordService userPasswordService;

    @GetMapping
    public ResponseEntity<ApiDataResponse<Page<UserResponse>>> getUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction
    ) {
        Sort sort = Sort.by(Sort.Direction.fromString(direction), resolveSortField(sortBy));
        return ResponseEntity.ok(new ApiDataResponse<>(
                true,
                "Lay danh sach nguoi dung thanh cong",
                userManagementService.getUsers(PageRequest.of(page, size, sort)),
                null,
                HttpStatus.OK
        ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiDataResponse<UserResponse>> getUser(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiDataResponse<>(
                true,
                "Lay thong tin nguoi dung thanh cong",
                userManagementService.getUser(id),
                null,
                HttpStatus.OK
        ));
    }

    @PostMapping
    public ResponseEntity<ApiDataResponse<UserResponse>> createUser(@Valid @RequestBody AdminUserCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiDataResponse<>(
                true,
                "Tao nguoi dung thanh cong",
                userManagementService.createUser(request),
                null,
                HttpStatus.CREATED
        ));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiDataResponse<UserResponse>> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody AdminUserUpdateRequest request
    ) {
        return ResponseEntity.ok(new ApiDataResponse<>(
                true,
                "Cap nhat nguoi dung thanh cong",
                userManagementService.updateUser(id, request),
                null,
                HttpStatus.OK
        ));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiDataResponse<UserResponse>> deactivateUser(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiDataResponse<>(
                true,
                "Khoa nguoi dung thanh cong",
                userManagementService.deactivateUser(id),
                null,
                HttpStatus.OK
        ));
    }

    @PutMapping("/{id}/pin/reset")
    public ResponseEntity<ApiDataResponse<String>> resetUserPin(
            @PathVariable Long id,
            @Valid @RequestBody ResetUserPinRequest request
    ) {
        userPinService.resetUserPin(id, request);
        return ResponseEntity.ok(new ApiDataResponse<>(
                true,
                "Reset PIN nguoi dung thanh cong",
                "PIN giao dich da duoc cap nhat",
                null,
                HttpStatus.OK
        ));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}/password")
    public ResponseEntity<ApiDataResponse<String>> changeUserPassword(
            @PathVariable Long id,
            @Valid @RequestBody AdminChangePasswordRequest request
    ) {
        userPasswordService.changeUserPasswordByAdmin(id, request);
        return ResponseEntity.ok(new ApiDataResponse<>(
                true,
                "Admin doi mat khau nguoi dung thanh cong",
                "Mat khau nguoi dung da duoc cap nhat",
                null,
                HttpStatus.OK
        ));
    }

    private String resolveSortField(String sortBy) {
        if (!ALLOWED_USER_SORT_FIELDS.contains(sortBy)) {
            throw new IllegalArgumentException("sortBy chi chap nhan: " + ALLOWED_USER_SORT_FIELDS);
        }
        return switch (sortBy) {
            case "active" -> "isActive";
            case "kyc" -> "isKyc";
            default -> sortBy;
        };
    }
}
