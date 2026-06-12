package ra.demo.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import ra.demo.model.dto.request.AccountCreateRequest;
import ra.demo.model.dto.request.AccountUpdateRequest;
import ra.demo.model.dto.response.AccountBalanceResponse;
import ra.demo.model.dto.response.AccountResponse;
import ra.demo.model.entity.Account;
import ra.demo.model.entity.Users;
import ra.demo.repository.AccountRepository;
import ra.demo.repository.UserRepository;
import ra.demo.security.principal.CustomUserDetails;
import ra.demo.service.AccountManagementService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class AccountManagementServiceImpl implements AccountManagementService {
    private final AccountRepository accountRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public Page<AccountResponse> getAccounts(Pageable pageable) {
        return accountRepository.findAll(pageable).map(this::toResponse);
    }

    @Override
    public AccountResponse getAccount(Long id) {
        return toResponse(findAccount(id));
    }

    @Transactional
    @Override
    public AccountResponse createAccount(AccountCreateRequest request) {
        Users user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("Khong tim thay user id: " + request.getUserId()));
        if (!Boolean.TRUE.equals(user.getIsActive())) {
            throw new IllegalStateException("User dang bi khoa, khong the tao tai khoan ngan hang");
        }
        if (!Boolean.TRUE.equals(user.getIsKyc())) {
            throw new IllegalStateException("User chua xac thuc eKYC, khong the tao tai khoan ngan hang");
        }

        String accountNumber = StringUtils.hasText(request.getAccountNumber())
                ? request.getAccountNumber()
                : generateAccountNumber();
        accountRepository.findByAccountNumber(accountNumber).ifPresent(account -> {
            throw new IllegalStateException("So tai khoan da ton tai");
        });
        if (StringUtils.hasText(request.getTransactionPin())) {
            user.setTransactionPin(passwordEncoder.encode(request.getTransactionPin()));
            userRepository.save(user);
        }

        Account account = Account.builder()
                .accountNumber(accountNumber)
                .balance(request.getBalance() != null ? request.getBalance() : BigDecimal.ZERO)
                .accountType(StringUtils.hasText(request.getAccountType()) ? request.getAccountType().toUpperCase() : "PAYMENT")
                .holdAmount(request.getHoldAmount() != null ? request.getHoldAmount() : BigDecimal.ZERO)
                .currency(StringUtils.hasText(request.getCurrency()) ? request.getCurrency().toUpperCase() : "VND")
                .active(request.getActive() != null ? request.getActive() : true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .user(user)
                .build();
        return toResponse(accountRepository.save(account));
    }

    @Transactional
    @Override
    public AccountResponse updateAccount(Long id, AccountUpdateRequest request) {
        Account account = findAccount(id);

        if (request.getBalance() != null) {
            account.setBalance(request.getBalance());
        }
        if (StringUtils.hasText(request.getAccountType())) {
            account.setAccountType(request.getAccountType().toUpperCase());
        }
        if (request.getHoldAmount() != null) {
            account.setHoldAmount(request.getHoldAmount());
        }
        if (StringUtils.hasText(request.getCurrency())) {
            account.setCurrency(request.getCurrency().toUpperCase());
        }
        if (StringUtils.hasText(request.getTransactionPin())) {
            Users user = account.getUser();
            user.setTransactionPin(passwordEncoder.encode(request.getTransactionPin()));
            userRepository.save(user);
        }
        if (request.getActive() != null) {
            account.setActive(request.getActive());
        }
        account.setUpdatedAt(LocalDateTime.now());

        return toResponse(accountRepository.save(account));
    }

    @Override
    public AccountBalanceResponse getBalance(Long userId, String accountNumber) {
        validateBalanceInquiryPermission(userId);
        Account account = accountRepository.findByAccountNumberAndUserId(accountNumber, userId)
                .orElseThrow(() -> new IllegalArgumentException("Khong tim thay tai khoan theo userId va accountNumber"));
        return toBalanceResponse(account);
    }

    @Transactional
    @Override
    public AccountResponse deactivateAccount(Long id) {
        Account account = findAccount(id);
        account.setActive(false);
        account.setUpdatedAt(LocalDateTime.now());
        return toResponse(accountRepository.save(account));
    }

    private Account findAccount(Long id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Khong tim thay account id: " + id));
    }

    private String generateAccountNumber() {
        String accountNumber;
        do {
            accountNumber = "9704" + ThreadLocalRandom.current().nextLong(1000000000L, 9999999999L);
        } while (accountRepository.findByAccountNumber(accountNumber).isPresent());
        return accountNumber;
    }

    private AccountResponse toResponse(Account account) {
        Users user = account.getUser();
        return AccountResponse.builder()
                .id(account.getId())
                .accountNumber(account.getAccountNumber())
                .balance(account.getBalance())
                .accountType(account.getAccountType())
                .holdAmount(account.getHoldAmount())
                .currency(account.getCurrency())
                .active(account.getActive())
                .createdAt(account.getCreatedAt())
                .updatedAt(account.getUpdatedAt())
                .userId(user != null ? user.getId() : null)
                .username(user != null ? user.getUsername() : null)
                .build();
    }

    private AccountBalanceResponse toBalanceResponse(Account account) {
        BigDecimal actualBalance = account.getBalance() != null ? account.getBalance() : BigDecimal.ZERO;
        BigDecimal holdAmount = account.getHoldAmount() != null ? account.getHoldAmount() : BigDecimal.ZERO;
        BigDecimal availableBalance = actualBalance.subtract(holdAmount);

        return AccountBalanceResponse.builder()
                .accountNumber(account.getAccountNumber())
                .accountType(StringUtils.hasText(account.getAccountType()) ? account.getAccountType() : "PAYMENT")
                .currency(StringUtils.hasText(account.getCurrency()) ? account.getCurrency() : "VND")
                .actualBalance(actualBalance)
                .availableBalance(availableBalance)
                .holdAmount(holdAmount)
                .lastUpdated(account.getUpdatedAt() != null ? account.getUpdatedAt() : account.getCreatedAt())
                .status(Boolean.TRUE.equals(account.getActive()) ? "ACTIVE" : "INACTIVE")
                .build();
    }

    private void validateBalanceInquiryPermission(Long userId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof CustomUserDetails userDetails)) {
            throw new IllegalStateException("Tai khoan chua duoc xac thuc");
        }

        boolean isCustomer = authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_CUSTOMER".equals(authority.getAuthority()));
        boolean isAdminOrStaff = authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority())
                        || "ROLE_STAFF".equals(authority.getAuthority()));

        if (isCustomer && !isAdminOrStaff && !userDetails.getId().equals(userId)) {
            throw new IllegalStateException("Khong duoc van tin tai khoan cua user khac");
        }
    }
}
