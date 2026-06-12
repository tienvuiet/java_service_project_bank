package ra.demo.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ra.demo.model.dto.request.AdminUserCreateRequest;
import ra.demo.model.dto.request.AdminUserUpdateRequest;
import ra.demo.model.dto.response.UserResponse;

public interface AdminUserManagementService {
    Page<UserResponse> getUsers(Pageable pageable);
    UserResponse getUser(Long id);
    UserResponse createUser(AdminUserCreateRequest request);
    UserResponse updateUser(Long id, AdminUserUpdateRequest request);
    UserResponse deactivateUser(Long id);
}
