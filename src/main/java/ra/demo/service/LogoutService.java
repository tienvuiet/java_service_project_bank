package ra.demo.service;

import ra.demo.model.dto.request.LogoutRequest;

public interface LogoutService {
    void logout(String authorizationHeader, LogoutRequest request);
    boolean isAccessTokenRevoked(String accessToken);
}
