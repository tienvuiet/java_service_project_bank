package ra.demo.controller;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import ra.demo.model.dto.request.AdminChangePasswordRequest;
import ra.demo.model.dto.request.ChangePinRequest;
import ra.demo.model.dto.request.ChangePasswordRequest;
import ra.demo.model.dto.request.ForgotPasswordRequest;
import ra.demo.model.dto.request.LogoutRequest;
import ra.demo.model.dto.request.ResetUserPinRequest;
import ra.demo.model.dto.request.TransferRequest;
import ra.demo.model.dto.response.AccountBalanceResponse;
import ra.demo.model.dto.response.ApiDataResponse;
import ra.demo.model.dto.response.TransactionStatementResponse;
import ra.demo.model.dto.response.TransferResponse;
import ra.demo.model.dto.response.UserResponse;
import ra.demo.service.AccountManagementService;
import ra.demo.service.AdminUserManagementService;
import ra.demo.service.LogoutService;
import ra.demo.service.RefreshTokenService;
import ra.demo.service.TransactionService;
import ra.demo.service.UserPasswordService;
import ra.demo.service.UserPinService;
import ra.demo.service.UserService;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class BankControllerUnitTests {
    @Test
    void transactionControllerTransferReturnsOk() {
        TransactionService transactionService = mock(TransactionService.class);
        TransactionController controller = new TransactionController(transactionService);
        TransferResponse transferResponse = TransferResponse.builder()
                .transactionCode("TXN-1")
                .status("SUCCESS")
                .build();
        when(transactionService.transfer(any(TransferRequest.class))).thenReturn(transferResponse);

        ResponseEntity<ApiDataResponse<TransferResponse>> response = controller.transfer(TransferRequest.builder()
                .sourceAccountId(1L)
                .targetAccountId(2L)
                .amount(BigDecimal.TEN)
                .transactionPin("123456")
                .build());

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("SUCCESS", response.getBody().getData().getStatus());
    }

    @Test
    void transactionControllerStatementReturnsPagedData() {
        TransactionService transactionService = mock(TransactionService.class);
        TransactionController controller = new TransactionController(transactionService);
        Page<TransactionStatementResponse> page = new PageImpl<>(List.of(TransactionStatementResponse.builder()
                .transactionCode("TXN-1")
                .direction("DEBIT")
                .build()));
        when(transactionService.getStatement(any(), any(), any(), any(), any(), any(), any())).thenReturn(page);

        ResponseEntity<ApiDataResponse<Page<TransactionStatementResponse>>> response = controller.getStatement(
                1L, null, null, null, null, null, 0, 10, "createdAt", "desc"
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().getData().getTotalElements());
    }

    @Test
    void transactionControllerStatementRejectsUnsupportedSortField() {
        TransactionService transactionService = mock(TransactionService.class);
        TransactionController controller = new TransactionController(transactionService);

        assertThrows(IllegalArgumentException.class, () -> controller.getStatement(
                1L, null, null, null, null, null, 0, 10, "fromAccount.user.password", "desc"
        ));
    }

    @Test
    void authControllerGetUsersReturnsSafeUserResponses() {
        UserService userService = mock(UserService.class);
        RefreshTokenService refreshTokenService = mock(RefreshTokenService.class);
        LogoutService logoutService = mock(LogoutService.class);
        UserPinService userPinService = mock(UserPinService.class);
        UserPasswordService userPasswordService = mock(UserPasswordService.class);
        AuthController controller = new AuthController(userService, refreshTokenService, logoutService, userPinService, userPasswordService);
        when(userService.getUsers()).thenReturn(List.of(UserResponse.builder()
                .id(1L)
                .username("admin")
                .email("admin@rikkei-bank.local")
                .roles(List.of("ADMIN"))
                .build()));

        ResponseEntity<ApiDataResponse<List<UserResponse>>> response = controller.getUsers();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("admin", response.getBody().getData().getFirst().getUsername());
    }

    @Test
    void accountControllerBalanceReturnsOk() {
        AccountManagementService accountService = mock(AccountManagementService.class);
        AccountManagementController controller = new AccountManagementController(accountService);
        when(accountService.getBalance(1L, "97040001")).thenReturn(AccountBalanceResponse.builder()
                .accountNumber("97040001")
                .actualBalance(new BigDecimal("1000000"))
                .availableBalance(new BigDecimal("900000"))
                .build());

        ResponseEntity<ApiDataResponse<AccountBalanceResponse>> response = controller.getBalance(1L, "97040001");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(new BigDecimal("900000"), response.getBody().getData().getAvailableBalance());
    }

    @Test
    void authControllerChangePinReturnsOk() {
        UserService userService = mock(UserService.class);
        RefreshTokenService refreshTokenService = mock(RefreshTokenService.class);
        LogoutService logoutService = mock(LogoutService.class);
        UserPinService userPinService = mock(UserPinService.class);
        UserPasswordService userPasswordService = mock(UserPasswordService.class);
        AuthController controller = new AuthController(userService, refreshTokenService, logoutService, userPinService, userPasswordService);

        ResponseEntity<ApiDataResponse<String>> response = controller.changePin(ChangePinRequest.builder()
                .oldPin("123456")
                .newPin("654321")
                .confirmPin("654321")
                .build());

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(userPinService).changeCurrentUserPin(any(ChangePinRequest.class));
    }

    @Test
    void authControllerChangePasswordReturnsOk() {
        UserService userService = mock(UserService.class);
        RefreshTokenService refreshTokenService = mock(RefreshTokenService.class);
        LogoutService logoutService = mock(LogoutService.class);
        UserPinService userPinService = mock(UserPinService.class);
        UserPasswordService userPasswordService = mock(UserPasswordService.class);
        AuthController controller = new AuthController(userService, refreshTokenService, logoutService, userPinService, userPasswordService);

        ResponseEntity<ApiDataResponse<String>> response = controller.changePassword(ChangePasswordRequest.builder()
                .oldPassword("oldpass")
                .newPassword("newpass")
                .confirmPassword("newpass")
                .build());

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(userPasswordService).changeCurrentUserPassword(any(ChangePasswordRequest.class));
    }

    @Test
    void authControllerForgotPasswordReturnsOk() {
        UserService userService = mock(UserService.class);
        RefreshTokenService refreshTokenService = mock(RefreshTokenService.class);
        LogoutService logoutService = mock(LogoutService.class);
        UserPinService userPinService = mock(UserPinService.class);
        UserPasswordService userPasswordService = mock(UserPasswordService.class);
        AuthController controller = new AuthController(userService, refreshTokenService, logoutService, userPinService, userPasswordService);

        ResponseEntity<ApiDataResponse<String>> response = controller.forgotPassword(ForgotPasswordRequest.builder()
                .email("customer@example.com")
                .phoneNumber("0900000003")
                .newPassword("newpass")
                .confirmPassword("newpass")
                .build());

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(userPasswordService).forgotPassword(any(ForgotPasswordRequest.class));
    }

    @Test
    void userControllerResetPinReturnsOk() {
        AdminUserManagementService userManagementService = mock(AdminUserManagementService.class);
        UserPinService userPinService = mock(UserPinService.class);
        UserPasswordService userPasswordService = mock(UserPasswordService.class);
        UserManagementController controller = new UserManagementController(userManagementService, userPinService, userPasswordService);

        ResponseEntity<ApiDataResponse<String>> response = controller.resetUserPin(11L, ResetUserPinRequest.builder()
                .newPin("111111")
                .confirmPin("111111")
                .build());

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody().getData());
        verify(userPinService).resetUserPin(any(), any(ResetUserPinRequest.class));
    }

    @Test
    void userControllerAdminChangePasswordReturnsOk() {
        AdminUserManagementService userManagementService = mock(AdminUserManagementService.class);
        UserPinService userPinService = mock(UserPinService.class);
        UserPasswordService userPasswordService = mock(UserPasswordService.class);
        UserManagementController controller = new UserManagementController(userManagementService, userPinService, userPasswordService);

        ResponseEntity<ApiDataResponse<String>> response = controller.changeUserPassword(11L, AdminChangePasswordRequest.builder()
                .newPassword("newpass")
                .confirmPassword("newpass")
                .build());

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(userPasswordService).changeUserPasswordByAdmin(any(), any(AdminChangePasswordRequest.class));
    }
}
