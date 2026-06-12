package ra.demo.service;

import ra.demo.model.dto.request.AdminChangePasswordRequest;
import ra.demo.model.dto.request.ChangePasswordRequest;
import ra.demo.model.dto.request.ForgotPasswordRequest;

public interface UserPasswordService {
    void changeCurrentUserPassword(ChangePasswordRequest request);

    void changeUserPasswordByAdmin(Long userId, AdminChangePasswordRequest request);

    void forgotPassword(ForgotPasswordRequest request);
}
