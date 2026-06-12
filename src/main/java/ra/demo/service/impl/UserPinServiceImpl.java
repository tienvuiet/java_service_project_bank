package ra.demo.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import ra.demo.model.dto.request.ChangePinRequest;
import ra.demo.model.dto.request.ResetUserPinRequest;
import ra.demo.model.entity.Users;
import ra.demo.repository.UserRepository;
import ra.demo.security.principal.CustomUserDetails;
import ra.demo.service.UserPinService;

@Service
@RequiredArgsConstructor
public class UserPinServiceImpl implements UserPinService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    @Override
    public void changeCurrentUserPin(ChangePinRequest request) {
        validatePinConfirm(request.getNewPin(), request.getConfirmPin());
        Users user = findUser(getCurrentUser().getId());
        if (!StringUtils.hasText(user.getTransactionPin())) {
            throw new IllegalStateException("User chua thiet lap PIN giao dich");
        }
        if (!passwordEncoder.matches(request.getOldPin(), user.getTransactionPin())) {
            throw new IllegalArgumentException("PIN cu khong dung");
        }
        user.setTransactionPin(passwordEncoder.encode(request.getNewPin()));
        userRepository.save(user);
    }

    @Transactional
    @Override
    public void resetUserPin(Long userId, ResetUserPinRequest request) {
        validatePinConfirm(request.getNewPin(), request.getConfirmPin());
        Users user = findUser(userId);
        if (!Boolean.TRUE.equals(user.getIsKyc())) {
            throw new IllegalStateException("User chua xac thuc eKYC, khong the reset PIN");
        }
        user.setTransactionPin(passwordEncoder.encode(request.getNewPin()));
        userRepository.save(user);
    }

    private Users findUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Khong tim thay user id: " + userId));
    }

    private void validatePinConfirm(String newPin, String confirmPin) {
        if (!newPin.equals(confirmPin)) {
            throw new IllegalArgumentException("Xac nhan PIN khong khop");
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
