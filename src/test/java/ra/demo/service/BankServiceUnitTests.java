package ra.demo.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import ra.demo.exception.InsufficientBalanceException;
import ra.demo.model.dto.request.AdminChangePasswordRequest;
import ra.demo.model.dto.request.ChangePasswordRequest;
import ra.demo.model.dto.request.ChangePinRequest;
import ra.demo.model.dto.request.ForgotPasswordRequest;
import ra.demo.model.dto.request.TransferRequest;
import ra.demo.model.dto.response.AccountBalanceResponse;
import ra.demo.model.dto.response.TransferResponse;
import ra.demo.model.entity.Account;
import ra.demo.model.entity.Transaction;
import ra.demo.model.entity.Users;
import ra.demo.repository.AccountRepository;
import ra.demo.repository.TransactionRepository;
import ra.demo.repository.UserRepository;
import ra.demo.security.principal.CustomUserDetails;
import ra.demo.service.impl.AccountManagementServiceImpl;
import ra.demo.service.impl.TransactionServiceImpl;
import ra.demo.service.impl.UserPasswordServiceImpl;
import ra.demo.service.impl.UserPinServiceImpl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BankServiceUnitTests {
    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private UserRepository userRepository;

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void internalTransferDebitsSourceAndCreditsTarget() {
        Users owner = user(1L);
        owner.setTransactionPin(passwordEncoder.encode("123456"));
        Account source = account(10L, "97040001", owner, "1000000", "0");
        Account target = account(11L, "97040002", user(2L), "200000", "0");
        setCustomerAuthentication(1L);

        when(accountRepository.findById(11L)).thenReturn(Optional.of(target));
        when(accountRepository.findAllByIdInForUpdate(anyCollection())).thenReturn(List.of(source, target));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TransactionService service = new TransactionServiceImpl(accountRepository, transactionRepository, passwordEncoder);
        TransferResponse response = service.transfer(TransferRequest.builder()
                .sourceAccountId(10L)
                .targetAccountId(11L)
                .amount(new BigDecimal("300000"))
                .transferType("INTERNAL")
                .transactionPin("123456")
                .build());

        assertEquals("SUCCESS", response.getStatus());
        assertEquals(new BigDecimal("700000"), source.getBalance());
        assertEquals(new BigDecimal("500000"), target.getBalance());
    }

    @Test
    void interbankTransferHoldsAmountAndCreatesPendingTransaction() {
        Users owner = user(1L);
        owner.setTransactionPin(passwordEncoder.encode("123456"));
        Account source = account(10L, "97040001", owner, "1000000", "0");
        setCustomerAuthentication(1L);

        when(accountRepository.findByIdForUpdate(10L)).thenReturn(Optional.of(source));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TransactionService service = new TransactionServiceImpl(accountRepository, transactionRepository, passwordEncoder);
        TransferResponse response = service.transfer(TransferRequest.builder()
                .sourceAccountId(10L)
                .targetAccountNumber("123456789")
                .targetBankCode("VCB")
                .amount(new BigDecimal("250000"))
                .transferType("INTERBANK")
                .transactionPin("123456")
                .build());

        assertEquals("PENDING", response.getStatus());
        assertEquals(new BigDecimal("1000000"), source.getBalance());
        assertEquals(new BigDecimal("250000"), source.getHoldAmount());
    }

    @Test
    void transferThrowsConflictExceptionWhenAvailableBalanceIsNotEnough() {
        Users owner = user(1L);
        owner.setTransactionPin(passwordEncoder.encode("123456"));
        Account source = account(10L, "97040001", owner, "1000000", "900000");
        setCustomerAuthentication(1L);

        when(accountRepository.findByIdForUpdate(10L)).thenReturn(Optional.of(source));

        TransactionService service = new TransactionServiceImpl(accountRepository, transactionRepository, passwordEncoder);

        assertThrows(InsufficientBalanceException.class, () -> service.transfer(TransferRequest.builder()
                .sourceAccountId(10L)
                .targetAccountNumber("123456789")
                .targetBankCode("VCB")
                .amount(new BigDecimal("200000"))
                .transferType("INTERBANK")
                .transactionPin("123456")
                .build()));
    }

    @Test
    void transferRejectsInvalidSourceOwnerPin() {
        Users owner = user(1L);
        owner.setTransactionPin(passwordEncoder.encode("123456"));
        Account source = account(10L, "97040001", owner, "1000000", "0");
        setCustomerAuthentication(1L);

        when(accountRepository.findByIdForUpdate(10L)).thenReturn(Optional.of(source));

        TransactionService service = new TransactionServiceImpl(accountRepository, transactionRepository, passwordEncoder);

        assertThrows(IllegalArgumentException.class, () -> service.transfer(TransferRequest.builder()
                .sourceAccountId(10L)
                .targetAccountNumber("123456789")
                .targetBankCode("VCB")
                .amount(new BigDecimal("200000"))
                .transferType("INTERBANK")
                .transactionPin("000000")
                .build()));
    }

    @Test
    void adminTransferDoesNotRequireCustomerPin() {
        Users owner = user(1L);
        owner.setTransactionPin(passwordEncoder.encode("123456"));
        Account source = account(10L, "97040001", owner, "1000000", "0");
        Account target = account(11L, "97040002", user(2L), "200000", "0");
        setAdminAuthentication(99L);

        when(accountRepository.findById(11L)).thenReturn(Optional.of(target));
        when(accountRepository.findAllByIdInForUpdate(anyCollection())).thenReturn(List.of(source, target));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TransactionService service = new TransactionServiceImpl(accountRepository, transactionRepository, passwordEncoder);
        TransferResponse response = service.transfer(TransferRequest.builder()
                .sourceAccountId(10L)
                .targetAccountId(11L)
                .amount(new BigDecimal("300000"))
                .transferType("INTERNAL")
                .build());

        assertEquals("SUCCESS", response.getStatus());
        assertEquals(new BigDecimal("700000"), source.getBalance());
        assertEquals(new BigDecimal("500000"), target.getBalance());
    }

    @Test
    void getBalanceCalculatesAvailableBalanceFromHoldAmount() {
        Account account = account(10L, "97040001", user(1L), "1500000", "300000");
        account.setCurrency("VND");
        account.setAccountType("PAYMENT");
        setCustomerAuthentication(1L);

        when(accountRepository.findByAccountNumberAndUserId("97040001", 1L)).thenReturn(Optional.of(account));

        AccountManagementService service = new AccountManagementServiceImpl(accountRepository, userRepository, passwordEncoder);
        AccountBalanceResponse response = service.getBalance(1L, "97040001");

        assertEquals(new BigDecimal("1500000"), response.getActualBalance());
        assertEquals(new BigDecimal("1200000"), response.getAvailableBalance());
        assertEquals("ACTIVE", response.getStatus());
    }

    @Test
    void changePinUpdatesCurrentUsersTransactionPin() {
        Users user = user(1L);
        user.setTransactionPin(passwordEncoder.encode("123456"));
        setCustomerAuthentication(1L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(any(Users.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserPinService service = new UserPinServiceImpl(userRepository, passwordEncoder);
        service.changeCurrentUserPin(ChangePinRequest.builder()
                .oldPin("123456")
                .newPin("654321")
                .confirmPin("654321")
                .build());

        assertTrue(passwordEncoder.matches("654321", user.getTransactionPin()));
    }

    @Test
    void changePasswordUpdatesCurrentUsersPasswordWhenOldPasswordMatches() {
        Users user = user(1L);
        user.setPassword(passwordEncoder.encode("oldpass"));
        setCustomerAuthentication(1L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(any(Users.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserPasswordService service = new UserPasswordServiceImpl(userRepository, passwordEncoder);
        service.changeCurrentUserPassword(ChangePasswordRequest.builder()
                .oldPassword("oldpass")
                .newPassword("newpass")
                .confirmPassword("newpass")
                .build());

        assertTrue(passwordEncoder.matches("newpass", user.getPassword()));
    }

    @Test
    void changePasswordRejectsWrongOldPassword() {
        Users user = user(1L);
        user.setPassword(passwordEncoder.encode("oldpass"));
        setCustomerAuthentication(1L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        UserPasswordService service = new UserPasswordServiceImpl(userRepository, passwordEncoder);

        assertThrows(IllegalArgumentException.class, () -> service.changeCurrentUserPassword(ChangePasswordRequest.builder()
                .oldPassword("wrongpass")
                .newPassword("newpass")
                .confirmPassword("newpass")
                .build()));
    }

    @Test
    void adminChangePasswordUpdatesUserPasswordWithoutOldPassword() {
        Users user = user(2L);
        user.setPassword(passwordEncoder.encode("oldpass"));

        when(userRepository.findById(2L)).thenReturn(Optional.of(user));
        when(userRepository.save(any(Users.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserPasswordService service = new UserPasswordServiceImpl(userRepository, passwordEncoder);
        service.changeUserPasswordByAdmin(2L, AdminChangePasswordRequest.builder()
                .newPassword("adminpass")
                .confirmPassword("adminpass")
                .build());

        assertTrue(passwordEncoder.matches("adminpass", user.getPassword()));
    }

    @Test
    void forgotPasswordUpdatesPasswordWhenEmailAndPhoneMatch() {
        Users user = user(3L);
        user.setEmail("customer@example.com");
        user.setPhoneNumber("0900000003");
        user.setPassword(passwordEncoder.encode("oldpass"));

        when(userRepository.findByEmailAndPhoneNumber("customer@example.com", "0900000003")).thenReturn(Optional.of(user));
        when(userRepository.save(any(Users.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserPasswordService service = new UserPasswordServiceImpl(userRepository, passwordEncoder);
        service.forgotPassword(ForgotPasswordRequest.builder()
                .email("customer@example.com")
                .phoneNumber("0900000003")
                .newPassword("newpass")
                .confirmPassword("newpass")
                .build());

        assertTrue(passwordEncoder.matches("newpass", user.getPassword()));
    }

    @Test
    void forgotPasswordRejectsMismatchedEmailAndPhone() {
        when(userRepository.findByEmailAndPhoneNumber("customer@example.com", "0900000003")).thenReturn(Optional.empty());

        UserPasswordService service = new UserPasswordServiceImpl(userRepository, passwordEncoder);

        assertThrows(IllegalArgumentException.class, () -> service.forgotPassword(ForgotPasswordRequest.builder()
                .email("customer@example.com")
                .phoneNumber("0900000003")
                .newPassword("newpass")
                .confirmPassword("newpass")
                .build()));
    }

    private Users user(Long id) {
        return Users.builder()
                .id(id)
                .username("user" + id)
                .isActive(true)
                .isKyc(true)
                .createdAt(LocalDateTime.now())
                .build();
    }

    private Account account(Long id, String accountNumber, Users user, String balance, String holdAmount) {
        return Account.builder()
                .id(id)
                .accountNumber(accountNumber)
                .balance(new BigDecimal(balance))
                .holdAmount(new BigDecimal(holdAmount))
                .currency("VND")
                .accountType("PAYMENT")
                .active(true)
                .user(user)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    private void setCustomerAuthentication(Long userId) {
        CustomUserDetails principal = CustomUserDetails.builder()
                .id(userId)
                .username("user" + userId)
                .active(true)
                .authorities(List.of(new SimpleGrantedAuthority("ROLE_CUSTOMER")))
                .build();
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities())
        );
    }

    private void setAdminAuthentication(Long userId) {
        CustomUserDetails principal = CustomUserDetails.builder()
                .id(userId)
                .username("admin" + userId)
                .active(true)
                .authorities(List.of(new SimpleGrantedAuthority("ROLE_ADMIN")))
                .build();
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities())
        );
    }
}
