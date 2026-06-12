package ra.demo.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import ra.demo.exception.InsufficientBalanceException;
import ra.demo.model.dto.request.TransferRequest;
import ra.demo.model.dto.response.TransactionStatementResponse;
import ra.demo.model.dto.response.TransferResponse;
import ra.demo.model.entity.Account;
import ra.demo.model.entity.Transaction;
import ra.demo.repository.AccountRepository;
import ra.demo.repository.TransactionRepository;
import ra.demo.security.principal.CustomUserDetails;
import ra.demo.service.TransactionService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {
    private static final String INTERNAL = "INTERNAL";
    private static final String INTERBANK = "INTERBANK";

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    @Override
    public TransferResponse transfer(TransferRequest request) {
        String transferType = resolveTransferType(request);
        Account sourceAccount;
        Account targetAccount = null;

        if (INTERNAL.equals(transferType)) {
            Account unlockedTarget = resolveInternalTarget(request);
            Map<Long, Account> lockedAccounts = lockAccountsForUpdate(List.of(request.getSourceAccountId(), unlockedTarget.getId()));
            sourceAccount = requireLockedAccount(lockedAccounts, request.getSourceAccountId(), "Khong tim thay tai khoan nguon");
            targetAccount = requireLockedAccount(lockedAccounts, unlockedTarget.getId(), "Khong tim thay tai khoan dich");
        } else {
            sourceAccount = getAccountForUpdate(request.getSourceAccountId(), "Khong tim thay tai khoan nguon");
        }

        validateSourceAccount(sourceAccount);
        validateCustomerOwnsSourceAccount(sourceAccount);
        validateCustomerTransactionPin(sourceAccount, request.getTransactionPin());
        validateAvailableBalance(sourceAccount, request.getAmount());

        String targetAccountNumber;
        String targetBankCode = null;
        String status;

        if (INTERNAL.equals(transferType)) {
            validateTargetAccount(sourceAccount, targetAccount);
            targetAccountNumber = targetAccount.getAccountNumber();
            debit(sourceAccount, request.getAmount());
            credit(targetAccount, request.getAmount());
            status = "SUCCESS";
        } else {
            if (!StringUtils.hasText(request.getTargetAccountNumber()) || !StringUtils.hasText(request.getTargetBankCode())) {
                throw new IllegalArgumentException("Chuyen lien ngan hang can targetAccountNumber va targetBankCode");
            }
            targetAccountNumber = request.getTargetAccountNumber();
            targetBankCode = request.getTargetBankCode().toUpperCase();
            hold(sourceAccount, request.getAmount());
            status = "PENDING";
        }

        Transaction transaction = Transaction.builder()
                .transactionCode("TXN-" + UUID.randomUUID())
                .amount(request.getAmount())
                .description(request.getDescription())
                .transferType(transferType)
                .targetBankCode(targetBankCode)
                .targetAccountNumber(targetAccountNumber)
                .status(status)
                .createdAt(LocalDateTime.now())
                .fromAccount(sourceAccount)
                .toAccount(targetAccount)
                .build();

        accountRepository.save(sourceAccount);
        if (targetAccount != null) {
            accountRepository.save(targetAccount);
        }
        return toResponse(transactionRepository.save(transaction));
    }

    @Override
    public Page<TransactionStatementResponse> getStatement(
            Long accountId,
            Long userId,
            String status,
            String transferType,
            LocalDateTime fromDate,
            LocalDateTime toDate,
            Pageable pageable
    ) {
        Long effectiveAccountId = accountId;
        if (effectiveAccountId != null) {
            Account account = getAccount(effectiveAccountId, "Khong tim thay tai khoan");
            validateCanViewStatement(account);
        } else if (userId != null) {
            validateCanViewUserStatement(userId);
        } else {
            CustomUserDetails currentUser = getCurrentUser();
            validateCanViewUserStatement(currentUser.getId());
            userId = currentUser.getId();
        }

        Long effectiveUserId = userId;
        Specification<Transaction> spec = Specification.where((root, query, cb) -> cb.conjunction());

        if (effectiveAccountId != null) {
            spec = spec.and((root, query, cb) -> cb.or(
                    cb.equal(root.get("fromAccount").get("id"), effectiveAccountId),
                    cb.equal(root.get("toAccount").get("id"), effectiveAccountId)
            ));
        } else {
            spec = spec.and((root, query, cb) -> cb.or(
                    cb.equal(root.get("fromAccount").get("user").get("id"), effectiveUserId),
                    cb.equal(root.get("toAccount").get("user").get("id"), effectiveUserId)
            ));
        }
        if (StringUtils.hasText(status)) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("status"), status.toUpperCase()));
        }
        if (StringUtils.hasText(transferType)) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("transferType"), transferType.toUpperCase()));
        }
        if (fromDate != null) {
            spec = spec.and((root, query, cb) -> cb.greaterThanOrEqualTo(root.get("createdAt"), fromDate));
        }
        if (toDate != null) {
            spec = spec.and((root, query, cb) -> cb.lessThanOrEqualTo(root.get("createdAt"), toDate));
        }

        Long directionAccountId = effectiveAccountId;
        return transactionRepository.findAll(spec, pageable)
                .map(transaction -> toStatementResponse(transaction, directionAccountId));
    }

    private String resolveTransferType(TransferRequest request) {
        if (StringUtils.hasText(request.getTransferType())) {
            String transferType = request.getTransferType().toUpperCase();
            if (!INTERNAL.equals(transferType) && !INTERBANK.equals(transferType)) {
                throw new IllegalArgumentException("transferType chi chap nhan INTERNAL hoac INTERBANK");
            }
            return transferType;
        }
        return request.getTargetAccountId() != null ? INTERNAL : INTERBANK;
    }

    private Account resolveInternalTarget(TransferRequest request) {
        if (request.getTargetAccountId() != null) {
            return getAccount(request.getTargetAccountId(), "Khong tim thay tai khoan dich");
        }
        if (StringUtils.hasText(request.getTargetAccountNumber())) {
            return accountRepository.findByAccountNumber(request.getTargetAccountNumber())
                    .orElseThrow(() -> new IllegalArgumentException("Khong tim thay tai khoan dich"));
        }
        throw new IllegalArgumentException("Chuyen noi bo can targetAccountId hoac targetAccountNumber");
    }

    private Account getAccount(Long id, String message) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(message));
    }

    private Account getAccountForUpdate(Long id, String message) {
        return accountRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new IllegalArgumentException(message));
    }

    private Map<Long, Account> lockAccountsForUpdate(Collection<Long> accountIds) {
        return accountRepository.findAllByIdInForUpdate(accountIds).stream()
                .collect(Collectors.toMap(Account::getId, Function.identity()));
    }

    private Account requireLockedAccount(Map<Long, Account> lockedAccounts, Long accountId, String message) {
        Account account = lockedAccounts.get(accountId);
        if (account == null) {
            throw new IllegalArgumentException(message);
        }
        return account;
    }

    private void validateSourceAccount(Account account) {
        if (!Boolean.TRUE.equals(account.getActive())) {
            throw new IllegalStateException("Tai khoan nguon dang bi khoa");
        }
    }

    private void validateTargetAccount(Account sourceAccount, Account targetAccount) {
        if (!Boolean.TRUE.equals(targetAccount.getActive())) {
            throw new IllegalStateException("Tai khoan dich dang bi khoa");
        }
        if (sourceAccount.getId().equals(targetAccount.getId())) {
            throw new IllegalArgumentException("Khong the chuyen tien cho chinh tai khoan nguon");
        }
    }

    private void validateCustomerOwnsSourceAccount(Account sourceAccount) {
        CustomUserDetails userDetails = getCurrentUser();

        if (isCustomerOnly() && !sourceAccount.getUser().getId().equals(userDetails.getId())) {
            throw new IllegalStateException("Khong duoc chuyen tien tu tai khoan cua user khac");
        }
    }

    private void validateCustomerTransactionPin(Account sourceAccount, String transactionPin) {
        if (!isCustomerOnly()) {
            return;
        }
        if (!StringUtils.hasText(transactionPin)) {
            throw new IllegalArgumentException("PIN giao dich khong duoc de trong");
        }
        if (sourceAccount.getUser() == null) {
            throw new IllegalStateException("Tai khoan nguon chua gan user so huu");
        }
        String encodedPin = sourceAccount.getUser().getTransactionPin();
        if (!StringUtils.hasText(encodedPin)) {
            throw new IllegalStateException("User so huu tai khoan nguon chua thiet lap PIN giao dich");
        }
        if (!passwordEncoder.matches(transactionPin, encodedPin)) {
            throw new IllegalArgumentException("PIN giao dich khong dung");
        }
    }

    private void validateCanViewStatement(Account account) {
        if (isCustomerOnly() && !account.getUser().getId().equals(getCurrentUser().getId())) {
            throw new IllegalStateException("Khong duoc xem sao ke tai khoan cua user khac");
        }
    }

    private void validateCanViewUserStatement(Long userId) {
        if (isCustomerOnly() && !getCurrentUser().getId().equals(userId)) {
            throw new IllegalStateException("Khong duoc xem sao ke cua user khac");
        }
    }

    private CustomUserDetails getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof CustomUserDetails userDetails)) {
            throw new IllegalStateException("Tai khoan chua duoc xac thuc");
        }
        return userDetails;
    }

    private boolean isCustomerOnly() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        boolean isCustomer = authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_CUSTOMER".equals(authority.getAuthority()));
        boolean isAdminOrStaff = authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority())
                        || "ROLE_STAFF".equals(authority.getAuthority()));
        return isCustomer && !isAdminOrStaff;
    }

    private void validateAvailableBalance(Account account, BigDecimal amount) {
        BigDecimal balance = account.getBalance() != null ? account.getBalance() : BigDecimal.ZERO;
        BigDecimal holdAmount = account.getHoldAmount() != null ? account.getHoldAmount() : BigDecimal.ZERO;
        BigDecimal availableBalance = balance.subtract(holdAmount);
        if (availableBalance.compareTo(amount) < 0) {
            throw new InsufficientBalanceException("So du kha dung khong du");
        }
    }
    //trừ tiền khỏi tài khoản.
    private void debit(Account account, BigDecimal amount) {
        BigDecimal balance = account.getBalance() != null ? account.getBalance() : BigDecimal.ZERO;
        account.setBalance(balance.subtract(amount));
        account.setUpdatedAt(LocalDateTime.now());
    }
    //cộng tiền vào tài khoản.
    private void credit(Account account, BigDecimal amount) {
        BigDecimal balance = account.getBalance() != null ? account.getBalance() : BigDecimal.ZERO;
        account.setBalance(balance.add(amount));
        account.setUpdatedAt(LocalDateTime.now());
    }
    // cong vao holdAmount
    private void hold(Account account, BigDecimal amount) {
        BigDecimal holdAmount = account.getHoldAmount() != null ? account.getHoldAmount() : BigDecimal.ZERO;
        account.setHoldAmount(holdAmount.add(amount));
        account.setUpdatedAt(LocalDateTime.now());
    }

    private TransferResponse toResponse(Transaction transaction) {
        return TransferResponse.builder()
                .transactionId(transaction.getId())
                .transactionCode(transaction.getTransactionCode())
                .transferType(transaction.getTransferType())
                .sourceAccountNumber(transaction.getFromAccount().getAccountNumber())
                .targetAccountNumber(transaction.getTargetAccountNumber())
                .targetBankCode(transaction.getTargetBankCode())
                .amount(transaction.getAmount())
                .description(transaction.getDescription())
                .status(transaction.getStatus())
                .createdAt(transaction.getCreatedAt())
                .build();
    }

    private TransactionStatementResponse toStatementResponse(Transaction transaction, Long accountId) {
        return TransactionStatementResponse.builder()
                .transactionId(transaction.getId())
                .transactionCode(transaction.getTransactionCode())
                .direction(resolveDirection(transaction, accountId))
                .transferType(transaction.getTransferType())
                .sourceAccountNumber(transaction.getFromAccount() != null ? transaction.getFromAccount().getAccountNumber() : null)
                .targetAccountNumber(transaction.getTargetAccountNumber())
                .targetBankCode(transaction.getTargetBankCode())
                .amount(transaction.getAmount())
                .description(transaction.getDescription())
                .status(transaction.getStatus())
                .createdAt(transaction.getCreatedAt())
                .build();
    }

    private String resolveDirection(Transaction transaction, Long accountId) {
        if (accountId == null) {
            return "RELATED";
        }
        if (transaction.getFromAccount() != null && accountId.equals(transaction.getFromAccount().getId())) {
            return "DEBIT";
        }
        if (transaction.getToAccount() != null && accountId.equals(transaction.getToAccount().getId())) {
            return "CREDIT";
        }
        return "RELATED";
    }
//    DEBIT  = tiền ra khỏi tài khoản đang xem
//CREDIT = tiền vào tài khoản đang xem
//RELATED = có liên quan nhưng không xét theo một account cụ thể
}
