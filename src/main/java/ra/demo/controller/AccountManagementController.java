package ra.demo.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ra.demo.model.dto.request.AccountCreateRequest;
import ra.demo.model.dto.request.AccountUpdateRequest;
import ra.demo.model.dto.response.AccountBalanceResponse;
import ra.demo.model.dto.response.AccountResponse;
import ra.demo.model.dto.response.ApiDataResponse;
import ra.demo.service.AccountManagementService;

@RestController
@RequestMapping("/api/v1/accounts")
@RequiredArgsConstructor
public class AccountManagementController {
    private final AccountManagementService accountManagementService;

    @GetMapping
    public ResponseEntity<ApiDataResponse<Page<AccountResponse>>> getAccounts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction
    ) {
        Sort sort = Sort.by(Sort.Direction.fromString(direction), sortBy);
        return ResponseEntity.ok(new ApiDataResponse<>(
                true,
                "Lay danh sach tai khoan thanh cong",
                accountManagementService.getAccounts(PageRequest.of(page, size, sort)),
                null,
                HttpStatus.OK
        ));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiDataResponse<AccountResponse>> getAccount(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiDataResponse<>(
                true,
                "Lay thong tin tai khoan thanh cong",
                accountManagementService.getAccount(id),
                null,
                HttpStatus.OK
        ));
    }

    @GetMapping("/balance")
    public ResponseEntity<ApiDataResponse<AccountBalanceResponse>> getBalance(
            @RequestParam Long userId,
            @RequestParam String accountNumber
    ) {
        return ResponseEntity.ok(new ApiDataResponse<>(
                true,
                "Van tin so du tai khoan thanh cong",
                accountManagementService.getBalance(userId, accountNumber),
                null,
                HttpStatus.OK
        ));
    }

    @PostMapping
    public ResponseEntity<ApiDataResponse<AccountResponse>> createAccount(@Valid @RequestBody AccountCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiDataResponse<>(
                true,
                "Tao tai khoan ngan hang thanh cong",
                accountManagementService.createAccount(request),
                null,
                HttpStatus.CREATED
        ));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiDataResponse<AccountResponse>> updateAccount(
            @PathVariable Long id,
            @Valid @RequestBody AccountUpdateRequest request
    ) {
        return ResponseEntity.ok(new ApiDataResponse<>(
                true,
                "Cap nhat tai khoan ngan hang thanh cong",
                accountManagementService.updateAccount(id, request),
                null,
                HttpStatus.OK
        ));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiDataResponse<AccountResponse>> deactivateAccount(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiDataResponse<>(
                true,
                "Khoa tai khoan ngan hang thanh cong",
                accountManagementService.deactivateAccount(id),
                null,
                HttpStatus.OK
        ));
    }
}
