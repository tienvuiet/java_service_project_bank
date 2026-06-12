package ra.demo.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class UserResponse {
    private Long id;
    private String username;
    private String phoneNumber;
    private String email;
    private Boolean active;
    private Boolean kyc;
    private LocalDateTime createdAt;
    private List<String> roles;

    public UserResponse(
            Long id,
            String username,
            String phoneNumber,
            String email,
            Boolean active,
            Boolean kyc,
            LocalDateTime createdAt
    ) {
        this.id = id;
        this.username = username;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.active = active;
        this.kyc = kyc;
        this.createdAt = createdAt;
        this.roles = List.of();
    }
}
