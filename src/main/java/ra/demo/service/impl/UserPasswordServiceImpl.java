package ra.demo.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ra.demo.model.dto.request.AdminChangePasswordRequest;
import ra.demo.model.dto.request.ChangePasswordRequest;
import ra.demo.model.dto.request.ForgotPasswordRequest;
import ra.demo.model.entity.Users;
import ra.demo.repository.UserRepository;
import ra.demo.security.principal.CustomUserDetails;
import ra.demo.service.UserPasswordService;

@Service
@RequiredArgsConstructor
public class UserPasswordServiceImpl implements UserPasswordService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    @Override
    public void changeCurrentUserPassword(ChangePasswordRequest request) {
        validatePasswordConfirm(request.getNewPassword(), request.getConfirmPassword());

        Users user = findUser(getCurrentUser().getId());
        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Mat khau cu khong dung");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    @Transactional
    @Override
    public void changeUserPasswordByAdmin(Long userId, AdminChangePasswordRequest request) {
        validatePasswordConfirm(request.getNewPassword(), request.getConfirmPassword());

        Users user = findUser(userId);
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    @Transactional
    @Override
    public void forgotPassword(ForgotPasswordRequest request) {
        validatePasswordConfirm(request.getNewPassword(), request.getConfirmPassword());

        Users user = userRepository.findByEmailAndPhoneNumber(request.getEmail(), request.getPhoneNumber())
                .orElseThrow(() -> new IllegalArgumentException("Email hoac so dien thoai khong dung"));

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    private Users findUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Khong tim thay user id: " + userId));
    }

    private void validatePasswordConfirm(String newPassword, String confirmPassword) {
        if (!newPassword.equals(confirmPassword)) {
            throw new IllegalArgumentException("Xac nhan mat khau khong khop");
        }
    }

    private CustomUserDetails getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof CustomUserDetails userDetails)) {
            throw new IllegalStateException("Tai khoan chua duoc xac thuc");
        }
        return userDetails;
    }
}
