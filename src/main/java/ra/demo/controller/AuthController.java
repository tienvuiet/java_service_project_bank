package ra.demo.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import ra.demo.model.dto.request.ChangePinRequest;
import ra.demo.model.dto.request.ChangePasswordRequest;
import ra.demo.model.dto.request.ForgotPasswordRequest;
import ra.demo.model.dto.request.LogoutRequest;
import ra.demo.model.dto.request.RefreshTokenRequest;
import ra.demo.model.dto.request.UserDTO;
import ra.demo.model.dto.request.UserLogin;
import ra.demo.model.dto.response.ApiDataResponse;
import ra.demo.model.dto.response.JWTResponse;
import ra.demo.model.dto.response.UserResponse;
import ra.demo.service.LogoutService;
import ra.demo.service.RefreshTokenService;
import ra.demo.service.UserPasswordService;
import ra.demo.service.UserPinService;
import ra.demo.service.UserService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {
    private final UserService userService;
    private final RefreshTokenService refreshTokenService;
    private final LogoutService logoutService;
    private final UserPinService userPinService;
    private final UserPasswordService userPasswordService;

    @PostMapping("/register")
    public ResponseEntity<ApiDataResponse> registerUser(@Valid @RequestBody UserDTO userDTO) {
        return new ResponseEntity<>(new ApiDataResponse(
                true,
                "Đăng ký tài khoản thành công",
                userService.registerUser(userDTO),
                null,
                HttpStatus.CREATED
        ), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<ApiDataResponse<List<UserResponse>>> getUsers() {
        return new ResponseEntity<>(new ApiDataResponse<>(
                true,
                "Lấy danh sách tài khoản thành công",
                userService.getUsers(),
                null,
                HttpStatus.OK
        ), HttpStatus.OK);
    }

    @PostMapping("/login")
    public ResponseEntity<ApiDataResponse<JWTResponse>> login(@Valid @RequestBody UserLogin userLogin) {
        return new ResponseEntity<>(new ApiDataResponse<>(
                true,
                "Đăng nhập thành công",
                userService.login(userLogin),
                null,
                HttpStatus.OK
        ), HttpStatus.OK);
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<ApiDataResponse<JWTResponse>> refreshToken(@Valid @RequestBody RefreshTokenRequest req) {
        return new ResponseEntity<>(new ApiDataResponse<>(
                true,
                "Cấp lại access token thành công",
                refreshTokenService.refreshToken(req),
                null,
                HttpStatus.OK
        ), HttpStatus.OK);
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiDataResponse<String>> logout(
            @RequestHeader("Authorization") String authorizationHeader,
            @Valid @RequestBody(required = false) LogoutRequest request
    ) {
        logoutService.logout(authorizationHeader, request);
        return ResponseEntity.ok(new ApiDataResponse<>(
                true,
                "Dang xuat thanh cong",
                "Access token da duoc thu hoi",
                null,
                HttpStatus.OK
        ));
    }

    @PutMapping("/change-pin")
    public ResponseEntity<ApiDataResponse<String>> changePin(@Valid @RequestBody ChangePinRequest request) {
        userPinService.changeCurrentUserPin(request);
        return ResponseEntity.ok(new ApiDataResponse<>(
                true,
                "Doi ma PIN thanh cong",
                "PIN giao dich da duoc cap nhat",
                null,
                HttpStatus.OK
        ));
    }

    @PutMapping("/change-password")
    public ResponseEntity<ApiDataResponse<String>> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        userPasswordService.changeCurrentUserPassword(request);
        return ResponseEntity.ok(new ApiDataResponse<>(
                true,
                "Doi mat khau thanh cong",
                "Mat khau da duoc cap nhat",
                null,
                HttpStatus.OK
        ));
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<ApiDataResponse<String>> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        userPasswordService.forgotPassword(request);
        return ResponseEntity.ok(new ApiDataResponse<>(
                true,
                "Dat lai mat khau thanh cong",
                "Mat khau da duoc cap nhat",
                null,
                HttpStatus.OK
        ));
    }



}
