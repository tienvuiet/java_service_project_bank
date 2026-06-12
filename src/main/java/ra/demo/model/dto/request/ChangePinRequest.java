package ra.demo.model.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class ChangePinRequest {
    @NotBlank(message = "PIN cu khong duoc de trong")
    @Pattern(regexp = "^[0-9]{6}$", message = "PIN cu phai gom 6 chu so")
    private String oldPin;

    @NotBlank(message = "PIN moi khong duoc de trong")
    @Pattern(regexp = "^[0-9]{6}$", message = "PIN moi phai gom 6 chu so")
    private String newPin;

    @NotBlank(message = "Xac nhan PIN khong duoc de trong")
    @Pattern(regexp = "^[0-9]{6}$", message = "Xac nhan PIN phai gom 6 chu so")
    private String confirmPin;
}
