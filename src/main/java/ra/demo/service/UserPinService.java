package ra.demo.service;

import ra.demo.model.dto.request.ChangePinRequest;
import ra.demo.model.dto.request.ResetUserPinRequest;

public interface UserPinService {
    void changeCurrentUserPin(ChangePinRequest request);
    void resetUserPin(Long userId, ResetUserPinRequest request);
}
