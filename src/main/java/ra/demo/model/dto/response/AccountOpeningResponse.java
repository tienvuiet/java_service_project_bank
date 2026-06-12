package ra.demo.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ra.demo.model.entity.Status;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class AccountOpeningResponse {
    private Long userId;
    private Long kycProfileId;
    private String username;
    private String email;
    private String phoneNumber;
    private String idCardFrontUrl;
    private Status status;
}
